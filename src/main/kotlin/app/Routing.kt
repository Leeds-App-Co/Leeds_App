package uk.co.leeds

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*
import io.pebbletemplates.pebble.loader.ClasspathLoader
import io.ktor.server.http.content.*
import io.ktor.server.request.*

fun Application.configureRouting() {
    routing {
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
  }
}

suspend fun RoutingCall.displayHomepage() {
    respondTemplate("login.peb", emptyMap())
}

suspend fun RoutingCall.getDetails() {
  val form = receiveParameters()
  val email = form["email"]?.trim().orEmpty()
  val password = form["password"].orEmpty()
  val dbPassword = AppDatabase.getPasswordByEmail(email)

  if (dbPassword != null && dbPassword == password) {
    respondRedirect("/dashboard")
  } else {
    respondText("Incorrect email or password")
  }
}
