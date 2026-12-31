package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.common.store.StoreId
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

data class CategoryRequest(@field:NotBlank @field:Size(max = 60) val name: String)

@RestController
@RequestMapping("/stores/{storeId}")
class MenuController(
    private val menus: Menus,
    private val menuCategories: MenuCategories,
    private val menuProducts: MenuProducts,
    private val menuAvailability: MenuAvailability,
    private val menuOrder: MenuOrder,
    private val menuResponses: MenuResponses,
) {

    @GetMapping("/menu")
    fun getMenu(@PathVariable storeId: UUID): MenuResponse = menuResponses.menuOf(StoreId(storeId), menus.findMenu(StoreId(storeId)))

    @PutMapping("/menu/order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun reorderMenu(@PathVariable storeId: UUID, @RequestBody request: MenuOrderRequest) =
        menuOrder.reorderMenu(StoreId(storeId), request.toCategoryOrders())

    @PutMapping("/menu/availability")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun updateAvailability(@PathVariable storeId: UUID, @Valid @RequestBody request: AvailabilityRequest) =
        menuAvailability.changeAvailability(StoreId(storeId), request.toTargets(), request.available)

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    fun createCategory(@PathVariable storeId: UUID, @Valid @RequestBody request: CategoryRequest): CategoryResponse {
        val category = menuCategories.createCategory(StoreId(storeId), request.name)
        return CategoryResponse(category.id, category.name, products = emptyList())
    }

    @PutMapping("/categories/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun renameCategory(@PathVariable storeId: UUID, @PathVariable categoryId: String, @Valid @RequestBody request: CategoryRequest) =
        menuCategories.renameCategory(StoreId(storeId), categoryId, request.name)

    @DeleteMapping("/categories/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteCategory(@PathVariable storeId: UUID, @PathVariable categoryId: String) =
        menuCategories.deleteCategory(StoreId(storeId), categoryId)

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    fun createProduct(@PathVariable storeId: UUID, @Valid @RequestBody request: CreateProductRequest): ProductResponse =
        menuResponses.productOf(StoreId(storeId), menuProducts.createProduct(StoreId(storeId), request.categoryId, request.product.toChange()))

    @PutMapping("/products/{productId}")
    fun updateProduct(
        @PathVariable storeId: UUID,
        @PathVariable productId: String,
        @Valid @RequestBody request: UpdateProductRequest,
    ): ProductResponse {
        val changed = menuProducts.changeProduct(StoreId(storeId), productId, request.version, request.product.toChange())
        return menuResponses.productOf(StoreId(storeId), changed)
    }

    @DeleteMapping("/products/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteProduct(@PathVariable storeId: UUID, @PathVariable productId: String) = menuProducts.deleteProduct(StoreId(storeId), productId)
}
