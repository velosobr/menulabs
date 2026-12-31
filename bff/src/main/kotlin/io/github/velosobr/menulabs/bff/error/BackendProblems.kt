package io.github.velosobr.menulabs.bff.error

import org.springframework.stereotype.Component
import org.springframework.web.client.HttpClientErrorException
import tools.jackson.core.JacksonException
import tools.jackson.databind.json.JsonMapper

private val mistakesOfTheBff = setOf(ProblemCode.METHOD_NOT_ALLOWED, ProblemCode.NOT_ACCEPTABLE, ProblemCode.UNSUPPORTED_MEDIA_TYPE)

@Component
class BackendProblems(private val jsonMapper: JsonMapper) {

    /** Returns null when the answer does not follow the contract of the clients. */
    fun problemOf(ex: HttpClientErrorException): Problem? =
        try {
            jsonMapper.readValue(ex.responseBodyAsByteArray, Problem::class.java)
                ?.takeIf { it.status == ex.statusCode.value() && it.code !in mistakesOfTheBff }
        } catch (_: JacksonException) {
            null
        }
}
