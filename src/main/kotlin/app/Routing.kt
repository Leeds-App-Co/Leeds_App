package uk.co.leeds

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*
import io.pebbletemplates.pebble.loader.ClasspathLoader
import io.ktor.server.http.content.*
import io.ktor.server.request.*
import io.ktor.http.*
import java.net.URI

val chatHistory = mutableListOf<ChatMessage>()   // The whole chat, kept in memory (shared by everyone, wiped on restart)

fun Application.configureRouting() {
    routing {

        staticResources("/static", "static")  //serves files from resources/static


        get("/") {
            call.displayHomepage()
        }

        post("/login") {
             call.getDetails()
        }

        get("/dashboard") {
          call.respondTemplate("dashboard.peb", emptyMap())
        }

        get("/register") {
          call.respondTemplate("register.peb", emptyMap())
        }

        post("/register") {
          call.getRegisterDetails()
        }



        get("/calendar") {          // load the timetable page
            call.displayCalendar()
        }

        get("/calendar.ics") {      //getb sthe ical link for fullcalender
            call.getCalendarFile()
        }

        //george show ai page
        get("/chat"){
            call.respondTemplate("chat.peb", mapOf("messages" to chatHistory))
            //fill in chat.peb and give it the chat under the name messages
        }                                                                  

        //groq recieving message from chat or home page
        post("/chat") {                                                    
            val question = call.receiveParameters()["question"]?.trim() ?: ""  // cleans whats put into the form
            if (question.isNotEmpty()) {                                   
                chatHistory.add(ChatMessage("user", question))             // remember what student said
                val answer = askGroq(chatHistory)                          // Senf the whole chat to ai and wait untiol,they reply
                chatHistory.add(ChatMessage("assistant", answer))          // remember what ai said
            }                                                             
            call.respondRedirect("/chat")                                  // sned browser to /get chat
        }                                                                  // End of POST /chat
  }
}

















suspend fun RoutingCall.displayHomepage() {
    respondTemplate("login.peb", emptyMap())
}

suspend fun RoutingCall.getDetails() {
  val form = receiveParameters()
  val email = form["email"]?.trim()?.lowercase().orEmpty()
  val password = form["password"].orEmpty()
  val dbPassword = AppDatabase.getPasswordByEmail(email)

  if (dbPassword != null && dbPassword == password) {
    respondRedirect("/dashboard")
  } else {
    respondText("Incorrect email or password")
  }
}
suspend fun RoutingCall.getRegisterDetails() {
  val form = receiveParameters()
  val name = form["name"]?.trim().orEmpty()
  val email = form["email"]?.trim()?.lowercase().orEmpty()
  val password = form["password"].orEmpty()
  val confirmPassword = form["confirmPassword"].orEmpty()
  val studentId = form["studentId"]?.trim()?.toIntOrNull()

  suspend fun fail(message: String) {
    respondTemplate(
      "register.peb",
      mapOf(
        "error" to message,
        "name" to name,
        "email" to email,
        "studentId" to form["studentId"].orEmpty()
      )
    )
  }

  if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
    return fail("Please fill in every field.")
  }

  if (studentId == null) {
    return fail("Student number must be a number.")
  }

  if (password != confirmPassword) {
    return fail("Passwords do not match.")
  }

  if (AppDatabase.emailExists(email) || AppDatabase.studentIdExists(studentId)) {
    return fail("An account with that email or student number already exists. Please sign in.")
  }
  AppDatabase.addUser(studentId, name, email, password)
  respondRedirect("/dashboard")
}


// fills in calendar.peb and sends to browser
suspend fun RoutingCall.displayCalendar() {
    val link = request.queryParameters["link"] ?: ""
    //requests link
    respondTemplate("calendar.peb", mapOf(
        "link" to link,
        "error" to ""
    ))
}

//downloasd ical link and send sback
suspend fun RoutingCall.getCalendarFile() {
    val link = request.queryParameters["link"] ?: ""
    try {
        // swap webcal and https so java can download it
        val text = URI(link.replace("webcal://", "https://")).toURL().readText()
        respondText(text, ContentType.parse("text/calendar"))
    } catch (e: Exception) { // bad link
        respondText("bad link", status = HttpStatusCode.BadRequest)
    }
}



