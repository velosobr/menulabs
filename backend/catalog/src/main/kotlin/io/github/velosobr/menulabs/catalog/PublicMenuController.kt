package io.github.velosobr.menulabs.catalog

import io.github.velosobr.menulabs.common.store.StoreId
import io.github.velosobr.menulabs.common.store.StoreNames
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class PublicMenuController(private val storeNames: StoreNames, private val menus: Menus, private val menuResponses: MenuResponses) {

    @GetMapping("/storefront/stores/{storeId}/menu")
    fun getPublicMenu(@PathVariable storeId: UUID): MenuResponse {
        val store = StoreId(storeId)
        if (storeNames.findStoreName(store) == null) throw notFound()
        return menuResponses.menuOf(store, menus.findMenu(store))
    }
}
