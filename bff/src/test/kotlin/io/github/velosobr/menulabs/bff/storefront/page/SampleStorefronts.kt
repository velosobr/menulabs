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

const val HOSTILE_TEXT = """<script>document.title='hacked'</script>"><img src=x onerror="document.title='hacked'">'&amp;"""
const val HOSTILE_COLOR = "red}</style><script>document.title='hacked'</script>"

// Same address as StorefrontPreview, because the pages only accept images of their own address.
const val SAMPLE_IMAGES_URL = "http://localhost:8082/sample-images"

data class SampleStorefront(val store: Store, val menu: List<MenuSection>)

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
            MenuProduct("quatro-queijos", "Quatro queijos", null, Money(124_890), image("missing", 320 to 240)),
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
)

val hostileStore = storefront(
    PublicStore(HOSTILE_TEXT, "hostil", "https://menulabs.example/hostil", "BRL", "America/Sao_Paulo", HOSTILE_COLOR),
    MenuSection(HOSTILE_TEXT, HOSTILE_TEXT, listOf(MenuProduct(HOSTILE_TEXT, HOSTILE_TEXT, HOSTILE_TEXT, Money(100)))),
)

val storeWithAnimation = storefront(
    PublicStore("Roxo Gelado", "roxo-gelado", "https://menulabs.example/roxo-gelado", "BRL", "America/Sao_Paulo", "#6B2C91"),
    MenuSection("copos", "Copos", listOf(MenuProduct("acai-no-copo", "Açaí no copo", "Monte do seu jeito", Money(1600)))),
)

val storeWithoutAnimation = storefront(
    PublicStore("Sabor da Serra", "sabor-da-serra", "https://menulabs.example/sabor-da-serra", "BRL", "America/Sao_Paulo", "#0B5C8A"),
    MenuSection("copos", "Copos", listOf(MenuProduct("acai-no-copo", "Açaí no copo", "Monte do seu jeito", Money(1600)))),
).let { it.copy(store = it.store.copy(assemblyAnimationEnabled = false)) }

val sampleStorefronts = listOf(storeWithPhotos, storeWithoutPhotos, hostileStore, storeWithAnimation, storeWithoutAnimation)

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
    drawing = CupDrawing(HOSTILE_TEXT, mapOf(HOSTILE_TEXT to ToppingDrawing(ToppingShape.SLICE, HOSTILE_TEXT))),
)

val sampleProducts = StoreProducts { store, productId ->
    when (store) {
        storeWithAnimation.store, storeWithoutAnimation.store -> listOf(sampleProduct, productWithLowMaximum)
        hostileStore.store -> listOf(hostileProduct)
        else -> emptyList()
    }.find { it.product.id == productId }
}

private fun storefront(profile: PublicStore, vararg menu: MenuSection) = SampleStorefront(
    Store("b0a5a270-0000-4000-8000-${profile.slug.hashCode().toUInt().toString().padStart(12, '0')}", profile, address),
    menu.toList(),
)

private val address get() = StoreAddress("Rua das Palmeiras", "100", "Centro", "Cidade Exemplo", "SP")

private fun image(name: String, vararg sizes: Pair<Int, Int>) =
    Image(name, sizes.map { (width, height) -> ImageSource("$SAMPLE_IMAGES_URL/$name-$width.svg", width, height) })
