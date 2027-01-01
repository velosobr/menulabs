package io.github.velosobr.menulabs.database

import org.springframework.jdbc.core.simple.JdbcClient

private val sharedTables = mapOf(
    "accounts.users" to "A person exists before the store and may have many",
    "accounts.sessions" to "Belongs to the account, and is read before the store is known",
    "accounts.refresh_tokens" to "Belongs to the account, and is read before the store is known",
    "accounts.password_reset_tokens" to "Belongs to the account, and is used by someone who cannot sign in",
    "accounts.email_changes" to "Belongs to the account, which may have many stores or none",
    "accounts.store_members" to "Tells which stores an account may use, so it is read before the store is defined",
    "admin.operations" to "Records what the platform did to accounts and stores, and only an administrator reads it",
    "flyway.flyway_schema_history" to "History of the migrations, out of reach of the application",
    "media.stores_with_images" to "Lists the stores, so that a job can open a transaction for each one",
    "orders.tracking_codes" to "Turns the link of a customer into a store, so it is read before the store is known",
    "stores.links" to "Turns a public link into a store, so it is read before the store is known",
    "sample.accounts" to "Test table that stands for the ones without a store",
)

private const val TABLES = """
    WITH module_schemas AS (
        SELECT oid, nspname FROM pg_namespace WHERE nspname <> 'information_schema' AND nspname NOT LIKE 'pg\_%'
    ), relations AS (
        SELECT c.*, s.nspname || '.' || c.relname AS name
        FROM pg_class c JOIN module_schemas s ON s.oid = c.relnamespace
    ), tables AS (
        SELECT * FROM relations WHERE relkind IN ('r', 'p')
    ), store_tables AS (
        SELECT t.*, a.attnum AS store_id
        FROM tables t LEFT JOIN pg_attribute a ON a.attrelid = t.oid AND a.attname = 'store_id' AND a.atttypid = 'uuid'::regtype AND a.attnotnull
        WHERE t.name NOT IN (:shared)
    )
"""

private const val VIOLATIONS = """
    SELECT name || ' has no store_id uuid NOT NULL' FROM store_tables WHERE store_id IS NULL
    UNION ALL
    SELECT name || ' does not enable and force row level security' FROM store_tables WHERE NOT (relrowsecurity AND relforcerowsecurity)
    UNION ALL
    SELECT name || ' does not have store_isolation as its only policy' FROM store_tables t
    WHERE (
        SELECT array_agg(row(polcmd, polpermissive, polroles, polwithcheck IS NULL, pg_get_expr(polqual, polrelid))::text)
        FROM pg_policy WHERE polrelid = t.oid
    ) IS DISTINCT FROM ARRAY[
        row('*'::"char", true, '{0}'::oid[], true, '(store_id = (current_setting(''menulabs.store_id''::text))::uuid)')::text
    ]
    UNION ALL
    SELECT name || ' has no primary key that starts with store_id' FROM store_tables t
    WHERE NOT EXISTS (SELECT FROM pg_index WHERE indrelid = t.oid AND indisprimary AND indkey[0] = t.store_id)
    UNION ALL
    SELECT t.name || ' has a unique rule that crosses stores: ' || indexrelid::regclass
    FROM store_tables t JOIN pg_index i ON i.indrelid = t.oid
    WHERE (indisunique OR indisexclusion) AND NOT EXISTS (SELECT FROM generate_series(0, indnkeyatts - 1) AS position WHERE indkey[position] = t.store_id)
    UNION ALL
    SELECT t.name || ' has a foreign key that crosses stores: ' || conname
    FROM store_tables t JOIN pg_constraint c ON c.conrelid = t.oid AND contype = 'f'
    WHERE NOT EXISTS (
        SELECT FROM unnest(conkey, confkey) AS pair (source, target)
        JOIN pg_attribute a ON a.attrelid = confrelid AND a.attnum = target
        WHERE source = t.store_id AND a.attname = 'store_id'
    )
    UNION ALL
    SELECT name || ' gives the application more than reading and writing rows' FROM tables
    WHERE has_table_privilege('menulabs_app', oid, 'TRUNCATE, REFERENCES, TRIGGER, MAINTAIN')
    UNION ALL
    SELECT nspname || ' lets the application create objects' FROM module_schemas WHERE has_schema_privilege('menulabs_app', oid, 'CREATE')
    UNION ALL
    SELECT name || ' is a view without security_invoker' FROM relations
    WHERE relkind = 'v' AND NOT coalesce(reloptions && ARRAY['security_invoker=true', 'security_invoker=on', 'security_invoker=1'], false)
    UNION ALL
    SELECT name || ' cannot have row level security' FROM relations WHERE relkind IN ('m', 'f')
    UNION ALL
    SELECT p.oid::regprocedure || ' runs with the privileges of its owner' FROM pg_proc p JOIN module_schemas s ON s.oid = pronamespace WHERE prosecdef
    UNION ALL
    SELECT shared || ' is an exception for a table that does not exist' FROM unnest(ARRAY[:shared]) AS shared WHERE shared NOT IN (SELECT name FROM tables)
"""

internal fun JdbcClient.storeTables(): List<String> = queryTables("SELECT name FROM store_tables ORDER BY name")

internal fun JdbcClient.storeTableViolations(): List<String> = queryTables(VIOLATIONS)

private fun JdbcClient.queryTables(query: String): List<String> =
    sql(TABLES + query).param("shared", sharedTables.keys).query(String::class.java).list().filterNotNull()
