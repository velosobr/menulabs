package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.common.api.ProblemException
import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreTransactions
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import java.util.UUID

private const val MAX_CATEGORIES = 50

@Service
class MenuCategories(private val storeTransactions: StoreTransactions, private val menuRepository: MenuRepository) {

    fun createCategory(storeId: StoreId, name: String, id: String = "${UUID.randomUUID()}"): MenuCategory = storeTransactions.inStore(storeId) {
        menuRepository.lockMenu(storeId)
        if (menuRepository.countCategories(storeId) >= MAX_CATEGORIES) throw menuLimitReached()
        MenuCategory(id, name.trim()).also { menuRepository.insertLastCategory(storeId, it) }
    }

    fun renameCategory(storeId: StoreId, categoryId: String, name: String) = storeTransactions.inStore(storeId) {
        menuRepository.lockMenu(storeId)
        if (!menuRepository.renameCategory(storeId, categoryId, name.trim())) throw notFound()
    }

    fun deleteCategory(storeId: StoreId, categoryId: String) = storeTransactions.inStore(storeId) {
        menuRepository.lockMenu(storeId)
        if (menuRepository.existsProductIn(storeId, categoryId)) throw ProblemException(HttpStatus.CONFLICT, "CATEGORY_NOT_EMPTY")
        if (!menuRepository.deleteCategory(storeId, categoryId)) throw notFound()
    }
}
