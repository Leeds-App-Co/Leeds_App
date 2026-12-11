package uk.co.leeds

import io.ktor.server.application.*
import kotlinx.coroutines.runBlocking

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    runBlocking { 
      AppDatabase.createSchema()
      AppDatabase.testData()
    }
    configureSessions()
    configureAuthentication()
    configureRouting()
    configureSerialization()
    configureTemplates()
    configureErrorHandling()
   }
