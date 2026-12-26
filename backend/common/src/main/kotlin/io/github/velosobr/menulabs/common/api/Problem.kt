package io.github.velosobr.menulabs.common.api

import com.fasterxml.jackson.annotation.JsonInclude
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity

@JsonInclude(JsonInclude.Include.NON_EMPTY)
data class ApiError(
    val code: String,
    val path: String? = null,
    val params: Map<String, Any> = emptyMap(),
)

@JsonInclude(JsonInclude.Include.NON_EMPTY)
data class Problem(
    val status: Int,
    val title: String?,
    val code: String,
    val errors: List<ApiError> = emptyList(),
)

fun problemResponse(
    status: HttpStatusCode,
    code: String = defaultCodeOf(status),
    errors: List<ApiError> = emptyList(),
): ResponseEntity<Any> =
    ResponseEntity.status(status)
        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
        .body(Problem(status.value(), HttpStatus.resolve(status.value())?.reasonPhrase, code, errors))

private fun defaultCodeOf(status: HttpStatusCode): String =
    when (val known = HttpStatus.resolve(status.value())) {
        null -> "HTTP_${status.value()}"
        HttpStatus.INTERNAL_SERVER_ERROR -> "INTERNAL_ERROR"
        else -> known.name
    }
