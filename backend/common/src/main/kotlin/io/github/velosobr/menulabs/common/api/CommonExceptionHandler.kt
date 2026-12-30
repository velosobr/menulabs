package io.github.velosobr.menulabs.common.api

import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.validation.method.ParameterErrors
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.method.annotation.HandlerMethodValidationException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
class CommonExceptionHandler : ResponseEntityExceptionHandler() {

    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any> = validationFailed(status, ex.fieldErrors.map { it.field })

    override fun handleHandlerMethodValidationException(
        ex: HandlerMethodValidationException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any> = validationFailed(
        status,
        ex.parameterValidationResults.flatMap { result ->
            if (result is ParameterErrors) {
                result.fieldErrors.map { it.field }
            } else {
                listOf(result.methodParameter.parameterName)
            }
        },
    )

    override fun createResponseEntity(
        body: Any?,
        headers: HttpHeaders,
        statusCode: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any> {
        val problem = problemResponse(statusCode)
        return ResponseEntity.status(statusCode)
            .headers(headers)
            .headers(problem.headers)
            .body(problem.body)
    }

    @ExceptionHandler(ProblemException::class)
    fun handleProblem(ex: ProblemException): ResponseEntity<Any> = problemResponse(ex.status, ex.code, ex.errors)

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(ex: Exception): ResponseEntity<Any> {
        logger.error("Unexpected failure", ex)
        return problemResponse(HttpStatus.INTERNAL_SERVER_ERROR)
    }

    private fun validationFailed(status: HttpStatusCode, paths: List<String?>): ResponseEntity<Any> =
        problemResponse(status, "VALIDATION_FAILED", paths.distinct().map { ApiError("INVALID_FIELD", it) })
}
