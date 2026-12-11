package uk.co.leeds

import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*

fun Route.MapRoutes() {
  get("/api/buildings") {
  call.respond(AppDatabase.getBuildings())
  }

  get("/map") {
    call.respondTemplate("map.peb", emptyMap())
  }
}
