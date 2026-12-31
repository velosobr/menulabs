package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.PublicStore
import io.github.velosobr.menulabs.shared.Money
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.springframework.core.io.ClassPathResource
import org.springframework.http.HttpStatus
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

private val renderer = PageRenderer(StorefrontAssets(ClassPathResource("storefront/manifest.json"), JsonMapper()), PortugueseTexts())

fun pageOf(store: PublicStore, menu: StoreMenu, now: Instant): Document {
    val answer = renderer.render(HttpStatus.OK, store.name) { storePage(store, menu, now.atZone(ZoneId.of(store.timeZone)), it) }
    return Jsoup.parse(checkNotNull(answer.body))
}

fun JsonNode.toPublicStore() = PublicStore(
    this["name"].asString(),
    this["slug"].asString(),
    this["url"].asString(),
    this["currency"].asString(),
    this["timeZone"].asString(),
    this["brandColor"].textOrNull(),
)

fun JsonNode.toStoreMenu() = StoreMenu(
    availability = this["availability"].toAvailability(),
    hours = this["hours"].values().map {
        OpeningHours(DayOfWeek.valueOf(it["day"].asString()), LocalTime.parse(it["opens"].asString()), LocalTime.parse(it["closes"].asString()))
    },
    fulfillment = Fulfillment(this["fulfillment"]["delivery"].toDelivery(), this["fulfillment"]["minimumOrder"].toMoney()),
    sections = this["menu"]["categories"].values().map { category ->
        MenuSection(category["id"].asString(), category["name"].asString(), category["products"].values().map { it.toMenuProduct() })
    },
)

private fun JsonNode.toAvailability(): StoreAvailability = when (this["reason"].textOrNull()) {
    null -> StoreAvailability.Open
    "STORE_PAUSED" -> StoreAvailability.Paused
    else -> StoreAvailability.Closed(this["nextOpening"].textOrNull()?.let(Instant::parse))
}

private fun JsonNode.toDelivery(): Delivery? = when {
    isNull -> null
    this["mode"].asString() == "FIXED" -> Delivery.Fixed(this["fee"].toMoney())
    else -> Delivery.ByNeighborhood(this["areas"].values().map { DeliveryArea(it["id"].asString(), it["name"].asString(), it["fee"].toMoney()) })
}

private fun JsonNode.toMenuProduct() = MenuProduct(
    this["id"].asString(),
    this["name"].asString(),
    this["description"].textOrNull(),
    this["price"].takeUnless { it.isNull }?.toMoney() ?: this["variants"].first()["price"].toMoney(),
)

private fun JsonNode.toMoney() = Money(asLong())

private fun JsonNode.textOrNull(): String? = takeUnless { it.isNull }?.asString()
