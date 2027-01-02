package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.contract.ClientContract
import io.github.velosobr.menulabs.bff.store.Image
import io.github.velosobr.menulabs.bff.store.ImageSource
import io.github.velosobr.menulabs.bff.store.PublicStore
import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.store.StoreAddress
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Product
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime

const val HOSTILE_TEXT = """<script>document.title='hacked'</script>"><img src=x onerror="document.title='hacked'">'&amp;"""
const val HOSTILE_COLOR = "red}</style><script>document.title='hacked'</script>"

// Same address as StorefrontPreview, because the pages only accept images of their own address.
const val SAMPLE_SITE_URL = "http://localhost:8082"
const val SAMPLE_IMAGES_URL = "$SAMPLE_SITE_URL/sample-images"

data class SampleStorefront(val store: Store, val menu: StoreMenu)

/** A Wednesday, at 17:00 in the time zone of the sample stores. */
val sampleNow: Instant = Instant.parse("2026-12-30T20:00:00Z")

val everyDay = DayOfWeek.entries.toList()
private val everyPayment = PaymentMethod.entries.toList()
private val noon = hours(everyDay, "11:00", "00:00")
private val fixedDelivery = Fulfillment(Delivery.Fixed(Money(500)), minimumOrder = Money(2000))

val emptyMenu = StoreMenu(StoreAvailability.Closed(nextOpening = null), emptyList(), Fulfillment(delivery = null, Money.ZERO), emptyList())
internal val openMenu = StoreMenu(StoreAvailability.Open, noon, fixedDelivery, emptyList(), everyPayment)

val storeWithPhotos = storefront(
    PublicStore(
        "Forno da Vila",
        "forno-da-vila",
        "https://menulabs.example/forno-da-vila",
        "BRL",
        "America/Sao_Paulo",
        brandColor = "#F2B01E",
        logo = image("logo", 200 to 100, 400 to 200),
        cover = image("cover", 640 to 360, 1280 to 720),
    ),
    MenuSection(
        "pizzas",
        "Pizzas",
        listOf(
            MenuProduct("marguerita", "Marguerita", "Molho de tomate, muçarela e manjericão", Money(4200), image("marguerita", 320 to 240)),
            MenuProduct(
                Product("quatro-queijos", "Quatro queijos", available = true, price = Money(124_890), groups = emptyList()),
                description = null,
                photo = image("missing", 320 to 240),
            ),
            pizza,
        ),
    ),
    MenuSection("bebidas", "Bebidas", listOf(MenuProduct("agua", "Água", "Garrafa de 500 ml", Money(400)))),
)

val storeWithoutPhotos = storefront(
    PublicStore("Marmita da Lu", "marmita-da-lu", "https://menulabs.example/marmita-da-lu", "BRL", "America/Sao_Paulo", "#1F7A3D"),
    MenuSection(
        "hoje",
        "Hoje",
        listOf(
            MenuProduct("tigela", "Tigela da casa", "Arroz, ovo, legumes e carne refogada", Money(2400)).copy(allergens = "Contém ovo."),
            MenuProduct("frango", "Frango com salada", "Frango grelhado, ovo, milho e repolho roxo", Money(2600)),
            MenuProduct("suco", "Suco de laranja", "Copo de 300 ml", Money(800)),
            lunchBox,
        ),
    ),
    menu = StoreMenu(
        StoreAvailability.Closed(Instant.parse("2026-12-31T14:00:00Z")),
        hours(everyDay, "11:00", "15:00"),
        Fulfillment(Delivery.ByNeighborhood(listOf(DeliveryArea("jardim", "Jardim", Money(700)), DeliveryArea("centro", "Centro", Money(400)))), Money.ZERO),
        emptyList(),
        everyPayment,
    ),
)

val storeByNeighborhood = storefront(
    storeWithoutPhotos.store.profile.copy(slug = "marmita-da-lu-aberta"),
    *storeWithoutPhotos.menu.sections.toTypedArray(),
    menu = storeWithoutPhotos.menu.copy(availability = StoreAvailability.Open),
)

/** How the page of the store above becomes when something changes. */
private val changesByNeighborhood = with(storeByNeighborhood) {
    val areas = (menu.fulfillment.delivery as Delivery.ByNeighborhood).areas
    fun with(areas: List<DeliveryArea>) = menu.copy(fulfillment = menu.fulfillment.copy(delivery = Delivery.ByNeighborhood(areas)))
    fun with(change: (MenuProduct) -> MenuProduct) = menu.copy(sections = menu.sections.map { it.copy(products = it.products.map(change)) })
    mapOf(
        "sem-jardim" to with(areas.filter { it.id != "jardim" }),
        "taxa-maior" to with(areas.map { it.copy(fee = it.fee + Money(200)) }),
        "tigela-mais-cara" to with { if (it.id == "tigela") it.copy(product = it.product.copy(price = Money(2600))) else it },
        "tigela-mais-barata" to with { if (it.id == "tigela") it.copy(product = it.product.copy(price = Money(2100))) else it },
        "sem-suco" to with { if (it.id == "suco") it.copy(product = it.product.copy(available = false)) else it },
        "sem-pagamento" to menu.copy(paymentMethods = emptyList()),
        "sem-nada" to with { it.copy(product = it.product.copy(available = false)) },
        "pausada" to menu.copy(availability = StoreAvailability.Paused),
        "fechada" to menu.copy(availability = StoreAvailability.Closed(Instant.parse("2026-12-31T14:00:00Z"))),
    ).map { (name, changed) -> SampleStorefront(store.copy(profile = store.profile.copy(slug = "${store.profile.slug}-$name")), changed) }
}

