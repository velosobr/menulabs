package io.github.velosobr.menulabs.bff.error

import com.fasterxml.jackson.annotation.JsonInclude
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity

@JsonInclude(JsonInclude.Include.NON_EMPTY)
data class Problem(
    val status: Int,
    val title: String,
    val code: ProblemCode,
    val errors: List<ProblemError> = emptyList(),
)

@JsonInclude(JsonInclude.Include.NON_EMPTY)
data class ProblemError(
    val code: ErrorCode,
    val path: String? = null,
    val params: Map<String, Long> = emptyMap(),
)

fun Problem.toResponse(headers: HttpHeaders = HttpHeaders()): ResponseEntity<Any> =
    ResponseEntity.status(status).headers(headers).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(this)

private fun problemOf(status: HttpStatus, code: ProblemCode) = Problem(status.value(), status.reasonPhrase, code)

fun invalidFields(paths: List<String>): Problem = problemOf(HttpStatus.BAD_REQUEST, ProblemCode.VALIDATION_FAILED)
    .copy(errors = paths.map { ProblemError(ErrorCode.INVALID_FIELD, it) })

fun problemOf(status: HttpStatusCode): Problem {
    val known = HttpStatus.resolve(status.value())
    val code = ProblemCode.entries.find { it.name == known?.name }
    return when {
        known != null && code != null -> problemOf(known, code)
        status.is4xxClientError -> problemOf(HttpStatus.BAD_REQUEST, ProblemCode.BAD_REQUEST)
        else -> problemOf(HttpStatus.INTERNAL_SERVER_ERROR, ProblemCode.INTERNAL_ERROR)
    }
}
