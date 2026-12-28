package pt.canja.api.platform.testing.fixtures

import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.test.context.DynamicPropertyRegistrar
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.MountableFile
import pt.canja.api.platform.testing.fixtures.module.TestModule

@TestConfiguration(proxyBeanMethods = false)
@Import(TestModule::class)
class TestDatabase {
    @Bean
    fun jdbcConnectionDetails(): JdbcConnectionDetails = TestPostgres.app

    @Bean
    fun flywayAsOwner() =
        DynamicPropertyRegistrar {
            it.add("spring.flyway.user") { TestPostgres.OWNER }
            it.add("spring.flyway.password") { TestPostgres.OWNER }
        }
}

object TestPostgres {
    const val OWNER = "canja_owner"
    const val APP = "canja_app"
    private const val MAX_CONNECTIONS = 500

    val container: PostgreSQLContainer by lazy {
        PostgreSQLContainer("postgres:18-alpine")
            .withDatabaseName("canja")
            .withCommand("postgres", "-c", "fsync=off", "-c", "max_connections=$MAX_CONNECTIONS")
            .withCopyFileToContainer(
                MountableFile.forClasspathResource("database/roles.sql"),
                "/docker-entrypoint-initdb.d/roles.sql",
            ).also { it.start() }
    }

    val app: JdbcConnectionDetails by lazy { connection(container.databaseName, APP) }

    fun connection(
        database: String,
        role: String,
    ): JdbcConnectionDetails =
        object : JdbcConnectionDetails {
            override fun getUsername() = role

            override fun getPassword() = role

            override fun getJdbcUrl() = urlOf(database)
        }

    fun urlOf(database: String): String =
        container.jdbcUrl.replace("/${container.databaseName}", "/$database")
}
