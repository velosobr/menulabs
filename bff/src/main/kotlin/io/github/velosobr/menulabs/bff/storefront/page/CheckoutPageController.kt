package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.store.Stores
import io.github.velosobr.menulabs.bff.store.storeNotFound
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import tools.jackson.databind.json.JsonMapper
import java.time.Clock
import java.time.ZoneId

@Controller
class CheckoutPageController(
    private val stores: Stores,
    private val storeMenus: StoreMenus,
    private val brandStyles: BrandStyles,
    private val pageRenderer: PageRenderer,
    private val texts: StorefrontTexts,
    private val jsonMapper: JsonMapper,
    private val clock: Clock,
) {

    @GetMapping("/{slug}/checkout")
    fun showCheckout(@PathVariable slug: String): ResponseEntity<String> {
        val store = stores.findBySlug(slug) ?: throw storeNotFound()
        val menu = storeMenus.menuOf(store)
        val now = clock.instant().atZone(ZoneId.of(store.profile.timeZone))
        val data = jsonMapper.writeValueAsString(menu.toCartData())
        return pageRenderer.render(
            status = HttpStatus.OK,
            title = texts.checkout.title,
            brandCss = brandStyles.cssOf(store.profile.brandColor),
            iconUrl = store.profile.logo?.sources?.first()?.url,
        ) { context -> checkoutPage(store, menu, data, now, context) }
    }
}