val hostileStore = storefront(
    PublicStore(HOSTILE_TEXT, "hostil", "https://menulabs.example/hostil", "BRL", "America/Sao_Paulo", HOSTILE_COLOR),
    MenuSection(HOSTILE_TEXT, HOSTILE_TEXT, listOf(MenuProduct(HOSTILE_TEXT, HOSTILE_TEXT, HOSTILE_TEXT, Money(100)).copy(allergens = HOSTILE_TEXT), hostileProduct)),
    menu = emptyMenu,
)

val pausedStore = storefront(
    PublicStore("Roxo Gelado", "roxo-gelado", "https://menulabs.example/roxo-gelado", "BRL", "America/Sao_Paulo", "#6B2C91"),
    MenuSection(
        "copos",
        "Copos",
        listOf(
            cup.copy(cup.product.copy(available = false), photo = null, isFeatured = true),
            MenuProduct("shake", "Shake de chocolate", "Com biscoito e calda", Money(1900)),
            MenuProduct("agua", "Água", "Garrafa de 500 ml", Money(400)),
        ),
    ),
    MenuSection("novidades", "Novidades", emptyList()),
    menu = openMenu.copy(availability = StoreAvailability.Paused),
)

val openIceCreamStore = storefront(
    pausedStore.store.profile.copy(slug = "roxo-gelado-aberta"),
    MenuSection("copos", "Copos", listOf(cup)),
)

/** How the pages of the two stores above become when something changes. */
private val changedStores = listOf(
    changed("sem-banana", cup) { it.withoutOptions("banana") },
    changed("sem-banana-nem-kiwi", cup) { it.withoutOptions("banana", "kiwi") },
    changed("sem-500-ml", cup) { product -> product.copy(variants = product.variants.map { if (it.id == "medium") it.copy(available = false) else it }) },
    changed("sem-acai", cup) { it.copy(available = false) },
    changed("granola-mais-cara", cup) { product ->
        product.copy(groups = product.groups.map { group -> group.copy(options = group.options.map { if (it.id == "granola") it.copy(price = Money(900)) else it }) })
    },
    changed("sem-barbecue", burger) { it.withoutOptions("barbecue") },
    changed("fechada", cup, StoreAvailability.Closed(Instant.parse("2026-12-31T14:00:00Z"))) { it },
)

private fun changed(name: String, product: MenuProduct, availability: StoreAvailability = StoreAvailability.Open, change: (Product) -> Product): SampleStorefront {
    val store = if (product == burger) storeWithManyPhotos else openIceCreamStore
    return storefront(
        store.store.profile.copy(slug = "${store.store.profile.slug}-$name"),
        MenuSection("mudou", "Mudou", listOf(product.copy(product = change(product.product)))),
        menu = openMenu.copy(availability = availability),
    )
}

private fun Product.withoutOptions(vararg ids: String) =
    copy(groups = groups.map { group -> group.copy(options = group.options.map { if (it.id in ids) it.copy(available = false) else it }) })

val storeForDelivery = storefront(
    storeWithPhotos.store.profile.copy(slug = "forno-da-vila-so-entrega"),
    *storeWithPhotos.menu.sections.toTypedArray(),
    menu = openMenu.copy(fulfillment = fixedDelivery.copy(pickupEnabled = false)),
)

val storeForPickup = storefront(
    PublicStore("Sabor da Serra", "sabor-da-serra", "https://menulabs.example/sabor-da-serra", "BRL", "America/Sao_Paulo", "#0B5C8A"),
    MenuSection("copos", "Copos", listOf(sampleProduct, productWithLowMaximum)),
    menu = StoreMenu(StoreAvailability.Open, hours(everyDay, "00:00", "00:00"), Fulfillment(delivery = null, Money(2000)), emptyList(), listOf(PaymentMethod.CASH, PaymentMethod.CARD)),
)

/** The menu of the contract, which is the one of `domain-examples/`. */
val storeOfTheContract = storefront(
    PublicStore("Exemplos do contrato", "exemplos", "https://menulabs.example/exemplos", "BRL", "America/Sao_Paulo"),
    *ClientContract.exampleOf("storefront-open").toStoreMenu().sections.toTypedArray(),
)

val sampleStorefronts = listOf(
    storeWithPhotos, storeWithoutPhotos, storeByNeighborhood, hostileStore, pausedStore, openIceCreamStore, storeForPickup, storeForDelivery, storeWithManyPhotos, storeThatOpensToday,
    storeOfTheContract,
) + changedStores + changesByNeighborhood

fun hours(days: List<DayOfWeek>, opens: String, closes: String) = days.map { OpeningHours(it, LocalTime.parse(opens), LocalTime.parse(closes)) }

internal fun storefront(profile: PublicStore, vararg sections: MenuSection, menu: StoreMenu = openMenu) = SampleStorefront(
    Store("b0a5a270-0000-4000-8000-${profile.slug.hashCode().toUInt().toString().padStart(12, '0')}", profile, address),
    menu.copy(sections = sections.toList()),
)

private val address get() = StoreAddress("Rua das Palmeiras", "100", "Centro", "Cidade Exemplo", "SP")

internal fun image(name: String, vararg sizes: Pair<Int, Int>) =
    Image(name, sizes.map { (width, height) -> ImageSource("$SAMPLE_IMAGES_URL/$name-$width.svg", width, height) })
