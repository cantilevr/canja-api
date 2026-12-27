package pt.canja.api.account.internal.core.application.permission

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import pt.canja.api.platform.security.AdminActor
import pt.canja.api.platform.security.AnonymousActor
import pt.canja.api.platform.security.Permission
import pt.canja.api.platform.security.PermissionCatalogue
import pt.canja.api.platform.security.PersonActor
import pt.canja.api.platform.security.SessionId
import pt.canja.api.platform.security.SystemActor
import pt.canja.api.shared.PersonId
import java.util.UUID

class AccountPermissionsTest {
    private val catalogue = PermissionCatalogue(listOf(AccountPermissions))

    @Test
    fun `declares every permission in application md, held as the README says`() {
        // given
        val person = PersonActor(PersonId(UUID.randomUUID()), SessionId(UUID.randomUUID()))

        // when
        val admin = catalogue.own(AdminActor).keys()
        val ownedByPerson = catalogue.own(person).keys()
        val system = catalogue.own(SystemActor).keys()
        val roles = catalogue.roles.keys()
        val anonymous = catalogue.own(AnonymousActor)
        val agents = catalogue.openToAgents.keys()

        // then
        admin shouldBe
            setOf(
                "account:owners:invite",
                "account:products:turn-on",
                "account:products:turn-off",
                "account:accounts:list",
            )
        ownedByPerson shouldBe setOf("account:accounts:list-mine")
        system shouldBe setOf("account:logos:sweep")
        roles shouldBe
            setOf(
                "account:accounts:view",
                "account:details:change",
                "account:logo:upload",
                "account:logo:change",
                "account:logo:remove",
                "account:address:claim",
                "account:languages:change",
            )
        anonymous.shouldBeEmpty()
        agents shouldBe setOf("account:accounts:view")
    }

    private fun Set<Permission>.keys() = map { it.key }.toSet()
}
