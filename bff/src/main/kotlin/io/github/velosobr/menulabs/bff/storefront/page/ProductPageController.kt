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
import tools.jackson.databind.json.JsonMapper

@Controller
class ProductPageController(
    private val stores: Stores,
    private val storeMenus: StoreMenus,
    private val brandStyles: BrandStyles,
    private val pageRenderer: PageRenderer,
    private val jsonMapper: JsonMapper,
) {

    @GetMapping("/{slug}/products/{productId}")
    fun showProduct(@PathVariable slug: String, @PathVariable productId: String): ResponseEntity<String> {
        val store = stores.findBySlug(slug) ?: throw storeNotFound()
        val product = storeMenus.menuOf(store).findProduct(productId) ?: throw ProblemException(problemOf(HttpStatus.NOT_FOUND))
        val data = jsonMapper.writeValueAsString(product.product.toData())
        return pageRenderer.render(
            status = HttpStatus.OK,
            title = product.name,
            brandCss = brandStyles.cssOf(store.profile.brandColor),
            iconUrl = store.profile.logo?.sources?.first()?.url,
        ) { context -> productPage(store, product, data, context) }
    }
}
