package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Image
import io.github.velosobr.menulabs.bff.store.ImageSource
import io.github.velosobr.menulabs.bff.store.PublicStore
import io.github.velosobr.menulabs.shared.Money
import java.time.Instant

private val everyWidth = listOf(320, 640, 960, 1280)
private val burgerProfile = PublicStore(
    "Brasa 27",
    "brasa-27",
    "https://menulabs.example/brasa-27",
    "BRL",
    "America/Sao_Paulo",
    brandColor = "#C62E1F",
    cover = samplePhoto("duplo", copy = 0, everyWidth),
)

private val burgers = listOf(
    "Brasa clássico", "Brasa duplo", "Costela na brasa", "Frango crocante", "Queijo coalho", "Cebola caramelizada", "Barbecue da casa",
    "Vegetariano de grão-de-bico", "Picante com jalapeño", "Cogumelos", "Smash simples", "Smash duplo", "Pão de batata",
)
private val combos = burgers.map { "Combo $it" }.dropLast(1)
private val sides = listOf(
    "Fritas da casa", "Fritas com cheddar", "Batata rústica", "Anéis de cebola", "Nuggets", "Salada verde", "Coleslaw", "Bolinho de queijo",
    "Mandioca frita", "Batata-doce", "Molho da casa", "Molho barbecue", "Milho na brasa",
)
private val drinks = listOf(
    "Limonada", "Chá gelado", "Suco de laranja", "Suco de uva", "Água", "Água com gás", "Refrigerante", "Shake de chocolate", "Shake de morango",
    "Shake de baunilha", "Café gelado", "Suco de maracujá", "Guaraná natural",
)

private val largeMenu = arrayOf(
    MenuSection("lanches", "Lanches", products("lanche", burgers, 2890, "classico", allergens = "Contém glúten e leite. Feito em cozinha que usa ovo, castanhas e soja.") + highlight),
    MenuSection("combos", "Combos", products("combo", combos, 4290, "combo")),
    MenuSection("acompanhamentos", "Acompanhamentos", products("acompanhamento", sides, 1290, "fritas", "frango")),
    MenuSection("bebidas", "Bebidas", products("bebida", drinks, 790, "shake", "acai")),
)

/** 52 products with photos, at the heaviest that the backend accepts. */
val storeWithManyPhotos = storefront(burgerProfile, *largeMenu)

val storeThatOpensToday = storefront(
    burgerProfile.copy(slug = "brasa-27-fechada"),
    *largeMenu,
    menu = openMenu.copy(availability = StoreAvailability.Closed(Instant.parse("2026-12-30T21:00:00Z"))),
)

private val highlight
    get() = MenuProduct(
        id = "duplo-bacon",
        name = "Duplo bacon",
        description = "Duas carnes, cheddar, bacon crocante e cebola roxa",
        price = Money(3690),
        photo = samplePhoto("bacon", copy = 0, everyWidth),
    ).copy(isFeatured = true, allergens = "Contém glúten, leite e ovo.")

private fun products(id: String, names: List<String>, price: Long, vararg photos: String, allergens: String? = null) = names.mapIndexed { index, name ->
    MenuProduct("$id-$index", name, "Feito na hora, do jeito da casa", Money(price + index * 100), samplePhoto(photos[index % photos.size], index))
        .copy(allergens = allergens.takeIf { index % 3 != 2 })
}

fun samplePhoto(name: String, copy: Int, widths: List<Int> = listOf(320)) =
    Image("$name-$copy", widths.map { ImageSource("$SAMPLE_SITE_URL/sample-photos/$name/$copy/$it.webp", it, it * 3 / 4) })
