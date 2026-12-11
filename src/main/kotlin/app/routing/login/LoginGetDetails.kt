package uk.co.leeds

import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*
import io.ktor.server.request.*
import com.password4j.Password
import io.ktor.server.sessions.*

fun Route.LoginGetDetailsRoute() {
  post("/login") {
    call.getDetails()
  }
}


suspend fun RoutingCall.getDetails() {
  val form = receiveParameters()
  val email = form["email"]?.trim()?.lowercase().orEmpty()
  val password = form["password"].orEmpty()
  val dbPassword = AppDatabase.getPasswordByEmail(email)

  if (dbPassword != null && Password.check(password, dbPassword).withScrypt()) {
    sessions.set(UserSession(email))
    respondRedirect("/dashboard")
  } else {
    respondTemplate("login.peb", mapOf("error" to "Incorrect Email or Password", "email" to email))
  }
}

