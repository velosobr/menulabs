package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Image
import io.github.velosobr.menulabs.bff.store.ImageSource
import io.github.velosobr.menulabs.bff.store.PublicStore
import io.github.velosobr.menulabs.bff.store.Store
import io.github.velosobr.menulabs.bff.store.StoreAddress
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Option
import io.github.velosobr.menulabs.shared.OptionGroup
import io.github.velosobr.menulabs.shared.Product
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime

const val HOSTILE_TEXT = """<script>document.title='hacked'</script>"><img src=x onerror="document.title='hacked'">'&amp;"""
const val HOSTILE_COLOR = "red}</style><script>document.title='hacked'</script>"

// Same address as StorefrontPreview, because the pages only accept images of their own address.
const val SAMPLE_IMAGES_URL = "http://localhost:8082/sample-images"

data class SampleStorefront(val store: Store, val menu: StoreMenu)

/** A Wednesday, at 17:00 in the time zone of the sample stores. */
val sampleNow: Instant = Instant.parse("2026-12-30T20:00:00Z")

val everyDay = DayOfWeek.entries.toList()
private val noon = hours(everyDay, "11:00", "00:00")
private val fixedDelivery = Fulfillment(Delivery.Fixed(Money(500)), minimumOrder = Money(2000))

val emptyMenu = StoreMenu(StoreAvailability.Closed(nextOpening = null), emptyList(), Fulfillment(delivery = null, Money.ZERO), emptyList())
private val openMenu = StoreMenu(StoreAvailability.Open, noon, fixedDelivery, emptyList())

val storeWithPhotos = storefront(
    PublicStore(
        "Forno da Vila",
        "forno-da-vila",
        "https://menulabs.example/forno-da-vila",
        "BRL",
        "America/Sao_Paulo",
        brandColor = "#F2B01E",
        logo = image("logo", 200 to 100),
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
            MenuProduct("tigela", "Tigela da casa", "Arroz, ovo, legumes e carne refogada", Money(2400)),
            MenuProduct("frango", "Frango com salada", "Frango grelhado, ovo, milho e repolho roxo", Money(2600)),
            MenuProduct("suco", "Suco de laranja", "Copo de 300 ml", Money(800)),
        ),
    ),
    menu = StoreMenu(
        StoreAvailability.Closed(Instant.parse("2026-12-31T14:00:00Z")),
        hours(everyDay, "11:00", "15:00"),
        Fulfillment(Delivery.ByNeighborhood(listOf(DeliveryArea("jardim", "Jardim", Money(700)), DeliveryArea("centro", "Centro", Money(400)))), Money.ZERO),
        emptyList(),
    ),
)

val hostileStore = storefront(
    PublicStore(HOSTILE_TEXT, "hostil", "https://menulabs.example/hostil", "BRL", "America/Sao_Paulo", HOSTILE_COLOR),
    MenuSection(HOSTILE_TEXT, HOSTILE_TEXT, listOf(MenuProduct(HOSTILE_TEXT, HOSTILE_TEXT, HOSTILE_TEXT, Money(100)))),
    menu = emptyMenu,
)

val pausedStore = storefront(
    PublicStore("Roxo Gelado", "roxo-gelado", "https://menulabs.example/roxo-gelado", "BRL", "America/Sao_Paulo", "#6B2C91"),
    MenuSection(
        "copos",
        "Copos",
        listOf(
            MenuProduct(sampleProduct.product.copy(available = false), "Escolha o tamanho e até 6 acompanhamentos", isFeatured = true),
            MenuProduct("shake", "Shake de chocolate", "Com biscoito e calda", Money(1900)),
            MenuProduct("agua", "Água", "Garrafa de 500 ml", Money(400)),
        ),
    ),
    MenuSection("novidades", "Novidades", emptyList()),
    menu = openMenu.copy(availability = StoreAvailability.Paused),
)

val storeForPickup = storefront(
    PublicStore("Sabor da Serra", "sabor-da-serra", "https://menulabs.example/sabor-da-serra", "BRL", "America/Sao_Paulo", "#0B5C8A"),
    MenuSection("copos", "Copos", listOf(MenuProduct(sampleProduct.product, "Monte do seu jeito"))),
    menu = StoreMenu(StoreAvailability.Open, hours(everyDay, "00:00", "00:00"), Fulfillment(delivery = null, Money(2000)), emptyList()),
)

val storeThatOpensToday = storefront(
    PublicStore("Brasa 27", "brasa-27-fechada", "https://menulabs.example/brasa-27-fechada", "BRL", "America/Sao_Paulo", "#C62E1F"),
    MenuSection(
        "lanches",
        "Lanches",
        listOf(
            MenuProduct("duplo-bacon", "Duplo bacon", "Duas carnes, cheddar, bacon crocante e cebola roxa", Money(3690)),
            MenuProduct("classico", "Brasa clássico", "Carne de 160 g, queijo prato, alface, tomate e molho da casa", Money(2890)),
        ),
    ),
    menu = openMenu.copy(availability = StoreAvailability.Closed(Instant.parse("2026-12-30T21:00:00Z"))),
)

val sampleStorefronts = 
    listOf(storeWithPhotos, storeWithoutPhotos, hostileStore, pausedStore, storeForPickup, storeThatOpensToday)

private val productWithLowMaximum = sampleProduct.copy(
    product = sampleProduct.product.copy(
        id = "copinho",
        variants = emptyList(),
        price = Money(1000),
        groups = sampleProduct.product.groups.map { it.copy(max = 2, includedQuantity = 1) },
    ),
)

private val hostileProduct = ProductDetails(
    Product(
        id = "hostil",
        name = HOSTILE_TEXT,
        available = true,
        price = Money(100),
        groups = listOf(
            OptionGroup(HOSTILE_TEXT, HOSTILE_TEXT, 0, 1, 0, false, listOf(Option(HOSTILE_TEXT, HOSTILE_TEXT, Money(100), available = true))),
        ),
    ),
    description = HOSTILE_TEXT,
)

val sampleProducts = StoreProducts { store, productId ->
    when (store) {
        pausedStore.store, storeForPickup.store -> listOf(sampleProduct, productWithLowMaximum)
        hostileStore.store -> listOf(hostileProduct)
        else -> emptyList()
    }.find { it.product.id == productId }
}

fun hours(days: List<DayOfWeek>, opens: String, closes: String) = days.map { OpeningHours(it, LocalTime.parse(opens), LocalTime.parse(closes)) }

private fun storefront(profile: PublicStore, vararg sections: MenuSection, menu: StoreMenu = openMenu) = SampleStorefront(
    Store("b0a5a270-0000-4000-8000-${profile.slug.hashCode().toUInt().toString().padStart(12, '0')}", profile, address),
    menu.copy(sections = sections.toList()),
)

private val address get() = StoreAddress("Rua das Palmeiras", "100", "Centro", "Cidade Exemplo", "SP")

internal fun image(name: String, vararg sizes: Pair<Int, Int>) =
    Image(name, sizes.map { (width, height) -> ImageSource("$SAMPLE_IMAGES_URL/$name-$width.svg", width, height) })
