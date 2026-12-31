package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Image
import io.github.velosobr.menulabs.bff.store.ImageSource
import io.github.velosobr.menulabs.shared.GroupOverride
import io.github.velosobr.menulabs.shared.Money
import io.github.velosobr.menulabs.shared.Option
import io.github.velosobr.menulabs.shared.OptionGroup
import io.github.velosobr.menulabs.shared.Product
import io.github.velosobr.menulabs.shared.ProductVariant

private val doneness = group("ponto", "Ponto da carne", min = 1, max = 1, options = listOf(option("ao-ponto", "Ao ponto"), option("bem-passada", "Bem passada")))
private val burgerExtras = group(
    "adicionais", "Adicionais", max = 2,
    options = listOf(
        option("cheddar", "Queijo cheddar", 400),
        option("bacon", "Bacon extra", 500),
        option("ovo", "Ovo", 300),
        option("cebola", "Cebola caramelizada", 300),
    ),
)
private val sauces = group(
    "molhos", "Molhos", max = 3, included = 1, allowRepeat = true,
    options = listOf(option("casa", "Molho da casa", 200), option("barbecue", "Barbecue", 200), option("picante", "Picante", 250)),
)

val burger = MenuProduct(
    Product("duplo-bacon", "Duplo bacon", available = true, price = Money(3690), groups = listOf(doneness, burgerExtras, sauces)),
    description = "Duas carnes, cheddar, bacon crocante e cebola roxa.",
    photo = samplePhoto("bacon", copy = 0, listOf(320, 640, 960, 1280)),
    isFeatured = true,
    allergens = "Contém glúten, leite e ovo.",
)

val pizza = MenuProduct(
    Product(
        id = "pizza-da-casa",
        name = "Pizza grande de frango desfiado com requeijão cremoso, milho e azeitonas pretas",
        available = true,
        variants = listOf(
            size("media", "Média, 6 fatias", 4600),
            size("grande", "Grande, 8 fatias", 5800, "sabores" to GroupOverride(max = 2)),
            size("familia", "Família, 12 fatias, serve até cinco pessoas", 8400, "sabores" to GroupOverride(max = 3)),
        ),
        groups = listOf(
            group(
                "sabores", "Sabores", min = 1, max = 1,
                options = listOf(
                    option("frango", "Frango com cebola roxa"),
                    option("marguerita", "Marguerita"),
                    option("queijos", "Quatro queijos", 600),
                    option("calabresa", "Calabresa"),
                ),
            ),
            group(
                "borda", "Borda", max = 1,
                options = listOf(
                    option("sem-recheio", "Sem recheio"),
                    option("requeijao", "Requeijão cremoso com um toque de alho assado", 900),
                    option("cheddar", "Cheddar", 900),
                    option("chocolate", "Chocolate ao leite", 1100),
                ),
            ),
        ),
    ),
    description = "Massa de fermentação lenta, molho de tomate da casa e borda alta.",
    photo = largePhoto("pizza2"),
    allergens = "Contém glúten e leite. Feito em cozinha que usa ovo, castanhas e soja.",
)

val lunchBox = MenuProduct(
    Product(
        id = "marmita",
        name = "Monte sua marmita",
        available = true,
        variants = listOf(
            size("pequena", "Pequena", 1800).copy(available = false),
            size("media", "Média", 2200),
            size("grande", "Grande", 2700, "acompanhamentos" to GroupOverride(min = 3, max = 4)),
        ),
        groups = listOf(
            group("carne", "Carne", min = 1, max = 1, options = listOf(option("frango", "Frango grelhado"), option("bife", "Bife acebolado", 300))),
            group(
                "acompanhamentos", "Acompanhamentos", min = 2, max = 3,
                options = listOf(
                    option("arroz", "Arroz"), option("feijao", "Feijão"), option("legumes", "Legumes"),
                    option("pure", "Purê de batata").copy(available = false), option("farofa", "Farofa"),
                ),
            ),
        ),
    ),
    description = "Comida caseira, feita no dia.",
    allergens = "O bife contém glúten.",
)

val cup = MenuProduct(
    Product(
        id = "acai-no-copo",
        name = "Açaí no copo",
        available = true,
        variants = listOf(
            size("small", "300 ml", 1600, "toppings" to GroupOverride(max = 4, includedQuantity = 2)),
            size("medium", "500 ml", 2000),
            size("large", "700 ml", 2600, "toppings" to GroupOverride(max = 8, includedQuantity = 4)),
        ),
        groups = listOf(
            group(
                "toppings", "Acompanhamentos", max = 6, included = 3,
                options = listOf(
                    option("granola", "Granola", 200),
                    option("banana", "Banana", 200),
                    option("strawberry", "Morango", 300),
                    option("hazelnut-cream", "Creme de avelã", 500),
                    option("powdered-milk", "Leite em pó", 200),
                    option("kiwi", "Kiwi", 300),
                    option("peanut", "Paçoca", 200),
                    option("condensed-milk", "Leite condensado", 250),
                ),
            ),
        ),
    ),
    description = "Açaí batido na hora. Monte do seu jeito.",
    photo = largePhoto("acai"),
    allergens = "Pode conter leite e castanhas.",
)

val sampleProduct = MenuProduct(
    cup.product.copy(
        variants = cup.product.variants.map { it.copy(groupOverrides = emptyMap()) },
        groups = cup.product.groups.map { it.copy(options = it.options.take(5)) },
    ),
    description = cup.description,
)

val productWithLowMaximum = sampleProduct.copy(
    product = sampleProduct.product.copy(
        id = "copinho",
        name = "Copinho",
        variants = emptyList(),
        price = Money(1000),
        groups = sampleProduct.product.groups.map { it.copy(max = 2, includedQuantity = 1) },
    ),
)

val hostileProduct = MenuProduct(
    Product(
        id = "hostil",
        name = HOSTILE_TEXT,
        available = true,
        price = Money(100),
        groups = listOf(OptionGroup(HOSTILE_TEXT, HOSTILE_TEXT, 0, 1, 0, false, listOf(option(HOSTILE_TEXT, HOSTILE_TEXT, 100)))),
    ),
    description = HOSTILE_TEXT,
    allergens = HOSTILE_TEXT,
)

fun samplePhoto(name: String, copy: Int, widths: List<Int> = listOf(320)) =
    Image("$name-$copy", widths.map { ImageSource("$SAMPLE_SITE_URL/sample-photos/$name/$copy/$it.webp", it, it * 3 / 4) })

private fun largePhoto(name: String): Image = samplePhoto(name, copy = 0, listOf(320, 640, 960))

private fun size(id: String, name: String, price: Long, vararg overrides: Pair<String, GroupOverride>) =
    ProductVariant(id, name, Money(price), available = true, overrides.toMap())

private fun option(id: String, name: String, price: Long = 0) = Option(id, name, Money(price), available = true)

private fun group(
    id: String,
    name: String,
    min: Int = 0,
    max: Int,
    included: Int = 0,
    allowRepeat: Boolean = false,
    options: List<Option>,
) = OptionGroup(id, name, min, max, included, allowRepeat, options)
