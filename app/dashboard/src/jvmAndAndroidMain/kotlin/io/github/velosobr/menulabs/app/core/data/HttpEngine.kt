package io.github.velosobr.menulabs.app.core.data

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp

// OkHttp sends a request again by default when the connection drops, even a POST.
internal fun createHttpEngine(): HttpClientEngine = OkHttp.create {
    config { retryOnConnectionFailure(false) }
}
