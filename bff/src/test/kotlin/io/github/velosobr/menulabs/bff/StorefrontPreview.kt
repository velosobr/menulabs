package io.github.velosobr.menulabs.bff

import io.github.velosobr.menulabs.bff.storefront.page.FailingPageController
import org.springframework.boot.fromApplication
import org.springframework.boot.with

fun main(args: Array<String>) {
    fromApplication<BffApplication>()
        .with(SampleStoresConfiguration::class, FailingPageController::class)
        .run("--server.port=8082", "--menulabs.backend.url=http://127.0.0.1:9", *args)
}
