package pt.canja.api.listing.internal.core.application.permission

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

class ListingPermissionsTest {
    private val catalogue = PermissionCatalogue(listOf(ListingPermissions))

    @Test
    fun `declares every permission in application md, held as the README says`() {
        // given
        val person = PersonActor(PersonId(UUID.randomUUID()), SessionId(UUID.randomUUID()))

        // when
        val system = catalogue.own(SystemActor).keys()

        // then
        system shouldBe setOf("listing:photos:sweep")
        catalogue.own(AdminActor).shouldBeEmpty()
        catalogue.own(person).shouldBeEmpty()
        catalogue.own(AnonymousActor).shouldBeEmpty()
        catalogue.roles.shouldBeEmpty()
    }

    private fun Set<Permission>.keys() = map { it.key }.toSet()
}
