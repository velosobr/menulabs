package io.github.velosobr.menulabs.bff.storefront.page

import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.readValue

@Component
class StorefrontAssets(@Value("classpath:/storefront/manifest.json") manifest: Resource, jsonMapper: JsonMapper) {

    private val urls: Map<String, String> = manifest.inputStream.use { jsonMapper.readValue(it) }

    fun urlOf(name: String): String = urls.getValue(name)
}
