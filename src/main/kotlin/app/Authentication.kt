package uk.co.leeds

import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.sessions.*
import io.ktor.server.response.*

fun Application.configureAuthentication() {
  install(Authentication) {
    session<UserSession>("auth-session") {
      validate { session ->
        if (AppDatabase.emailExists(session.studentEmail)) session else null
      }

      challenge {
        call.respondRedirect("/")
      }
    }
  }
}
