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

fun Application.configureRouting() {
    routing {

        staticResources("/static", "static")  //serves files from resources/static

        get("/") {
            call.displayHomepage()
        }

        post("/login") {
            call.getDetails()
        }

        get("/calendar") {          // load the timetable page
            call.displayCalendar()
        }

        get("/calendar.ics") {      //getb sthe ical link for fullcalender
            call.getCalendarFile()
        }
    }
}

suspend fun RoutingCall.displayHomepage() {
    respondTemplate("login.peb", emptyMap())
}

suspend fun RoutingCall.getDetails() {
    val form = receiveParameters()
    val username = form["username"]?.trim().orEmpty()
    val password = form["password"].orEmpty()

    // Database check happens here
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