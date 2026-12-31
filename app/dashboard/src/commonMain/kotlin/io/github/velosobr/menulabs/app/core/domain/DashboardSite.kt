package io.github.velosobr.menulabs.app.core.domain

/** The web dashboard, where an account and a store are created. */
class DashboardSite(val homeUrl: String) {
    val address = homeUrl.substringAfter("://")
    val signUpUrl = "$homeUrl/sign-up"
    val recoverPasswordUrl = "$homeUrl/recover-password"
}
