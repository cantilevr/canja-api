package pt.canja.api.identity.testing

import org.springframework.boot.test.context.TestComponent
import org.springframework.http.HttpHeaders
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.OAuthClientRepository
import pt.canja.api.identity.internal.core.application.service.AuthorizationStore
import pt.canja.api.identity.internal.core.application.service.ConnectionStore
import pt.canja.api.identity.internal.core.application.service.ResolvedClient
import pt.canja.api.identity.internal.core.domain.ClientIdentifier
import pt.canja.api.identity.internal.core.domain.ClientName
import pt.canja.api.identity.internal.core.domain.CodeVerifier
import pt.canja.api.identity.internal.core.domain.ConnectionEndReason
import pt.canja.api.identity.internal.core.domain.OAuthClient
import pt.canja.api.identity.internal.core.domain.OAuthClientKind
import pt.canja.api.identity.internal.core.domain.RedirectUri
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.platform.security.OAuthClientId
import pt.canja.api.platform.testing.fixtures.InCommand
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.UuidV7
import java.time.Clock
import java.time.Duration
import java.util.UUID
import java.util.function.Consumer

@TestComponent
class AgentBuilder(
    private val clients: OAuthClientRepository,
    private val authorizations: AuthorizationStore,
    private val connections: ConnectionStore,
    private val command: InCommand,
    private val clock: Clock,
) {
    @Transactional
    @OutsideAccount
    fun aClient(
        kind: OAuthClientKind = OAuthClientKind.REGISTERED,
        redirectUris: List<RedirectUri> = listOf(RedirectUri.of("https://agent.example/callback")),
        name: ClientName = ClientName.of("Test agent"),
    ): OAuthClient =
        when (kind) {
            OAuthClientKind.REGISTERED -> {
                OAuthClient.register(name, redirectUris, clock.instant())
            }

            OAuthClientKind.METADATA_DOCUMENT -> {
                OAuthClient.fromDocument(
                    ClientIdentifier.parse("https://agent.example/${UUID.randomUUID()}.json"),
                    name,
                    redirectUris,
                    clock.instant(),
                )
            }
        }.also(clients::insert)

    /** A registered client whose id has a prefix from before the current one. */
    @Transactional
    @OutsideAccount
    fun anEarlierClient(unusedFor: Duration = Duration.ZERO): OAuthClient {
        val lastUsedAt = clock.instant() - unusedFor
        return OAuthClient(
            OAuthClientId(UuidV7.next(clock)),
            ClientIdentifier.stored("earlier-client-${UUID.randomUUID()}"),
            OAuthClientKind.REGISTERED,
            ClientName.of("Earlier agent"),
            listOf(RedirectUri.of("https://agent.example/callback")),
            fetchedAt = null,
            createdAt = lastUsedAt,
            lastUsedAt = lastUsedAt,
            version = 0,
        ).also(clients::insert)
    }

    fun aPendingAuthorization(
        client: OAuthClient,
        redirectUri: RedirectUri = client.redirectUris.first(),
        verifier: CodeVerifier = Pkce.aVerifier(),
        state: String? = null,
        fetched: Boolean = false,
    ): PendingAuthorization =
        PendingAuthorization(
            authorizations.start(
                ResolvedClient(client, fetched),
                redirectUri,
                Pkce.challengeOf(verifier),
                state,
            ),
            verifier,
        )

    fun aConnection(
        account: AccountId,
        person: TestPerson,
        client: OAuthClient = aClient(),
    ): TestAgent {
        val pending = aPendingAuthorization(client)
        val approved =
            command.inAccount(account) {
                authorizations.approve(account, pending.authorization.id, person.person.id)
            }
        val tokens =
            authorizations.redeem(
                approved.code,
                client.clientId,
                pending.authorization.request.redirectUri.value,
                pending.verifier,
            )
        return TestAgent(approved.connection, client, tokens.access, tokens.refresh)
    }

    fun connected(agent: TestAgent): Consumer<HttpHeaders> =
        Consumer { it.setBearerAuth(agent.access.value) }

    fun endConnection(
        agent: TestAgent,
        reason: ConnectionEndReason = ConnectionEndReason.DISCONNECTED,
    ) {
        val account = agent.connection.account
        command.inAccount(account) { connections.end(account, agent.connection.id, reason) }
    }
}
