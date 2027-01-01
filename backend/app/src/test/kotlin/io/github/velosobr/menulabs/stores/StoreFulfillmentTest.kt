package io.github.velosobr.menulabs.stores

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

class StoreFulfillmentTest : StoreSettingsTest() {

    @Test
    fun `a new store neither delivers nor offers pickup`() {
        assertEquals(parse("""{"delivery":null,"pickupEnabled":false,"minimumOrder":0,"address":null}"""), store["fulfillment"])
        assertEquals(1, store["fulfillmentVersion"].asInt())
    }

    @Test
    fun `each neighborhood has its own fee, and the order is kept`() {
        val wanted = fulfillment(byNeighborhood(area("centro", "Centro", 400), area("beira-rio", "Beira-Rio", 0)), pickupEnabled = true, minimumOrder = 2000)

        val changed = saveFulfillment(wanted).json(expectedStatus = 200)

        assertEquals(parse(wanted), changed["fulfillment"])
        assertEquals(2, changed["fulfillmentVersion"].asInt())
        assertEquals(listOf(store["hoursVersion"], store["profileVersion"]), listOf(changed["hoursVersion"], changed["profileVersion"]))
        assertEquals(changed, current())
    }

    @Test
    fun `the owner changes to a fixed fee, and then stops everything`() {
        val fixed = fulfillment("""{"mode":"FIXED","fee":500}""", pickupEnabled = false, address = null)
        assertEquals(parse(fixed), saveFulfillment(fixed).json(expectedStatus = 200)["fulfillment"])

        val none = fulfillment(delivery = null, pickupEnabled = false, address = null)

        assertEquals(parse(none), saveFulfillment(none, version = 2).json(expectedStatus = 200)["fulfillment"])
    }

    @Test
    fun `names and address are saved without spaces around`() {
        val changed = saveFulfillment(fulfillment(byNeighborhood(area("a", "  Vila Nova ", 100)), address = ADDRESS.replace("100", " 100 "))).json(expectedStatus = 200)

        assertEquals("Vila Nova", changed["fulfillment"]["delivery"]["areas"][0]["name"].asString())
        assertEquals("100", changed["fulfillment"]["address"]["number"].asString())
    }

    @Test
    fun `pickup without an address is refused`() {
        assertRefused(saveFulfillment(fulfillment(pickupEnabled = true, address = null)), "fulfillment.address")
    }

    @Test
    fun `repeated neighborhoods are refused, by ID and by name`() {
        val areas = byNeighborhood(area("a", "Centro", 400), area("a", "Vila Nova", 500), area("b", " centro ", 600))

        assertRefused(saveFulfillment(fulfillment(areas)), "fulfillment.delivery.areas[1].id", "fulfillment.delivery.areas[2].name")
    }

    @Test
    fun `a store has from 1 to 200 neighborhoods`() {
        val areas = List(201) { area("area-$it", "Bairro $it", it.toLong()) }

        assertRefused(saveFulfillment(fulfillment(byNeighborhood())), "fulfillment.delivery.areas")
        assertRefused(saveFulfillment(fulfillment(byNeighborhood(*areas.toTypedArray()))), "fulfillment.delivery.areas")
        saveFulfillment(fulfillment(byNeighborhood(*areas.take(200).toTypedArray()))).expectStatus().isOk
    }

    @ParameterizedTest
    @CsvSource("-1, 0, delivery.fee", "10000000, 0, delivery.fee", "0, -1, minimumOrder", "0, 10000000, minimumOrder")
    fun `a value out of the limits is refused`(fee: Long, minimumOrder: Long, field: String) {
        assertRefused(saveFulfillment(fulfillment("""{"mode":"FIXED","fee":$fee}""", minimumOrder = minimumOrder)), "fulfillment.$field")
    }

    @ParameterizedTest
    @CsvSource("a/b, Centro, 0, id", "'', Centro, 0, id", "a, ' ', 0, name", "a, Centro, 10000000, fee", "a, Centro, -1, fee")
    fun `an invalid neighborhood is refused`(id: String, name: String, fee: Long, field: String) {
        assertRefused(saveFulfillment(fulfillment(byNeighborhood(area(id, name, fee)))), "fulfillment.delivery.areas[0].$field")
    }

