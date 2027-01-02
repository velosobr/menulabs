package io.github.velosobr.menulabs.common.access

/** For a route where only part of the requests is sensitive. The others use [SensitiveAction]. */
fun interface RecentPassword {

    /** Answers `REAUTHENTICATION_REQUIRED` when the caller did not type the password in the last minutes. */
    fun requireRecentPassword()
}
