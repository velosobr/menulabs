package io.github.velosobr.menulabs.orders

import com.fasterxml.jackson.annotation.JsonInclude
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import java.util.UUID

/** Recognizes a request that was sent again. The hash comes from the data of the customer, so it is personal too. */
class RequestKey(val value: UUID, val hash: ByteArray)

@Component
class RequestKeys(jsonMapper: JsonMapper) {

    private val compactMapper = jsonMapper.rebuild()
        .changeDefaultPropertyInclusion { it.withValueInclusion(JsonInclude.Include.NON_NULL) }
        .build()

    /** A missing field and a null one make the same hash, and so does a new field that the client does not send. */
    fun keyOf(value: UUID, source: OrderSource, request: PlaceOrderRequest) =
        RequestKey(value, sha256("$source ${compactMapper.writeValueAsString(request)}"))
}
