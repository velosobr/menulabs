package io.github.velosobr.menulabs.bff.store

import io.github.velosobr.menulabs.bff.error.ProblemException
import io.github.velosobr.menulabs.bff.error.problemOf
import org.springframework.http.HttpStatus

data class Store(val id: String, val profile: PublicStore, val address: StoreAddress) {

    fun trackingUrlOf(trackingCode: String): String = "${profile.url}/orders/$trackingCode"
}

data class PublicStore(
    val name: String,
    val slug: String,
    val url: String,
    val currency: String,
    val timeZone: String,
    val brandColor: String? = null,
    val logo: Nothing? = null,
    val cover: Nothing? = null,
    val whatsappPhone: String? = null,
)

data class StoreAddress(val street: String, val number: String, val neighborhood: String, val city: String, val state: String)

class Stores(private val stores: List<Store>) {

    fun findBySlug(slug: String): Store? = stores.find { it.profile.slug == slug }

    fun findById(id: String): Store? = stores.find { it.id == id }
}

fun storeNotFound() = ProblemException(problemOf(HttpStatus.NOT_FOUND))
