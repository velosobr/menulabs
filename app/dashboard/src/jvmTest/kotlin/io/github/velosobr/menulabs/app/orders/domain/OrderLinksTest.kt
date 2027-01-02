package io.github.velosobr.menulabs.app.orders.domain

import java.net.URI
import java.net.URLDecoder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class OrderLinksTest {

    private val address = Address("Rua das Acácias", "120", "Apto 32", "Jardim América", "Portão & jardim")

    @Test
    fun `the chat opens with the phone and the message`() {
        val message = "Oi! Seu pedido 148 está pronto & pago: 100% https://menulabs.example/a?b=c#d"

        val link = URI(chatLink("+5516991234567", message))

        assertEquals("wa.me" to "/5516991234567", link.host to link.path)
        assertEquals("text=$message", URLDecoder.decode(link.rawQuery.replace("+", "%2B"), Charsets.UTF_8))
        assertNull(link.fragment)
    }

    @Test
    fun `the map looks for the street, the number and the neighborhood`() {
        val (app, page) = mapLinks(address, hasMapApps = true)

        assertEquals("geo:0,0?q=Rua%20das%20Ac%C3%A1cias%2C%20120%2C%20Jardim%20Am%C3%A9rica", app)
        assertEquals("https://www.google.com/maps/search/?api=1&query=" + app.substringAfter("q="), page)
    }

    @Test
    fun `a system without map applications goes to the browser`() {
        assertEquals(listOf("https://www.google.com/maps/search/?api=1&query=Rua%20A%2C%20s%2Fn"), mapLinks(Address("Rua A", "s/n", null, null, null), hasMapApps = false))
    }
}
