package io.github.velosobr.menulabs.bff.logging

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

class PersonalDataMaskTest {

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        textBlock = """
            sent to maria.silva+acai@example.com.br now  | sent to [email] now
            <maria@example.com>                          | <[email]>
            Bearer eyJhbGciOi.eyJzdWIi-_.c2ln_-x refused       | Bearer [token] refused
            refresh mlr_A1b2-C3d4_e5                     | refresh [token]
            reset mlp_A1b2-C3d4_e5                       | reset [token]
            cpf 123.456.789-09                           | cpf [cpf]
            cpf=12345678909,                             | cpf=[number],
            call (11) 98765-4321                         | call [phone]
            call 11 98765-4321                           | call [phone]
            call (11) 3456-7890                          | call [phone]
            call +55 11 98765-4321                       | call [phone]
            call +55 (11) 98765-4321                     | call [phone]
            call +5511987654321                          | call [phone]
            call +14155552671                            | call [phone]
            https://wa.me/5511987654321?text=oi          | https://wa.me/[number]?text=oi
            1134567890                                   | [number]
            maria@example.com and joao@example.com       | [email] and [email]""",
    )
    fun `personal data is masked`(text: String, expected: String) {
        assertEquals(expected, maskPersonalData(text))
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "3f2a9c1e-1234-4567-8901-123456789012",
            "0af7651916cd43dd8448eb211c80319c",
            "b7ad6b7169203331",
            "2026-12-26T18:08:19.344-03:00",
            "version v20261226180000",
            "schema version 20261226180000",
            "127.0.0.1:5432",
            "total 4900, order 1234",
            "Started in 1.526 seconds (process running for 1.678)",
        ],
    )
    fun `technical values are preserved`(text: String) {
        assertEquals(text, maskPersonalData(text))
    }
}
