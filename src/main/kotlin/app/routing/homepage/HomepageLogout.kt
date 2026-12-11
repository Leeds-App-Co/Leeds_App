package uk.co.leeds

import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*

fun Route.HomepageLogoutRoute() {
  post("/logout") {
    call.sessions.clear<UserSession>()
    call.respondRedirect("/")
  }
}
