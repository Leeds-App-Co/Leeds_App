package uk.co.leeds

import io.ktor.server.routing.*

fun Route.LoginRoutes() {
  LoginDisplayRoute()
  LoginGetDetailsRoute()
}
