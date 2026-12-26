package io.github.velosobr.menulabs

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
    fun `without a database address the application does not start`(output: CapturedOutput) {
        assertThrows(Exception::class.java) {
            SpringApplicationBuilder(BackendApplication::class.java).run("--server.port=0")
        }

        assertTrue(output.all.contains("'url' attribute is not specified")) { output.all }
    }
}
