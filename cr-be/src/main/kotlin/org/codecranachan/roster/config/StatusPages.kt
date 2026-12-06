package org.codecranachan.roster.config

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import kotlinx.serialization.Serializable

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respond(status = HttpStatusCode.InternalServerError, ErrorResponse("500: $cause"))
        }
    }
}

//ToDo Replace with generated api class
@Serializable
data class ErrorResponse(val message: String)