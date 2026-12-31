package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.error.ProblemException
import io.github.velosobr.menulabs.bff.error.problemOf
import io.github.velosobr.menulabs.bff.store.Stores
import io.github.velosobr.menulabs.bff.store.storeNotFound
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable

@Controller
class CheckoutPageController(
    private val stores: Stores,
    private val storeMenus: StoreMenus,
    private val brandStyles: BrandStyles,
    private val pageRenderer: PageRenderer,
    private val texts: StorefrontTexts,
) {

    // TODO(site-checkout): sell what is in the cart.
    @GetMapping("/{slug}/checkout")
    fun showCheckout(@PathVariable slug: String): ResponseEntity<String> {
        val store = stores.findBySlug(slug) ?: throw storeNotFound()
        val product = storeMenus.menuOf(store).sections.firstNotNullOfOrNull { section -> section.products.firstOrNull { !it.isSoldOut } }
            ?: throw ProblemException(problemOf(HttpStatus.NOT_FOUND))
        return pageRenderer.render(
            status = HttpStatus.OK,
            title = texts.checkout.title,
            brandCss = brandStyles.cssOf(store.profile.brandColor),
            iconUrl = store.profile.logo?.sources?.first()?.url,
        ) { context -> checkoutPage(store, product, context) }
    }
}
