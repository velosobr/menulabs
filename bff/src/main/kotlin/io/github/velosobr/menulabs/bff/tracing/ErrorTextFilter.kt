package io.github.velosobr.menulabs.bff.tracing

import io.micrometer.tracing.exporter.FinishedSpan
import io.micrometer.tracing.exporter.SpanFilter
import io.micrometer.tracing.otel.bridge.OtelFinishedSpan
import io.opentelemetry.sdk.trace.data.DelegatingSpanData
import io.opentelemetry.sdk.trace.data.EventData
import io.opentelemetry.sdk.trace.data.SpanData
import io.opentelemetry.sdk.trace.data.StatusData
import org.springframework.stereotype.Component

@Component
class ErrorTextFilter : SpanFilter {

    override fun map(span: FinishedSpan): FinishedSpan =
        OtelFinishedSpan.fromOtel(SpanWithoutErrorText(OtelFinishedSpan.toOtel(span)))
}

// The message of an HTTP client exception carries the URL or the body, and OpenTelemetry copies it to the events and to the status.
private class SpanWithoutErrorText(span: SpanData) : DelegatingSpanData(span) {

    override fun getEvents(): List<EventData> = emptyList()

    override fun getStatus(): StatusData = StatusData.create(super.getStatus().statusCode, "")
}
