package uk.co.leeds

import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*
import io.ktor.server.request.*

fun Route.HomepageDisplayRoute() {
  get("/dashboard") {
    call.respondTemplate("dashboard.peb", emptyMap())
  }
}
