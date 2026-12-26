package io.github.velosobr.menulabs.bff.tracing

import io.micrometer.common.KeyValues
import org.springframework.http.client.observation.ClientRequestObservationContext
import org.springframework.http.client.observation.DefaultClientRequestObservationConvention
import org.springframework.http.server.observation.DefaultServerRequestObservationConvention
import org.springframework.http.server.observation.ServerRequestObservationContext
import org.springframework.stereotype.Component

@Component
class ReceivedRequestObservationConvention : DefaultServerRequestObservationConvention() {

    override fun getHighCardinalityKeyValues(context: ServerRequestObservationContext): KeyValues = KeyValues.empty()
}

@Component
class SentRequestObservationConvention : DefaultClientRequestObservationConvention() {

    override fun getHighCardinalityKeyValues(context: ClientRequestObservationContext): KeyValues = KeyValues.empty()
}
