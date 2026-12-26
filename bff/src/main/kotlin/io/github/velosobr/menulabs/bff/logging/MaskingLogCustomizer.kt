package io.github.velosobr.menulabs.bff.logging

import org.springframework.boot.json.JsonWriter
import org.springframework.boot.logging.structured.StructuredLoggingJsonMembersCustomizer

class MaskingLogCustomizer : StructuredLoggingJsonMembersCustomizer<Any> {

    override fun customize(members: JsonWriter.Members<Any>) {
        members.applyingValueProcessor(JsonWriter.ValueProcessor.of(String::class.java) { it?.let(::maskPersonalData) })
    }
}
