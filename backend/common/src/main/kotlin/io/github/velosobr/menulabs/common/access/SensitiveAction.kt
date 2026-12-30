package io.github.velosobr.menulabs.common.access

/** The route needs a password typed in the last minutes, or answers `REAUTHENTICATION_REQUIRED`. */
@Target(AnnotationTarget.FUNCTION)
annotation class SensitiveAction
