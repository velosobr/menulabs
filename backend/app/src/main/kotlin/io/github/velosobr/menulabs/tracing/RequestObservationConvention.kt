package io.github.velosobr.menulabs.tracing

import io.micrometer.common.KeyValues
import org.springframework.http.server.observation.DefaultServerRequestObservationConvention
import org.springframework.http.server.observation.ServerRequestObservationContext
import org.springframework.stereotype.Component

@Component
class RequestObservationConvention : DefaultServerRequestObservationConvention() {

    override fun getHighCardinalityKeyValues(context: ServerRequestObservationContext): KeyValues = KeyValues.empty()
}
