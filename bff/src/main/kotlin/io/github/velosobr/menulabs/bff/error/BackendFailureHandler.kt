package io.github.velosobr.menulabs.bff.error

import org.slf4j.LoggerFactory
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestClientResponseException
import org.springframework.web.method.HandlerMethod
import java.io.IOException

private const val RETRY_AFTER_SECONDS = "5"

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
class BackendFailureHandler(private val backendProblems: BackendProblems) {

    private val logger = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(RestClientException::class)
    fun handleBackendFailure(ex: RestClientException, handler: HandlerMethod): ResponseEntity<Any> {
        if (ex is HttpClientErrorException) {
            backendProblems.problemOf(ex)?.let { return it.toResponse() }
        }
        // The messages of these exceptions carry the URL or the body.
        logger.error("Backend call failed in {}: {}", handler.shortLogMessage, describe(ex))
        return if (isUnavailable(ex)) {
            problemOf(HttpStatus.SERVICE_UNAVAILABLE).toResponse(HttpHeaders().apply { set(HttpHeaders.RETRY_AFTER, RETRY_AFTER_SECONDS) })
        } else {
            problemOf(HttpStatus.INTERNAL_SERVER_ERROR).toResponse()
        }
    }

    private fun isUnavailable(ex: RestClientException): Boolean =
        causesOf(ex).any { it is IOException } ||
            ex is HttpServerErrorException && ex.statusCode != HttpStatus.INTERNAL_SERVER_ERROR

    private fun describe(ex: RestClientException): String =
        if (ex is RestClientResponseException) {
            "status ${ex.statusCode.value()}"
        } else {
            causesOf(ex).joinToString(" caused by ") { it.javaClass.simpleName }
        }

    private fun causesOf(ex: Exception): Sequence<Throwable> = generateSequence<Throwable>(ex) { it.cause }
}
