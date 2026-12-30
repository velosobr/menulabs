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
    private val storeProducts: StoreProducts,
    private val brandStyles: BrandStyles,
    private val pageRenderer: PageRenderer,
    private val jsonMapper: JsonMapper,
) {

    @GetMapping("/{slug}/products/{productId}")
    fun showProduct(@PathVariable slug: String, @PathVariable productId: String): ResponseEntity<String> {
        val store = stores.findBySlug(slug) ?: throw storeNotFound()
        val details = storeProducts.findProduct(store, productId) ?: throw ProblemException(problemOf(HttpStatus.NOT_FOUND))
        val data = jsonMapper.writeValueAsString(details.product.toData())
        return pageRenderer.render(
            status = HttpStatus.OK,
            title = details.product.name,
            brandCss = brandStyles.cssOf(store.profile.brandColor),
            iconUrl = store.profile.logo?.sources?.first()?.url,
            isAnimated = details.drawingIn(store) != null,
        ) { context -> productPage(store, details, data, context) }
    }
}
