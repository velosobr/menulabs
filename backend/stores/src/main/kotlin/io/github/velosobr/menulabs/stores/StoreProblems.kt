package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.common.api.ApiError
import io.github.velosobr.menulabs.common.api.ProblemException
import org.springframework.http.HttpStatus

internal fun storeNotFound() = ProblemException(HttpStatus.NOT_FOUND, "NOT_FOUND")

internal fun slugUnavailable() = ProblemException(HttpStatus.CONFLICT, "SLUG_UNAVAILABLE")

internal fun editConflict() = ProblemException(HttpStatus.CONFLICT, "EDIT_CONFLICT")

internal fun invalidFields(paths: Collection<String>) =
    ProblemException(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", paths.map { ApiError("INVALID_FIELD", it) })
