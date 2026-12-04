package uk.co.leeds

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*
import io.pebbletemplates.pebble.loader.ClasspathLoader
import io.ktor.server.http.content.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.displayHomepage()
        }

        // post("/login") {
        //     call.getDetails()
        }
}

suspend fun RoutingCall.displayHomepage() {
    respondTemplate("login.peb", emptyMap())
}

// suspend fun RoutingCall.getDetails() {
//     val form = receiveParameters()
//     val username = form["username"]?.trim().orEmpty()
//     val password = form["password"].orEmpty()

//     // Database check happens here
// }