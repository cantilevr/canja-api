package pt.canja.api.identity.internal.adapter.job

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBeGreaterThanOrEqual
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Isolated
import org.springframework.context.annotation.Import
import pt.canja.api.account.testing.AccountBuilder
import pt.canja.api.account.testing.AccountFixtures
import pt.canja.api.identity.internal.core.domain.Authorization
import pt.canja.api.identity.internal.core.domain.AuthorizationId
import pt.canja.api.identity.internal.core.domain.AuthorizationRequest
import pt.canja.api.identity.internal.core.domain.ClientIdentifier
import pt.canja.api.identity.internal.core.domain.ClientName
import pt.canja.api.identity.internal.core.domain.CodeChallenge
import pt.canja.api.identity.internal.core.domain.Connection
import pt.canja.api.identity.internal.core.domain.ConnectionEndReason
import pt.canja.api.identity.internal.core.domain.OAuthClient
import pt.canja.api.identity.internal.core.domain.RedirectUri
import pt.canja.api.identity.testing.AgentBuilder
import pt.canja.api.identity.testing.ConnectionRows
import pt.canja.api.identity.testing.IdentityFixtures
import pt.canja.api.identity.testing.PersonBuilder
import pt.canja.api.identity.testing.SweptRows
import pt.canja.api.platform.command.CommandId
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.testing.UseCaseTest
import pt.canja.api.platform.testing.fixtures.CommandRows
import pt.canja.api.platform.testing.fixtures.TestClock
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.UuidV7

@Isolated
@Import(IdentityFixtures::class, AccountFixtures::class, CommandRows::class)
class OAuthSweepTest(
    dispatcher: Dispatcher,
    private val clock: TestClock,
    private val accounts: AccountBuilder,
    private val people: PersonBuilder,
    private val agents: AgentBuilder,
    private val connections: ConnectionRows,
    private val commands: CommandRows,
    private val rows: SweptRows,
    private val sweep: OAuthSweep,
) : UseCaseTest(dispatcher, clock) {
    @Test
    fun `deletes dead OAuth data, then each open account's ended connections, as System`() {
        // given
        val dead = aDeadAuthorization()
        rows.insert(dead)
        val unused =
            OAuthClient.register(
                NAME,
                listOf(CALLBACK),
                clock.now() - OAuthClient.KEPT_UNUSED,
            )
        rows.insert(unused)
        val earlier = agents.anEarlierClient(unusedFor = OAuthClient.KEPT_UNUSED)
        val first = accounts.anAccount().id
        val second = accounts.anAccount().id
        val ended = listOf(anEnded(first, unused), anEnded(second, unused))

        // when
        val count = sweep.run()

        // then
        rows.authorizationsLeftOf(listOf(dead.id)).shouldBeEmpty()
        rows.clientsLeftOf(listOf(earlier.id)).shouldBeEmpty()
        ended.forEach { connections.find(it.account, it.id).shouldBeNull() }
        rows.clientsLeftOf(listOf(unused.id)) shouldContainExactly listOf(unused.id)
        listOf(first, second).forEach { account ->
            commands
                .ids(account)
                .mapNotNull { commands.logged(account, CommandId(it)) }
                .filter { it.name == "identity:connections:delete-ended" } shouldHaveSize 1
        }
        count.shouldNotBeNull() shouldBeGreaterThanOrEqual 2 + ended.size
    }

    private fun anEnded(
        account: AccountId,
        client: OAuthClient,
    ): Connection {
        val endedAt = clock.now() - Connection.KEPT_INACTIVE
        val connection =
            Connection.open(
                account,
                people.aPerson().person.id,
                client.id,
                CALLBACK,
                endedAt - Connection.KEPT_INACTIVE,
            )
        connection.end(ConnectionEndReason.DISCONNECTED, endedAt)
        rows.insert(connection)
        return connection
    }

    private fun aDeadAuthorization(): Authorization {
        val created = clock.now() - Authorization.KEPT_DEAD - Authorization.LIFETIME
        return Authorization(
            AuthorizationId(UuidV7.next(clock)),
            AuthorizationRequest(
                ClientIdentifier.parse("https://agent.example/client.json"),
                NAME,
                null,
                CALLBACK,
                CodeChallenge.of("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM"),
                null,
            ),
            created,
            created + Authorization.LIFETIME,
            approval = null,
            usedAt = null,
            deniedAt = null,
            version = 0,
        )
    }

    private companion object {
        val NAME: ClientName = ClientName.of("Test agent")
        val CALLBACK: RedirectUri = RedirectUri.of("https://agent.example/callback")
    }
}
