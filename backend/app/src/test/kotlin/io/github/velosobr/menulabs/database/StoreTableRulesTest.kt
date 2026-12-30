package io.github.velosobr.menulabs.database

import io.github.velosobr.menulabs.BackendTest
import io.github.velosobr.menulabs.ownerDataSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.jdbc.support.JdbcTransactionManager
import org.springframework.transaction.support.TransactionTemplate
import org.testcontainers.postgresql.PostgreSQLContainer

class StoreTableRulesTest : BackendTest() {

    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Autowired
    private lateinit var postgres: PostgreSQLContainer

    @Test
    fun `every table is isolated by store`() {
        assertEquals(emptyList<String>(), jdbcClient.storeTableViolations())
    }

    @ParameterizedTest(name = "{1}")
    @CsvSource(
        delimiter = '|',
        textBlock = """
CREATE TABLE sample.coupons (id uuid PRIMARY KEY)                                                       | sample.coupons has no store_id
CREATE TABLE sample.coupons (store_id uuid, id uuid UNIQUE)                                             | sample.coupons has no store_id
ALTER TABLE sample.orders DISABLE ROW LEVEL SECURITY                                                    | sample.orders does not enable and force
ALTER TABLE sample.orders NO FORCE ROW LEVEL SECURITY                                                   | sample.orders does not enable and force
DROP POLICY store_isolation ON sample.orders                                                            | sample.orders does not have store_isolation
ALTER POLICY store_isolation ON sample.orders USING (true)                                              | sample.orders does not have store_isolation
ALTER POLICY store_isolation ON sample.orders WITH CHECK (true)                                         | sample.orders does not have store_isolation
CREATE POLICY extra ON sample.orders FOR SELECT USING (true)                                            | sample.orders does not have store_isolation
ALTER TABLE sample.order_items DROP CONSTRAINT order_items_pkey, ADD PRIMARY KEY (id, store_id)         | sample.order_items has no primary key that starts with store_id
ALTER TABLE sample.orders ADD UNIQUE (customer)                                                         | sample.orders has a unique rule that crosses stores
CREATE UNIQUE INDEX ON sample.orders (customer) INCLUDE (store_id)                                      | sample.orders has a unique rule that crosses stores
CREATE TABLE sample.a (store_id uuid NOT NULL, id uuid UNIQUE); CREATE TABLE sample.b (store_id uuid NOT NULL, a_id uuid REFERENCES sample.a (id)) | sample.b has a foreign key that crosses stores
GRANT TRUNCATE ON sample.orders TO menulabs_app                                                         | sample.orders gives the application more
GRANT ALL ON sample.orders TO PUBLIC                                                                    | sample.orders gives the application more
GRANT CREATE ON SCHEMA sample TO menulabs_app                                                           | sample lets the application create objects
CREATE VIEW sample.report AS SELECT * FROM sample.orders                                                | sample.report is a view without security_invoker
CREATE MATERIALIZED VIEW sample.report AS SELECT 1                                                      | sample.report cannot have row level security
CREATE FUNCTION sample.count_orders() RETURNS bigint SECURITY DEFINER RETURN 1                          | sample.count_orders() runs with the privileges of its owner
DROP TABLE flyway.flyway_schema_history                                                                 | flyway.flyway_schema_history is an exception for a table that does not exist""",
    )
    fun `a migration is refused when`(migration: String, violation: String) {
        val violations = postgres.ownerDataSource().use { dataSource ->
            TransactionTemplate(JdbcTransactionManager(dataSource)).execute { transaction ->
                transaction.setRollbackOnly()
                JdbcTemplate(dataSource).execute("TRUNCATE sample.orders CASCADE; $migration")
                JdbcClient.create(dataSource).storeTableViolations()
            }
        }

        assertTrue(violations.any { it.startsWith(violation) }) { violations.toString() }
    }
}
