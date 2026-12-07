package uk.co.leeds

import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*
import io.ktor.server.request.*

fun Route.LoginDisplayRoute() {
  get("/") {
    call.displayLoginPage()
  }
}

suspend fun RoutingCall.displayLoginPage() {
  respondTemplate("login.peb", emptyMap())
}
