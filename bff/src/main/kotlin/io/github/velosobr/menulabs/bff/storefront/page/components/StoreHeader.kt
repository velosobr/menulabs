package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.store.PublicStore
import io.github.velosobr.menulabs.shared.monogramOf
import kotlinx.html.FlowContent
import kotlinx.html.div
import kotlinx.html.h1
import kotlinx.html.header
import kotlinx.html.span

private const val COVER_SIZES = "(min-width: 700px) 100vw, (min-resolution: 2.5dppx) 67vw, 100vw"

internal fun FlowContent.storeHeader(store: PublicStore, status: FlowContent.() -> Unit) {
    header {
        div(if (store.cover == null) "cover plain" else "cover") {
            store.cover?.let { photo(it, COVER_SIZES) { attributes["fetchpriority"] = "high" } }
        }
        div("store-head") {
            storeLogo(store, sizes = "88px")
            h1 { +store.name }
            status()
        }
    }
}

internal fun FlowContent.storeLogo(store: PublicStore, sizes: String) {
    val monogram = monogramOf(store.name)
    val logo = store.logo
    if (logo != null) {
        span("logo plate") { photo(logo, sizes) }
    } else if (monogram != null) {
        span("logo") {
            attributes["aria-hidden"] = "true"
            +monogram
        }
    }
}
