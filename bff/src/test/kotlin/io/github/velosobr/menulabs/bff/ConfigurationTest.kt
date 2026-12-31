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
            SpringApplicationBuilder(BffApplication::class.java).run("--server.port=0", "--menulabs.dashboard.url=$DASHBOARD_URL")
        }

        assertTrue(output.all.contains("menulabs.backend.url")) { output.all }
    }

    @Test
    fun `without the address of the dashboard the application does not start`(output: CapturedOutput) {
        assertThrows(Exception::class.java) {
            SpringApplicationBuilder(BffApplication::class.java).run("--server.port=0", "--menulabs.backend.url=http://127.0.0.1:9")
        }

        assertTrue(output.all.contains("menulabs.dashboard.url")) { output.all }
    }
}
