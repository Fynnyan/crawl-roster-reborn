package org.codecranachan.roster.infrastrucutre

import org.codecranachan.roster.api.models.APIError
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(RosterException::class)
    fun handleApiException(exception: RosterException): ResponseEntity<APIError> {

        val errorMessage = when (exception.status) {
            HttpStatus.INTERNAL_SERVER_ERROR -> "An internal server error occurred."
            else -> exception.message
        }

        logger.error("Error {}: {}", exception.status, exception.message, exception.cause)

        return ResponseEntity(
            APIError(exception.status.value(), errorMessage),
            exception.status,
        )
    }

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(ApiExceptionHandler::class.java)
    }
}

open class RosterException(
    val status: HttpStatus,
    override val message: String,
) : RuntimeException(message)

data class BugDetected(override val message: String) : RosterException(HttpStatus.INTERNAL_SERVER_ERROR, message)