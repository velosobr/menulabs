package io.github.velosobr.menulabs.database

import org.springframework.beans.factory.InitializingBean
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component

@Component
class DatabaseRoleCheck(private val jdbcClient: JdbcClient) : InitializingBean {

    override fun afterPropertiesSet() {
        check(!canBypassIsolation()) { "The database user of the application can bypass the isolation between stores. Use menulabs_app." }
        check(!hasDefaultStore()) { "The database defines menulabs.store_id for every connection. Only a transaction can define it." }
    }

    private fun canBypassIsolation(): Boolean = jdbcClient.sql(
        """
        SELECT EXISTS (
            SELECT FROM pg_roles r
            WHERE pg_has_role(current_user, r.oid, 'MEMBER') AND (
                rolsuper
                OR rolbypassrls
                OR has_database_privilege(r.oid, current_database(), 'CREATE')
                OR EXISTS (SELECT FROM pg_class WHERE relowner = r.oid)
            )
        )
        """,
    ).query(Boolean::class.java).single()

    private fun hasDefaultStore(): Boolean =
        jdbcClient.sql("SELECT coalesce(current_setting('menulabs.store_id', true), '') <> ''").query(Boolean::class.java).single()
}
