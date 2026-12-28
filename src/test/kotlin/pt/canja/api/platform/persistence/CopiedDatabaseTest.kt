package pt.canja.api.platform.persistence

import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import org.jooq.SQLDialect
import org.jooq.impl.DSL
import org.junit.jupiter.api.Test
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.test.context.DynamicPropertyRegistrar
import pt.canja.api.platform.testing.IntegrationTest
import pt.canja.api.platform.testing.fixtures.CommandRows
import pt.canja.api.platform.testing.fixtures.TestPostgres
import pt.canja.api.platform.testing.fixtures.module.TestModule
import pt.canja.api.platform.testing.fixtures.module.TestModuleMigration
import pt.canja.api.platform.testing.fixtures.module.Widgets
import pt.canja.api.shared.AccountId
import java.sql.DriverManager
import java.util.UUID

@IntegrationTest
@SpringBootTest
@Import(CopiedDatabase::class, CommandRows::class)
class CopiedDatabaseTest(
    private val widgets: Widgets,
    private val rows: CommandRows,
) {
    @Test
    fun `a write is recorded under roles the database wasn't made with`() {
        // given
        val account = anAccount()

        // when
        val id = widgets.add(account, "recorded")

        // then
        rows.changes(account).map { it.table to it.row } shouldBe
            listOf("test_module.widget" to id)
    }

    @Test
    fun `an account sees only its own rows`() {
        // given
        val mine = anAccount()
        val theirs = anAccount()
        val id = widgets.add(mine, "mine")

        // when
        val seenByThem = widgets.nameOf(theirs, id)

        // then
        seenByThem shouldBe null
        widgets.nameOf(mine, id) shouldBe "mine"
    }

    @Test
    fun `no migration runs again`() {
        // when
        val copied = CopiedPostgres.migrationsIn(CopiedPostgres.COPY)

        // then
        copied.shouldNotBeEmpty()
        copied shouldBe CopiedPostgres.migrationsIn(CopiedPostgres.ORIGINAL)
    }

    private fun anAccount() = AccountId(UUID.randomUUID())
}

@TestConfiguration(proxyBeanMethods = false)
@Import(TestModule::class)
class CopiedDatabase {
    @Bean
    fun jdbcConnectionDetails(): JdbcConnectionDetails = CopiedPostgres.app

    @Bean
    fun flywayAsOwner() =
        DynamicPropertyRegistrar {
            it.add("spring.flyway.user") { CopiedPostgres.OWNER }
            it.add("spring.flyway.password") { CopiedPostgres.OWNER }
        }
}

/** A database the tests' roles made, restored without owners or grants under other roles. */
object CopiedPostgres {
    const val ORIGINAL = "original"
    const val COPY = "copy"
    const val OWNER = "other_owner"
    private const val APP = "other_app"
    private val container = TestPostgres.container

    val app: JdbcConnectionDetails by lazy {
        inPostgres(
            """
            psql -c "create database $ORIGINAL owner ${TestPostgres.OWNER}"
            psql -c "create role $OWNER login password '$OWNER'"
            psql -c "create role $APP login password '$APP'"
            psql -c "create database $COPY owner $OWNER"
            """,
        )
        migrateOriginal()
        inPostgres(
            """
            pg_dump --no-owner --no-privileges $ORIGINAL > /tmp/$ORIGINAL.sql
            PGUSER=$OWNER psql -v ON_ERROR_STOP=1 -d $COPY -f /tmp/$ORIGINAL.sql
            """,
        )
        connection(COPY, APP)
    }

    fun migrationsIn(database: String): List<String> =
        DriverManager
            .getConnection(urlOf(database), container.username, container.password)
            .use { connection ->
                val db = DSL.using(connection, SQLDialect.POSTGRES)
                schemas().flatMap { schema ->
                    db
                        .fetch(
                            "select script, checksum, installed_on " +
                                "from ${schema.name}.flyway_schema_history order by installed_rank",
                        ).map { "${schema.name}: $it" }
                }
            }

    private fun migrateOriginal() {
        val migrations =
            Migrations(
                connection(ORIGINAL, TestPostgres.APP),
                TestPostgres.OWNER,
                TestPostgres.OWNER,
            )
        schemas().forEach(migrations::migrate)
    }

    private fun schemas() =
        listOf(Schema.platform) + Schema.ofModules() + TestModuleMigration.schema

    private fun inPostgres(script: String) {
        val user = "export PGUSER=${container.username} PGDATABASE=${container.databaseName}"
        val result =
            container.execInContainer("sh", "-ec", "$user\n${script.trimIndent()}")
        check(result.exitCode == 0) { result.stderr }
    }

    private fun connection(
        database: String,
        user: String,
    ): JdbcConnectionDetails =
        object : JdbcConnectionDetails {
            override fun getUsername() = user

            override fun getPassword() = user

            override fun getJdbcUrl() = urlOf(database)
        }

    private fun urlOf(database: String) =
        container.jdbcUrl.replace("/${container.databaseName}", "/$database")
}
