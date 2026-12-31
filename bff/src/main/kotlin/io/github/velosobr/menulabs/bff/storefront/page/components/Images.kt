package io.github.velosobr.menulabs.bff.storefront.page.components

import io.github.velosobr.menulabs.bff.store.Image
import io.github.velosobr.menulabs.bff.storefront.page.PageContext
import io.github.velosobr.menulabs.bff.storefront.page.srcset
import kotlinx.html.FlowOrPhrasingContent
import kotlinx.html.IMG
import kotlinx.html.img

internal fun FlowOrPhrasingContent.photo(image: Image, sizes: String, configure: IMG.() -> Unit = {}) {
    val largest = image.sources.last()
    img(alt = "", src = largest.url) {
        width = largest.width.toString()
        height = largest.height.toString()
        attributes["srcset"] = image.srcset
        attributes["sizes"] = sizes
        configure()
    }
}

/** Leaves an icon in the place of a photo that fails. */
internal fun FlowOrPhrasingContent.photoOrIcon(image: Image, sizes: String, context: PageContext, configure: IMG.() -> Unit) {
    icon(Icon.IMAGE_OFF, context, "missing")
    photo(image, sizes, configure)
}