    @ParameterizedTest
    @ValueSource(strings = ["street", "number", "neighborhood", "city", "state"])
    fun `an address is complete, even without pickup`(field: String) {
        val blank = parse(ADDRESS).properties().joinToString(prefix = "{", postfix = "}") { (name, value) -> """"$name":${if (name == field) "\" \"" else "$value"}""" }

        assertRefused(saveFulfillment(fulfillment(address = blank)), "fulfillment.address.$field")
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "{}",
            """{"version":1}""",
            """{"version":1,"fulfillment":{}}""",
            """{"version":1,"fulfillment":{"delivery":null,"minimumOrder":0}}""",
            """{"version":1,"fulfillment":{"delivery":null,"pickupEnabled":false}}""",
            """{"version":1,"fulfillment":{"delivery":{"fee":1},"pickupEnabled":false,"minimumOrder":0}}""",
            """{"version":1,"fulfillment":{"delivery":{"mode":"FIXED"},"pickupEnabled":false,"minimumOrder":0}}""",
            """{"version":1,"fulfillment":{"delivery":{"mode":"BY_DISTANCE","fee":1},"pickupEnabled":false,"minimumOrder":0}}""",
            """{"fulfillment":{"delivery":null,"pickupEnabled":false,"minimumOrder":0}}""",
        ],
    )
    fun `an incomplete request is refused`(body: String) {
        change("fulfillment", body).expectStatus().isBadRequest

        assertEquals(store, current())
    }

    @Test
    fun `an edit over an old version is refused and changes nothing`() {
        val saved = saveFulfillment(fulfillment(byNeighborhood(area("a", "Centro", 400)))).json(expectedStatus = 200)

        assertEquals("EDIT_CONFLICT", saveFulfillment(fulfillment(byNeighborhood(area("a", "Centro", 300)))).code(expectedStatus = 409))

        assertEquals(saved, current())
    }

    @Test
    fun `only one of the simultaneous edits is accepted`() {
        val answers = atTheSameTime(8) { saveFulfillment(fulfillment("""{"mode":"FIXED","fee":$it}""")).status() }

        assertEquals(listOf(200) + List(7) { 409 }, answers.sorted())
        assertEquals(answers.indexOf(200), current()["fulfillment"]["delivery"]["fee"].asInt())
    }

    @Test
    fun `hours, delivery and pause changed at the same time are all kept`() {
        val delivery = fulfillment("""{"mode":"FIXED","fee":700}""")

        val answers = atTheSameTime(3) { listOf({ saveHours(allWeek) }, { saveFulfillment(delivery) }, { pause() })[it]().status() }

        assertEquals(listOf(200, 200, 200), answers)
        val saved = current()
        assertEquals(listOf(parse(allWeek), parse(delivery)), listOf(saved["hours"], saved["fulfillment"]))
        assertEquals("STORE_PAUSED", saved["availability"]["reason"].asString())
    }

    @Test
    fun `the same ID is another neighborhood in another store`() {
        val otherOwner = openAccount()
        val other = createStore(otherOwner, "$slug-other").json(expectedStatus = 201)
        saveFulfillment(fulfillment(byNeighborhood(area("a", "Centro", 400)))).expectStatus().isOk

        change("fulfillment", """{"version":1,"fulfillment":${fulfillment(byNeighborhood(area("a", "Porto", 900)))}}""", other.id, otherOwner).expectStatus().isOk

        assertEquals("Centro", current()["fulfillment"]["delivery"]["areas"][0]["name"].asString())
    }

    @Test
    fun `the store of someone else is out of reach`() {
        val body = """{"version":1,"fulfillment":${fulfillment("""{"mode":"FIXED","fee":1}""")}}"""

        assertEquals("NOT_FOUND", change("fulfillment", body, accessToken = openAccount()).code(expectedStatus = 404))

        assertEquals(store, current())
    }
}
