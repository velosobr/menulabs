package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.stores.PixKeyType.CNPJ
import io.github.velosobr.menulabs.stores.PixKeyType.CPF
import io.github.velosobr.menulabs.stores.PixKeyType.EMAIL
import io.github.velosobr.menulabs.stores.PixKeyType.PHONE
import io.github.velosobr.menulabs.stores.PixKeyType.RANDOM
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

private val longestEmail = "a".repeat(65) + "@example.com"

private val accepted = listOf(
    "123.456.789-09" to PixKey(CPF, "12345678909"),
    "12345678909" to PixKey(CPF, "12345678909"),
    "  12345678909 " to PixKey(CPF, "12345678909"),
    "11.222.333/0001-81" to PixKey(CNPJ, "11222333000181"),
    "11222333000181" to PixKey(CNPJ, "11222333000181"),
    "12.ABC.345/01DE-35" to PixKey(CNPJ, "12ABC34501DE35"),
    "12abc34501de35" to PixKey(CNPJ, "12ABC34501DE35"),
    "+55 (11) 90000-0000" to PixKey(PHONE, "+5511900000000"),
    "+351 912 345 678" to PixKey(PHONE, "+351912345678"),
    "Loja@Example.COM" to PixKey(EMAIL, "loja@example.com"),
    longestEmail to PixKey(EMAIL, longestEmail),
    "123E4567-E12B-12D1-A456-426655440000" to PixKey(RANDOM, "123e4567-e12b-12d1-a456-426655440000"),
)

private val refused = listOf(
    "",
    "   ",
    "12345678900",
    "12345678908",
    "11111111111",
    "00000000000000",
    "11222333000180",
    "12ABC34501DE36",
    "11900000000",
    "(11) 90000-0000",
    "5511900000000",
    "+5511",
    "+55 01 90000-0000",
    "+5511800000000",
    "a$longestEmail",
    "loja@",
    "@example.com",
    "loja@localhost",
    "a@b@example.com",
    "123e4567-e12b-12d1-a456-42665544000",
    "123e4567e12b12d1a456426655440000",
    "１２３４５６７８９０９",
    "123-456-789-09",
    "minha chave",
)

private val hints = listOf(
    PixKey(CPF, "12345678909") to "***.456.789-**",
    PixKey(CNPJ, "11222333000181") to "**.222.333/0001-**",
    PixKey(PHONE, "+5511900000000") to "+********0000",
    PixKey(EMAIL, "loja@example.com") to "l***@example.com",
    PixKey(RANDOM, "123e4567-e12b-12d1-a456-426655440000") to "********0000",
)

private val written = listOf(
    "Açaí da Praça" to "Acai da Praca",
    "São Paulo" to "Sao Paulo",
    "Pão d’Oeste" to "Pao d'Oeste",
    "Sa\u0303o" to "Sao",
    "  Centro " to "Centro",
)

private val unwritable = listOf("", "   ", "Pastel 🥟", "東京", "Pastel\nda Feira", "\u0301")

class PixKeyTest {

    @TestFactory
    fun `a key is stored in the format of the directory`(): List<DynamicTest> = accepted.map { (typed, key) ->
        dynamicTest("'$typed'") { assertEquals(key, parsePixKey(typed)) }
    }

    @TestFactory
    fun `a text that is not surely a key is refused`(): List<DynamicTest> = refused.map { typed ->
        dynamicTest("'$typed'") { assertNull(parsePixKey(typed)) }
    }

    @Test
    fun `the longest e-mail has 77 characters`() {
        assertEquals(77, longestEmail.length)
    }

    @TestFactory
    fun `the hint shows only a part of the key`(): List<DynamicTest> = hints.map { (key, hint) ->
        dynamicTest(key.type.name) {
            assertEquals(hint, key.hint)
            assertFalse(key.value in key.hint)
        }
    }

    @TestFactory
    fun `the text of a key and of an account does not show the key, the receiver or the city`(): List<DynamicTest> = hints.map { (key, _) ->
        dynamicTest(key.type.name) {
            val account = PixAccount(key, "Zeferina Quitutes", "Jabuticabal")

            assertEquals(key.type.name, "$key")
            assertEquals(emptyList<String>(), listOf(key.value, "Zeferina", "Jabuticabal").filter { it in "$key $account" })
        }
    }

    @TestFactory
    fun `the Pix code receives the text without accents`(): List<DynamicTest> = written.map { (typed, text) ->
        dynamicTest("'$typed'") { assertEquals(text, pixTextOf(typed)) }
    }

    @TestFactory
    fun `a text that the Pix code cannot have is refused`(): List<DynamicTest> = unwritable.map { typed ->
        dynamicTest("'$typed'") { assertNull(pixTextOf(typed)) }
    }
}
