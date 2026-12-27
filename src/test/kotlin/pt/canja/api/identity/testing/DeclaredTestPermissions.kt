package pt.canja.api.identity.testing

import org.springframework.boot.test.context.TestComponent
import pt.canja.api.platform.security.DeclaredPermissions
import pt.canja.api.platform.testing.fixtures.module.TestPermissions

@TestComponent
class DeclaredTestPermissions : DeclaredPermissions {
    override val roles =
        setOf(TestPermissions.WIDGETS_ADD, TestPermissions.WIDGETS_READ, TestPermissions.WINES_ADD)
    override val anonymous = setOf(TestPermissions.WIDGETS_LOOK)
    override val person = setOf(TestPermissions.WIDGETS_COUNT_OUTSIDE)
    override val admin = setOf(TestPermissions.WIDGETS_COUNT_ALL)
    override val system = setOf(TestPermissions.WIDGETS_BREAK)
    override val agents = setOf(TestPermissions.WIDGETS_ADD, TestPermissions.WINES_ADD)
}
