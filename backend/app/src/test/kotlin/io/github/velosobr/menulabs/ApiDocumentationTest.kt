package io.github.velosobr.menulabs

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.test.context.ActiveProfiles

class ApiDocumentationTest {

    @Nested
    inner class ByDefault : BackendTest() {

        @Test
        fun `is off`() {
            client.get().uri("/v3/api-docs").exchange().expectStatus().isNotFound
            client.get().uri("/swagger-ui/index.html").exchange().expectStatus().isNotFound
        }
    }

    @Nested
    @ActiveProfiles("local")
    inner class InTheLocalProfile : BackendTest() {

        @Test
        fun `shows the health check and hides the error route`() {
            client.get().uri("/swagger-ui/index.html").exchange().expectStatus().isOk
            client.get().uri("/v3/api-docs").exchange()
                .expectStatus().isOk
                .expectBody()
                .jsonPath("$.info.title").isEqualTo("MenuLabs backend")
                .jsonPath("$.paths['/actuator/health']").exists()
                .jsonPath("$.paths['/auth/registrations']").exists()
                .jsonPath("$.paths['/stores/{storeId}/images'].post.requestBody.content['multipart/form-data']").exists()
                .jsonPath("$.components.securitySchemes.accessToken.scheme").isEqualTo("bearer")
                .jsonPath("$.paths['/error']").doesNotExist()
        }
    }
}
