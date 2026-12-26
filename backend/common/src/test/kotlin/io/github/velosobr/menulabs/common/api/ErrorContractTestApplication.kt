package io.github.velosobr.menulabs.common.api

import jakarta.servlet.Filter
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.context.annotation.Bean
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@SpringBootApplication
class ErrorContractTestApplication {

    @Bean
    fun rejectingFilter() = Filter { request, response, chain ->
        if ((request as HttpServletRequest).requestURI == "/rejected-by-filter") {
            (response as HttpServletResponse).sendError(HttpStatus.FORBIDDEN.value(), "internal reason")
        } else {
            chain.doFilter(request, response)
        }
    }
}

data class SampleItem(@field:Min(1) val quantity: Int)

data class SampleRequest(
    @field:Size(max = 5) val name: String,
    @field:Valid val items: List<SampleItem>,
)

@RestController
class ErrorContractTestController {

    @PostMapping("/samples")
    fun create(@Valid @RequestBody request: SampleRequest) = request

    @GetMapping("/samples")
    fun list(@RequestParam @Max(100) pageSize: Int) = pageSize

    @GetMapping("/failure")
    fun fail(): Nothing = error("internal reason")
}
