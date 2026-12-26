package io.github.velosobr.menulabs.bff.backend

import org.springframework.boot.health.contributor.AbstractHealthIndicator
import org.springframework.boot.health.contributor.Health
import org.springframework.stereotype.Component
import org.springframework.web.service.annotation.GetExchange

interface BackendHealthApi {

    @GetExchange("/actuator/health/readiness")
    fun checkReadiness()
}

@Component
class BackendHealthIndicator(private val backendHealthApi: BackendHealthApi) : AbstractHealthIndicator("The backend is not ready") {

    override fun doHealthCheck(builder: Health.Builder) {
        backendHealthApi.checkReadiness()
        builder.up()
    }
}
