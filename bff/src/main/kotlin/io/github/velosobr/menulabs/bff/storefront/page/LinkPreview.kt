package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.ImageSource
import io.github.velosobr.menulabs.bff.store.PublicStore
import kotlinx.html.HEAD
import kotlinx.html.link
import kotlinx.html.meta
import java.util.Locale

// https://developers.facebook.com/documentation/business-messaging/whatsapp/link-previews/
private const val MIN_IMAGE_WIDTH = 300

data class LinkPreview(val title: String, val description: String, val url: String, val image: ImageSource?)

internal fun PublicStore.linkPreview(texts: StorefrontTexts) = LinkPreview(name, texts.store.invitation, url, previewImage)

private val PublicStore.previewImage: ImageSource?
    get() = (logo ?: cover)?.sources?.let { sources -> sources.find { it.width >= MIN_IMAGE_WIDTH } ?: sources.last() }

internal fun HEAD.linkPreview(preview: LinkPreview, locale: Locale) {
    meta(name = "description", content = preview.description)
    link(rel = "canonical", href = preview.url)
    property("og:type", "website")
    property("og:locale", locale.toString())
    property("og:site_name", preview.title)
    property("og:title", preview.title)
    property("og:description", preview.description)
    property("og:url", preview.url)
    preview.image?.let { image ->
        property("og:image", image.url)
        property("og:image:width", image.width.toString())
        property("og:image:height", image.height.toString())
        property("og:image:alt", preview.title)
    }
}

private fun HEAD.property(name: String, value: String) {
    meta(content = value) { attributes["property"] = name }
}
