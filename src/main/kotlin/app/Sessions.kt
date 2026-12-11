package uk.co.leeds

import kotlinx.serialization.Serializable
import io.ktor.server.application.*
import io.ktor.server.sessions.*

@Serializable
data class UserSession(val studentEmail: String)

fun Application.configureSessions() {
  install(Sessions) {
    cookie<UserSession>("User_session") {
      cookie.path = "/"
      cookie.maxAgeInSeconds = 600
    }
  }
}
