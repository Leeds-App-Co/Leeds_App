package uk.co.leeds

import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*
import io.ktor.server.pebble.*

fun Route.HomepageDisplayRoute() {
  get("/dashboard") {
    val session = call.sessions.get<UserSession>()
    val name = session?.let { AppDatabase.getNameByEmail(it.studentEmail) }.orEmpty()
    call.respondTemplate("dashboard.peb", mapOf("name" to name))
  }
}
