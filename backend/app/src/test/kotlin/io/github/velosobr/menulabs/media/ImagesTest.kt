package io.github.velosobr.menulabs.media

import io.github.velosobr.menulabs.BackendTest
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.util.LinkedMultiValueMap
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.util.UUID

@ActiveProfiles("local")
abstract class ImagesTest : BackendTest() {

    protected val store: UUID = UUID.randomUUID()
    protected val otherStore: UUID = UUID.randomUUID()
    protected val ownerToken: String by lazy { signInAsOwnerOf(store, otherStore) }

    protected val photo: ByteArray by lazy { picture(1600, 1200).encoded("jpeg") }

    protected fun upload(content: ByteArray, storeId: UUID = store, fileName: String = "photo.jpg"): RestTestClient.ResponseSpec {
        val form = LinkedMultiValueMap<String, Any>()
        form.add("file", object : ByteArrayResource(content) {
            override fun getFilename() = fileName
        })
        return client.post().uri("/stores/$storeId/images")
            .headers { headers -> headers.setBearerAuth(ownerToken) }
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(form)
            .exchange()
    }

    protected fun RestTestClient.ResponseSpec.json(expectedStatus: Int): JsonNode =
        JsonMapper.shared().readTree(expectStatus().isEqualTo(expectedStatus).expectBody(String::class.java).returnResult().responseBody)
}
