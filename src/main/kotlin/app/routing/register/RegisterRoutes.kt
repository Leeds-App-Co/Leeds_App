package uk.co.leeds

import io.ktor.server.routing.*

fun Route.RegisterRoutes() {
  RegisterDisplayRoute()
  RegisterGetDetailsRoute()
}

