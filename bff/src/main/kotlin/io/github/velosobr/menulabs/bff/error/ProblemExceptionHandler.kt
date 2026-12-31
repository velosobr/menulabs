package io.github.velosobr.menulabs.bff.error

import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class ProblemExceptionHandler : ResponseEntityExceptionHandler() {

    override fun createResponseEntity(
        body: Any?,
        headers: HttpHeaders,
        statusCode: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any> = problemOf(statusCode).toResponse(headers)

    @ExceptionHandler(ProblemException::class)
    fun handleProblem(ex: ProblemException): ResponseEntity<Any> =
        ex.problem.toResponse(HttpHeaders().apply { ex.retryAfterSeconds?.let { set(HttpHeaders.RETRY_AFTER, "$it") } })

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(ex: Exception): ResponseEntity<Any> {
        logger.error("Unexpected failure", ex)
        return problemOf(HttpStatus.INTERNAL_SERVER_ERROR).toResponse()
    }
}
