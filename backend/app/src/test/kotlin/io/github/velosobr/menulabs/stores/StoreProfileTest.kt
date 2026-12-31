package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.media.UnusedImageRemoval
import io.github.velosobr.menulabs.media.encoded
import io.github.velosobr.menulabs.media.picture
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.util.LinkedMultiValueMap
import tools.jackson.databind.JsonNode
import java.time.Duration
import java.time.Instant
import java.util.UUID

private val photo = picture(400, 300).encoded("jpeg")

class StoreProfileTest : StoresTest() {

    @Autowired
    private lateinit var unusedImageRemoval: UnusedImageRemoval

    private lateinit var owner: String
    private lateinit var store: JsonNode

    @BeforeEach
    fun openStore() {
        owner = openAccount()
        store = createStore(owner).json(expectedStatus = 201)
    }

    @Test
    fun `the owner changes the brand`() {
        val (logo, cover) = List(2) { uploadImage() }

        val changed = save(name = " Sopa da Lua ", brandColor = "#c62e1f", logoId = logo.id, coverId = cover.id, whatsappPhone = "+5511900000000")
            .json(expectedStatus = 200)

        assertEquals(
            parse(
                """
                {"name":"Sopa da Lua","slug":"$slug","url":"https://menulabs.example/$slug","currency":"BRL","timeZone":"America/Sao_Paulo",
                 "brandColor":"#C62E1F","logo":$logo,"cover":$cover,"whatsappPhone":"+5511900000000"}
                """,
            ),
            changed["profile"],
        )
        assertEquals(2, changed["profileVersion"].asInt())
        assertEquals(changed, current())
        assertEquals("Sopa da Lua", storesOf(owner).single()["name"].asString())
    }

    @Test
    fun `the owner removes the brand`() {
        val (logo, cover) = List(2) { uploadImage().id }
        save(brandColor = "#C62E1F", logoId = logo, coverId = cover, whatsappPhone = "+5511900000000").expectStatus().isOk

        save(version = 2).expectStatus().isOk

        assertEquals(store["profile"], current()["profile"])
    }

    @Test
    fun `an invalid color changes nothing`() {
        val problem = save(name = "Sopa da Lua", brandColor = "red").json(expectedStatus = 422)

        assertEquals("RULE_VIOLATION", problem["code"].asString())
        assertEquals(parse("""[{"code":"BRAND_COLOR_INVALID","path":"brandColor"}]"""), problem["errors"])
        assertEquals(store, current())
    }

    @ParameterizedTest
    @CsvSource(
        "'', pastel, +5511900000000, 1, name",
        "Pastel, Pastel, +5511900000000, 1, slug",
        "Pastel, pastel, 11900000000, 1, whatsappPhone",
        "Pastel, pastel, +5511900000000, 0, version",
    )
    fun `an invalid field changes nothing`(name: String, slug: String, phone: String, version: Int, field: String) {
        val problem = save(name = name, slug = slug, whatsappPhone = phone, version = version).json(expectedStatus = 400)

        assertEquals(parse("""[{"code":"INVALID_FIELD","path":"$field"}]"""), problem["errors"])
        assertEquals(store, current())
    }

    @Test
    fun `the image of another store is refused like one that does not exist`() {
        val otherOwner = openAccount()
        val otherStore = createStore(otherOwner, "$slug-other").json(expectedStatus = 201)
        val foreign = uploadImage(otherStore, otherOwner).id
        val own = uploadImage().id

        val answers = listOf(foreign, "${UUID.randomUUID()}").map { save(slug = "$slug-new", logoId = own, coverId = it).json(expectedStatus = 400) }

        assertEquals(parse("""{"status":400,"title":"Bad Request","code":"VALIDATION_FAILED","errors":[{"code":"INVALID_FIELD","path":"coverId"}]}"""), answers[0])
        assertEquals(answers[0], answers[1])
        assertEquals(store, current())
        createStore(openAccount(), "$slug-new").expectStatus().isCreated
    }

    @Test
    fun `a replaced logo is removed after a day, and the images in use stay`() {
        val (oldLogo, newLogo, cover) = List(3) { uploadImage() }
        save(logoId = oldLogo.id, coverId = cover.id).expectStatus().isOk
        save(version = 2, logoId = newLogo.id, coverId = cover.id).expectStatus().isOk

        unusedImageRemoval.removeUnusedImages(Instant.now() + Duration.ofHours(25))

        assertEquals(listOf(404, 200, 200), listOf(oldLogo, newLogo, cover).map { send(HttpMethod.GET, "/images/${it.id}/320.webp", accessToken = null).status() })
    }

