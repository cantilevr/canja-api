package pt.canja.api.platform.testing.fixtures.module

import org.springframework.beans.factory.InitializingBean
import org.springframework.boot.test.context.TestComponent
import pt.canja.api.platform.persistence.Migrations
import pt.canja.api.platform.persistence.Schema

@TestComponent
class TestModuleMigration(
    private val migrations: Migrations,
) : InitializingBean {
    override fun afterPropertiesSet() {
        migrations.migrate(schema)
    }

    companion object {
        val schema =
            Schema("test_module", "pt/canja/api/platform/testing/fixtures/module/migration")
    }
}
