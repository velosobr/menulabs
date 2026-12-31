package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.common.api.ApiError
import io.github.velosobr.menulabs.common.api.ProblemException
import org.springframework.http.HttpStatus

internal fun notFound() = ProblemException(HttpStatus.NOT_FOUND, "NOT_FOUND")

internal fun editConflict() = ProblemException(HttpStatus.CONFLICT, "EDIT_CONFLICT")

internal fun menuLimitReached() = ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, "MENU_LIMIT_REACHED")

internal fun invalidFields(paths: List<String>) =
    ProblemException(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", paths.map { ApiError("INVALID_FIELD", it) })
