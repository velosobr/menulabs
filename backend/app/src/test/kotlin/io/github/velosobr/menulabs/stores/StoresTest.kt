package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.accounts.AccountsTest
import io.github.velosobr.menulabs.media.encoded
import io.github.velosobr.menulabs.media.picture
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.util.LinkedMultiValueMap
import tools.jackson.databind.JsonNode
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors

private val photo = picture(400, 300).encoded("jpeg")

abstract class StoresTest : AccountsTest() {

    protected val slug = "pastel-${UUID.randomUUID().toString().take(13)}"

    protected fun openAccount(): String = register(email = "${UUID.randomUUID()}@example.com").json(expectedStatus = 201).accessToken

    protected fun createStore(accessToken: String?, slug: String = this.slug, name: String = "Pastel da Feira"): RestTestClient.ResponseSpec =
        post("/stores", """{"name":"$name","slug":"$slug"}""", accessToken)

    protected fun getStore(storeId: String, accessToken: String?): RestTestClient.ResponseSpec = send(HttpMethod.GET, "/stores/$storeId", accessToken)

    protected fun send(method: HttpMethod, path: String, accessToken: String?, body: String? = null): RestTestClient.ResponseSpec {
        val request = client.method(method).uri(path).headers { headers -> accessToken?.let(headers::setBearerAuth) }
        return (body?.let { request.contentType(MediaType.APPLICATION_JSON).body(it) } ?: request).exchange()
    }

    protected fun RestTestClient.ResponseSpec.code(expectedStatus: Int): String = json(expectedStatus)["code"].asString()

    protected fun RestTestClient.ResponseSpec.status(): Int = returnResult(String::class.java).status.value()

    protected fun storesOf(accessToken: String): List<JsonNode> = getAccount(accessToken).json(expectedStatus = 200)["stores"].values().toList()

    protected val JsonNode.id: String get() = this["id"].asString()

    protected fun uploadImage(storeId: String, accessToken: String): JsonNode = sendImage(storeId, accessToken).json(expectedStatus = 201)

    protected fun sendImage(storeId: String, accessToken: String?): RestTestClient.ResponseSpec {
        val form = LinkedMultiValueMap<String, Any>()
        form.add("file", object : ByteArrayResource(photo) {
            override fun getFilename() = "photo.jpg"
        })
        return client.post().uri("/stores/$storeId/images")
            .headers { headers -> accessToken?.let(headers::setBearerAuth) }
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(form)
            .exchange()
    }

    protected fun <T> atTheSameTime(times: Int, block: (Int) -> T): List<T> {
        val start = CyclicBarrier(times)
        return Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            List(times) { index ->
                executor.submit(
                    Callable {
                        start.await()
                        block(index)
                    },
                )
            }.map { it.get() }
        }
    }
}
