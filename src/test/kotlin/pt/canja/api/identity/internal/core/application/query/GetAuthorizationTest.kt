package pt.canja.api.identity.internal.core.application.query

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Isolated
import org.springframework.context.annotation.Import
import pt.canja.api.identity.internal.core.application.service.AuthorizationStore
import pt.canja.api.identity.internal.core.application.view.AuthorizationView
import pt.canja.api.identity.internal.core.domain.AuthorizationId
import pt.canja.api.identity.internal.core.domain.ClientName
import pt.canja.api.identity.internal.core.domain.OAuthClientKind
import pt.canja.api.identity.internal.core.domain.RedirectUri
import pt.canja.api.identity.testing.AgentBuilder
import pt.canja.api.identity.testing.IdentityFixtures
import pt.canja.api.identity.testing.PersonBuilder
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.error.NotFound
import pt.canja.api.platform.error.Refused
import pt.canja.api.platform.error.Unauthenticated
import pt.canja.api.platform.security.AnonymousActor
import pt.canja.api.platform.testing.UseCaseTest
import pt.canja.api.platform.testing.fixtures.TestClock
import java.time.Duration
import java.util.UUID

@Import(IdentityFixtures::class)
class GetAuthorizationTest(
    dispatcher: Dispatcher,
    private val clock: TestClock,
    private val people: PersonBuilder,
    private val agents: AgentBuilder,
    private val store: AuthorizationStore,
) : UseCaseTest(dispatcher, clock) {
    @Test
    fun `answers a registered client's pending authorization, as registered`() {
        // given
        val client =
            agents.aClient(
                OAuthClientKind.REGISTERED,
                listOf(RedirectUri.of("https://other.example/cb"), RedirectUri.of(CALLBACK)),
                ClientName.of("Some agent"),
            )
        val authorization =
            agents.aPendingAuthorization(client, RedirectUri.of(CALLBACK)).authorization

        // when
        val view = get(authorization.id)

        // then
        view shouldBe
            AuthorizationView(
                authorization.id,
                ClientName.of("Some agent"),
                client.clientId.value,
                OAuthClientKind.REGISTERED,
                "agent.example",
                clock.instant() + Duration.ofMinutes(10),
            )
    }

    @Test
    fun `answers a metadata document's client as such`() {
        // given
        val client = agents.aClient(OAuthClientKind.METADATA_DOCUMENT)
        val authorization = agents.aPendingAuthorization(client).authorization

        // when
        val view = get(authorization.id)

        // then
        view.clientId shouldBe client.clientId.value
        view.clientKind shouldBe OAuthClientKind.METADATA_DOCUMENT
    }

    @Test
    fun `answers one of an agent registered under an earlier prefix, as registered`() {
        // given
        val client = agents.anEarlierClient()
        val authorization = agents.aPendingAuthorization(client).authorization

        // when
        val view = get(authorization.id)

        // then
        view.clientId shouldBe client.clientId.value
        view.clientKind shouldBe OAuthClientKind.REGISTERED
    }

    @Test
    fun `refuses an unknown authorization as not found`() {
        // when
        val refused =
            shouldThrow<NotFound> { get(AuthorizationId(UUID.randomUUID())) }

        // then
        refused.code.key shouldBe "identity.authorization.not_found"
    }

    @Test
    fun `refuses one already answered as answered`() {
        // given
        val authorization = agents.aPendingAuthorization(agents.aClient()).authorization
        store.deny(authorization.id)

        // when
        val refused = shouldThrow<Refused> { get(authorization.id) }

        // then
        refused.code.key shouldBe "identity.authorization.answered"
    }

    @Test
    fun `refuses the anonymous actor`() {
        // given
        val authorization = agents.aPendingAuthorization(agents.aClient()).authorization

        // when / then
        shouldThrow<Unauthenticated> {
            ask(GetAuthorization.Query(authorization.id), by = AnonymousActor)
        }
    }

    @Nested
    @Isolated
    inner class `After its 10 minutes` {
        @Test
        fun `refuses one whose 10 minutes are up as expired`() {
            // given
            val authorization = agents.aPendingAuthorization(agents.aClient()).authorization
            clock.advance(Duration.ofMinutes(10))

            // when
            val refused = shouldThrow<Refused> { get(authorization.id) }

            // then
            refused.code.key shouldBe "identity.authorization.expired"
        }
    }

    private fun get(id: AuthorizationId) =
        ask(GetAuthorization.Query(id), by = people.aPerson().actor)

    private companion object {
        const val CALLBACK = "https://agent.example/callback"
    }
}
