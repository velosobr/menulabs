package io.github.velosobr.menulabs.common.api

import io.github.velosobr.menulabs.shared.DomainError
import org.springframework.http.HttpStatus

class ProblemException(
    val status: HttpStatus,
    val code: String,
    val errors: List<ApiError> = emptyList(),
) : RuntimeException(code)

fun ruleViolation(errors: List<DomainError>) = ProblemException(
    HttpStatus.UNPROCESSABLE_CONTENT,
    "RULE_VIOLATION",
    errors.map { ApiError(it.code.name, it.path, it.params) },
)
