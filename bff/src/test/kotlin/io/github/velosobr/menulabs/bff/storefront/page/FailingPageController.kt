package io.github.velosobr.menulabs.bff.storefront.page

import io.github.velosobr.menulabs.bff.backend.BackendOrderApi
import org.springframework.boot.test.context.TestComponent
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

const val FAILURE_REASON = "internal reason"

@TestComponent
@Controller
class FailingPageController(private val backendOrderApi: BackendOrderApi) {

    @GetMapping("/failing-pages/unexpected")
    fun fail(): Nothing = error(FAILURE_REASON)

    @GetMapping("/failing-pages/backend")
    fun failInTheBackend(): Nothing = error(backendOrderApi.getQueue("Bearer example", "store"))
}
