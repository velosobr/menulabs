package io.github.velosobr.menulabs.app.core.data

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import java.util.concurrent.TimeUnit
import okhttp3.ConnectionPool

// OkHttp sends a request again by default when the connection drops, even a POST.
// Without that, a write fails on an idle connection that the server already closed, so none is kept.
internal fun createHttpEngine(): HttpClientEngine = OkHttp.create {
    config {
        retryOnConnectionFailure(false)
        connectionPool(ConnectionPool(maxIdleConnections = 0, keepAliveDuration = 1, TimeUnit.MILLISECONDS))
    }
}
