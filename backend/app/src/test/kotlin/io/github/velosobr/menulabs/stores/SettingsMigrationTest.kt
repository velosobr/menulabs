package io.github.velosobr.menulabs.stores

import io.github.velosobr.menulabs.BackendTest
import io.github.velosobr.menulabs.administratorDataSource
import org.flywaydb.core.Flyway
import org.flywaydb.core.api.MigrationVersion
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource
import org.testcontainers.postgresql.PostgreSQLContainer

private const val BEFORE_THE_SETTINGS = "20261231160000"
private const val STORE = "b0a5a270-0000-4000-8000-000000000099"

class SettingsMigrationTest : BackendTest() {

    @Autowired
    private lateinit var flyway: Flyway

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Test
    fun `a store from before the settings receives the default ones`() {
        postgres.administratorDataSource().use { JdbcTemplate(it).execute("CREATE DATABASE older OWNER menulabs_owner") }
        val older = DriverManagerDataSource(postgres.jdbcUrl.replace("/${postgres.databaseName}", "/older"), "menulabs_owner", "owner")
        val database = JdbcTemplate(older)
        val migrations = Flyway.configure().configuration(flyway.configuration).dataSource(older)
        migrations.target(MigrationVersion.fromVersion(BEFORE_THE_SETTINGS)).load().migrate()
        database.execute(
            """
            SELECT set_config('menulabs.store_id', '$STORE', true);
            INSERT INTO stores.links (slug, store_id) VALUES ('pastel-da-feira', '$STORE');
            INSERT INTO stores.profiles (store_id, version, name, slug, currency, time_zone)
            VALUES ('$STORE', 1, 'Pastel da Feira', 'pastel-da-feira', 'BRL', 'America/Sao_Paulo');
            """,
        )

        migrations.target(MigrationVersion.LATEST).load().migrate()

        val administrator = JdbcTemplate(DriverManagerDataSource(checkNotNull(older.url), postgres.username, postgres.password))
        val settings = administrator.queryForList("SELECT concat_ws(' ', store_id, paused, hours_version, hours, payment_version, payment) FROM stores.settings", String::class.java)
        assertEquals(listOf("$STORE f 1 [] 1 {}"), settings)
    }
}
