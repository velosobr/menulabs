package io.github.velosobr.menulabs.bff

import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.boot.builder.SpringApplicationBuilder
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension

@ExtendWith(OutputCaptureExtension::class)
class ConfigurationTest {

    @Test
    fun `without the backend address the application does not start`(output: CapturedOutput) {
        assertThrows(Exception::class.java) {
            SpringApplicationBuilder(BffApplication::class.java).run("--server.port=0")
        }

        assertTrue(output.all.contains("menulabs.backend.url")) { output.all }
    }
}
