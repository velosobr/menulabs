package io.github.velosobr.menulabs.app.core.data.session

import io.github.velosobr.menulabs.app.core.domain.ApiResult
import io.github.velosobr.menulabs.app.core.domain.session.Access
import io.github.velosobr.menulabs.app.core.domain.session.Session
import io.ktor.client.HttpClient
import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode

/** The request was not sent, or was refused, because the session has no access now. */
internal class NoAccessException(val failure: ApiResult.Failure) : Exception()

/** The same client, for the routes that need a session. */
internal fun HttpClient.signedInWith(session: Session): HttpClient = config {
    install(
        createClientPlugin("SessionAccess") {
            on(Send) { request ->
                val access = session.getAccess().orThrow()
                request.identifyWith(access)
                val answer = proceed(request)
                if (answer.response.status != HttpStatusCode.Unauthorized) return@on answer
                request.identifyWith(session.renewAccess(access).orThrow())
                proceed(request)
            }
        },
    )
}

private fun HttpRequestBuilder.identifyWith(access: Access) {
    headers[HttpHeaders.Authorization] = "Bearer ${access.token}"
}

private fun ApiResult<Access>.orThrow(): Access = when (this) {
    is ApiResult.Success -> value
    is ApiResult.Failure -> throw NoAccessException(this)
}
