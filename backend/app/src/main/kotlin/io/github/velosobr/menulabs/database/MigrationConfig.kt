package io.github.velosobr.menulabs.database

import org.springframework.boot.flyway.autoconfigure.FlywayConfigurationCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.datasource.SimpleDriverDataSource
import java.util.Properties

@Configuration(proxyBeanMethods = false)
class MigrationConfig {

    // Spring Boot does not apply the connection properties of the application to the user of the migrations.
    @Bean
    fun migrationErrorsWithoutValues() = FlywayConfigurationCustomizer { flyway ->
        val dataSource = checkNotNull(flyway.dataSource as? SimpleDriverDataSource) {
            "The migrations need their own database user. Set spring.flyway.user and spring.flyway.password."
        }
        dataSource.connectionProperties = Properties().apply { setProperty("logServerErrorDetail", "false") }
    }
}
