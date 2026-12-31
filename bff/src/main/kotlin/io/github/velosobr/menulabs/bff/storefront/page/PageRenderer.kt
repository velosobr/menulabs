package io.github.velosobr.menulabs.bff.storefront.page

import kotlinx.html.BODY
import kotlinx.html.LinkAs
import kotlinx.html.LinkRel
import kotlinx.html.ScriptCrossorigin
import kotlinx.html.body
import kotlinx.html.head
import kotlinx.html.html
import kotlinx.html.lang
import kotlinx.html.link
import kotlinx.html.meta
import kotlinx.html.script
import kotlinx.html.stream.appendHTML
import kotlinx.html.style
import kotlinx.html.title
import kotlinx.html.unsafe
import org.springframework.http.CacheControl
import org.springframework.http.HttpStatusCode
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import java.security.MessageDigest
import kotlin.io.encoding.Base64

private val htmlType = MediaType("text", "html", Charsets.UTF_8)

class PageContext(val texts: StorefrontTexts, val iconsUrl: String)

@Component
class PageRenderer(private val assets: StorefrontAssets, private val texts: StorefrontTexts) {

    private val context = PageContext(texts, assets.urlOf("icons.svg"))

    fun render(
        status: HttpStatusCode,
        title: String,
        brandCss: String? = null,
        iconUrl: String? = null,
        preview: LinkPreview? = null,
        content: BODY.(PageContext) -> Unit,
    ): ResponseEntity<String> {
        val html = htmlOf(title, brandCss, iconUrl, preview, content)
        return ResponseEntity.status(status)
            .contentType(htmlType)
            .cacheControl(CacheControl.noCache())
            // Tomcat does not compress an answer with a strong tag.
            .eTag("W/\"${Base64.UrlSafe.encode(sha256(html))}\"")
            .header("Content-Security-Policy", contentSecurityPolicy(brandCss))
            .header("Referrer-Policy", "same-origin")
            .header("X-Content-Type-Options", "nosniff")
            .body(html)
    }

    private fun htmlOf(
        pageTitle: String,
        brandCss: String?,
        iconUrl: String?,
        preview: LinkPreview?,
        content: BODY.(PageContext) -> Unit,
    ): String =
        buildString {
            append("<!DOCTYPE html>")
            appendHTML(prettyPrint = false).html {
                lang = texts.locale.toLanguageTag()
                head {
                    meta(charset = "utf-8")
                    meta(name = "viewport", content = "width=device-width, initial-scale=1")
                    title(pageTitle)
                    preview?.let { linkPreview(it, texts.locale) }
                    listOf("figtree.woff2", "gabarito.woff2").forEach { font ->
                        link(rel = "preload", href = assets.urlOf(font), type = "font/woff2") {
                            htmlAs = LinkAs.font
                            attributes["crossorigin"] = ScriptCrossorigin.anonymous.realValue
                        }
                    }
                    link(rel = LinkRel.stylesheet, href = assets.urlOf("storefront.css"))
                    brandCss?.let { css -> style { unsafe { raw(css) } } }
                    iconUrl?.let { url -> link(rel = "icon", href = url) }
                    script(type = "module", src = assets.urlOf("storefront.js")) {}
                }
                body { content(context) }
            }
        }

    private fun contentSecurityPolicy(inlineCss: String?): String {
        val allowedInlineCss = inlineCss?.let { css -> " 'sha256-${Base64.encode(sha256(css))}'" }.orEmpty()
        return listOf(
            "default-src 'none'",
            "script-src 'self'",
            "style-src 'self'$allowedInlineCss",
            "img-src 'self'",
            "font-src 'self'",
            "connect-src 'self'",
            "form-action 'self'",
            "base-uri 'none'",
            "frame-ancestors 'none'",
        ).joinToString("; ")
    }

    private fun sha256(text: String): ByteArray = MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
}
