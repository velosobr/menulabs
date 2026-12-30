package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.store.PublicStore
import io.github.velosobr.menulabs.shared.monogramOf
import kotlinx.html.FlowContent
import kotlinx.html.div
import kotlinx.html.h1
import kotlinx.html.header
import kotlinx.html.span

internal fun FlowContent.storeHeader(store: PublicStore) {
    val monogram = monogramOf(store.name)
    val logo = store.logo
    header {
        div(if (store.cover == null) "cover plain" else "cover") {
            store.cover?.let { photo(it, sizes = "100vw") { attributes["fetchpriority"] = "high" } }
        }
        div("store-head") {
            if (logo != null) {
                span("logo plate") { photo(logo, sizes = "88px") }
            } else if (monogram != null) {
                span("logo") {
                    attributes["aria-hidden"] = "true"
                    +monogram
                }
            }
            h1 { +store.name }
        }
    }
}
