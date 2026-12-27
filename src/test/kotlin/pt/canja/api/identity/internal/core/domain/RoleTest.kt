package pt.canja.api.identity.internal.core.domain

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import pt.canja.api.platform.security.Permission
import pt.canja.api.shared.Module

class RoleTest {
    @Nested
    inner class Owner {
        @Test
        fun `grants every permission, of any module`() {
            // given
            val permissions = Module.entries.map { Permission(it, "things", "do") }

            // when
            val granted = permissions.filter { Role.OWNER.grants(it) }

            // then
            granted shouldBe permissions
        }
    }
}
