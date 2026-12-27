package pt.canja.api.identity.internal.core.application.query

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.Import
import pt.canja.api.account.testing.AccountBuilder
import pt.canja.api.account.testing.AccountFixtures
import pt.canja.api.identity.internal.core.application.view.ConnectionView
import pt.canja.api.identity.internal.core.domain.ClientName
import pt.canja.api.identity.internal.core.domain.Connection
import pt.canja.api.identity.internal.core.domain.OAuthClient
import pt.canja.api.identity.internal.core.domain.OAuthToken
import pt.canja.api.identity.internal.core.domain.OAuthTokenId
import pt.canja.api.identity.internal.core.domain.OAuthTokenKind
import pt.canja.api.identity.internal.core.domain.PersonName
import pt.canja.api.identity.internal.core.domain.RedirectUri
import pt.canja.api.identity.internal.core.domain.Token
import pt.canja.api.identity.testing.AgentBuilder
import pt.canja.api.identity.testing.IdentityFixtures
import pt.canja.api.identity.testing.PersonBuilder
import pt.canja.api.identity.testing.SweptRows
import pt.canja.api.identity.testing.TestPerson
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.error.NotAllowed
import pt.canja.api.platform.security.Actor
import pt.canja.api.platform.security.AgentActor
import pt.canja.api.platform.testing.UseCaseTest
import pt.canja.api.platform.testing.fixtures.TestClock
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.UuidV7
import java.time.Duration
import java.time.Instant

@Import(IdentityFixtures::class, AccountFixtures::class)
class ListAgentsTest(
    dispatcher: Dispatcher,
    private val clock: TestClock,
    private val accounts: AccountBuilder,
    private val people: PersonBuilder,
    private val agents: AgentBuilder,
    private val rows: SweptRows,
) : UseCaseTest(dispatcher, clock) {
    private val account by lazy { accounts.anAccount().id }
    private val owner by lazy { people.anOwner(account) }
    private val client by lazy { agents.aClient() }

    @Test
    fun `lists an active connection with its client, where it returns to and who connected it`() {
        // given
        val ana = people.aPerson(name = PersonName.of("Ana"))
        val claude =
            agents.aClient(
                redirectUris = listOf(RedirectUri.of("https://claude.ai/api/mcp/auth_callback")),
                name = ClientName.of("Claude"),
            )
        val connected = clock.now() - Duration.ofDays(3)
        val connection = aConnection(connected, claude, ana)
        rows.insert(aRefresh(connection, created = connected))

        // when
        val listed = list()

        // then
        listed shouldContainExactly
            listOf(
                ConnectionView(
                    connection.id,
                    ClientName.of("Claude"),
                    "claude.ai",
                    ana.person.id,
                    "Ana",
                    connected,
                    connected,
                ),
            )
    }

    @Test
    fun `lists an agent registered under an earlier prefix`() {
        // given
        val connected = clock.now() - Duration.ofDays(3)
        val connection = aConnection(connected, agents.anEarlierClient())
        rows.insert(aRefresh(connection, created = connected))

        // when
        val listed = list()

        // then
        listed.map { it.id } shouldContainExactly listOf(connection.id)
    }

    @Test
    fun `lists them newest first`() {
        // given
        val oldest = anExchanged(clock.now() - Duration.ofDays(9))
        val newest = anExchanged(clock.now() - Duration.ofDays(1))
        val middle = anExchanged(clock.now() - Duration.ofDays(5))

        // when
        val listed = list()

        // then
        listed.map { it.id } shouldContainExactly listOf(newest.id, middle.id, oldest.id)
    }

    @Test
    fun `answers when it was last used, the latest use of any of its tokens`() {
        // given
        val connected = clock.now() - Duration.ofDays(20)
        val connection = aConnection(connected)
        val tokens =
            listOf(
                aRefresh(connection, created = connected, rotated = connected + Duration.ofDays(4)),
                aRefresh(connection, created = connected + Duration.ofDays(4)),
                anAccess(connection, created = connected, used = connected + Duration.ofDays(6)),
                anAccess(connection, created = connected + Duration.ofDays(4)),
            )
        rows.insert(*tokens.toTypedArray())

        // when
        val listed = list().single()

        // then
        listed.lastUsedAt shouldBe tokens.maxOf { it.lastUse }
        listed.lastUsedAt shouldBe connected + Duration.ofDays(6)
    }

    @Test
    fun `leaves out ended connections, expired ones and those whose code was never exchanged`() {
        // given
        val active = anExchanged(clock.now() - Duration.ofDays(2))
        agents.endConnection(agents.aConnection(account, owner))
        val expired = aConnection(clock.now() - Duration.ofDays(40))
        rows.insert(aRefresh(expired, created = clock.now() - REFRESH))
        aConnection(clock.now() - Duration.ofMinutes(5))
        val lastDay = aConnection(clock.now() - Duration.ofDays(40))
        rows.insert(aRefresh(lastDay, created = clock.now() - REFRESH + TICK))

        // when
        val listed = list()

        // then
        listed.map { it.id } shouldContainExactlyInAnyOrder listOf(active.id, lastDay.id)
    }

    @Test
    fun `leaves out another account's connections`() {
        // given
        val other = accounts.anAccount().id
        val theirs = aConnection(clock.now() - Duration.ofDays(1), account = other)
        rows.insert(aRefresh(theirs, created = clock.now() - Duration.ofDays(1)))

        // when
        val listed = list()

        // then
        listed.shouldBeEmpty()
    }

    @Test
    fun `refuses someone who isn't an owner of the account`() {
        // when / then
        shouldThrow<NotAllowed> { list(by = people.aPerson().actor) }
    }

    @Test
    fun `refuses an owner of another account`() {
        // given
        val elsewhere = people.anOwner(accounts.anAccount().id)

        // when / then
        shouldThrow<NotAllowed> { list(by = elsewhere.actor) }
    }

    @Test
    fun `refuses an agent, even one its owner connected`() {
        // given
        val agent = agents.aConnection(account, owner)
        val actor =
            AgentActor(owner.person.id, account, agent.connection.id, agent.client.id)

        // when / then
        shouldThrow<NotAllowed> { list(by = actor) }
    }

    private fun list(by: Actor = owner.actor) = ask(ListAgents.Query(account), by)

    private fun anExchanged(connected: Instant): Connection =
        aConnection(connected).also { rows.insert(aRefresh(it, created = connected)) }

    private fun aConnection(
        created: Instant,
        client: OAuthClient = this.client,
        person: TestPerson = people.aPerson(),
        account: AccountId = this.account,
    ): Connection =
        Connection
            .open(account, person.person.id, client.id, client.redirectUris.first(), created)
            .also(rows::insert)

    private fun aRefresh(
        connection: Connection,
        created: Instant,
        rotated: Instant? = null,
    ) = aToken(connection, OAuthTokenKind.REFRESH, created, used = null, rotated)

    private fun anAccess(
        connection: Connection,
        created: Instant,
        used: Instant? = null,
    ) = aToken(connection, OAuthTokenKind.ACCESS, created, used, rotated = null)

    private fun aToken(
        connection: Connection,
        kind: OAuthTokenKind,
        created: Instant,
        used: Instant?,
        rotated: Instant?,
    ) = OAuthToken(
        OAuthTokenId(UuidV7.next(clock)),
        connection.id,
        kind,
        Token.generate().hash(),
        created,
        created + kind.lifetime,
        used,
        rotated,
        version = 0,
    )

    private companion object {
        val TICK: Duration = Duration.ofNanos(1_000)
        val REFRESH: Duration = OAuthTokenKind.REFRESH.lifetime
    }
}
