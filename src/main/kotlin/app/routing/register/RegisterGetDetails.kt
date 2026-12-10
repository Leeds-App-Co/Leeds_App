package uk.co.leeds

import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*
import io.ktor.server.request.*

fun Route.RegisterGetDetailsRoute() {
  post("/register") {
    call.getRegisterDetails()
  }
}

suspend fun RoutingCall.getRegisterDetails() {
  val form = receiveParameters()
  val name = form["name"]?.trim().orEmpty()
  val email = form["email"]?.trim()?.lowercase().orEmpty()
  val password = form["password"].orEmpty()
  val confirmPassword = form["confirmPassword"].orEmpty()
  val studentId = form["studentId"]?.trim()?.toIntOrNull()

  suspend fun fail(message: String) {
    respondTemplate(
      "register.peb",
      mapOf(
        "error" to message,
        "name" to name,
        "email" to email,
        "studentId" to form["studentId"].orEmpty()
      )
    )
  }

  if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
    return fail("Please fill in every field.")
  }

  if (studentId == null) {
    return fail("Student number must be a number.")
  }

  if (password.length < 8 || password.any {it.isWhitespace() }) {
    return fail("Password must be at least 8 characters with no spaces.")
  }

  if (password != confirmPassword) {
    return fail("Passwords do not match.")
  }

  if (AppDatabase.emailExists(email) || AppDatabase.studentIdExists(studentId)) {
    return fail("An account with that email or student number already exists. Please sign in.")
  }
  AppDatabase.addUser(studentId, name, email, password)
  respondRedirect("/dashboard")
}