    @Test
    fun `an edit over an old version is refused and changes nothing`() {
        save(name = "Sopa da Lua").expectStatus().isOk
        val saved = current()

        assertEquals("EDIT_CONFLICT", save(name = "Tapioca do Porto", slug = "$slug-new").code(expectedStatus = 409))
        assertEquals("EDIT_CONFLICT", save(name = "Tapioca do Porto", version = 3).code(expectedStatus = 409))

        assertEquals(saved, current())
    }

    @Test
    fun `only one of the simultaneous edits is accepted`() {
        val answers = atTheSameTime(8) { save(name = "Pastel $it").status() }

        assertEquals(listOf(200) + List(7) { 409 }, answers.sorted())
        assertEquals("Pastel ${answers.indexOf(200)}", current()["profile"]["name"].asString())
        assertEquals(2, current()["profileVersion"].asInt())
    }

    @Test
    fun `a store keeps its old link and may return to it`() {
        val moved = save(slug = "$slug-new").json(expectedStatus = 200)
        assertEquals("https://menulabs.example/$slug-new", moved["profile"]["url"].asString())

        assertEquals("SLUG_UNAVAILABLE", createStore(openAccount(), slug).code(expectedStatus = 409))
        val other = openAccount()
        val otherStore = createStore(other, "$slug-other").json(expectedStatus = 201)
        assertEquals("SLUG_UNAVAILABLE", save(otherStore, other, slug = slug).code(expectedStatus = 409))

        assertEquals(slug, save(version = 2, slug = slug).json(expectedStatus = 200)["profile"]["slug"].asString())
    }

    @Test
    fun `a reserved link is refused`() {
        assertEquals("SLUG_UNAVAILABLE", save(slug = "images").code(expectedStatus = 409))
        assertEquals(store, current())
    }

    @Test
    fun `simultaneous stores that want the same new link do not share it`() {
        val owners = List(6) { openAccount() }
        val stores = owners.mapIndexed { index, account -> createStore(account, "$slug-$index").json(expectedStatus = 201) }

        val statuses = atTheSameTime(owners.size) { save(stores[it], owners[it], slug = "$slug-new").status() }

        assertEquals(listOf(200) + List(5) { 409 }, statuses.sorted())
    }

    @Test
    fun `a store has up to five links, and the old ones do not count again`() {
        val links = List(4) { "$slug-$it" }
        links.forEachIndexed { index, link -> save(version = index + 1, slug = link).expectStatus().isOk }
        val full = current()

        assertEquals("SLUG_LIMIT_REACHED", save(version = 5, slug = "$slug-new").code(expectedStatus = 422))

        assertEquals(full, current())
        save(version = 5, slug = slug).expectStatus().isOk
        createStore(openAccount(), "$slug-new").expectStatus().isCreated
    }

    private val JsonNode.id: String get() = this["id"].asString()

    private fun current(): JsonNode = getStore(store.id, owner).json(expectedStatus = 200)

    private fun save(
        store: JsonNode = this.store,
        accessToken: String = owner,
        version: Int = 1,
        name: String = "Pastel da Feira",
        slug: String = this.slug,
        brandColor: String? = null,
        logoId: String? = null,
        coverId: String? = null,
        whatsappPhone: String? = null,
    ): RestTestClient.ResponseSpec {
        val fields = listOf("name" to name, "slug" to slug, "brandColor" to brandColor, "logoId" to logoId, "coverId" to coverId, "whatsappPhone" to whatsappPhone)
            .joinToString { (field, value) -> """"$field":${value?.let { "\"$it\"" }}""" }
        return send(HttpMethod.PUT, "/stores/${store.id}/profile", accessToken, """{"version":$version,$fields}""")
    }

    private fun uploadImage(store: JsonNode = this.store, accessToken: String = owner): JsonNode {
        val form = LinkedMultiValueMap<String, Any>()
        form.add("file", object : ByteArrayResource(photo) {
            override fun getFilename() = "photo.jpg"
        })
        return client.post().uri("/stores/${store.id}/images")
            .headers { it.setBearerAuth(accessToken) }
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(form)
            .exchange()
            .json(expectedStatus = 201)
    }
}
