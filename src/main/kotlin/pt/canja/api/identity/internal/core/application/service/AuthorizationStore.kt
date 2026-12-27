package pt.canja.api.identity.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.AuthorizationRepository
import pt.canja.api.identity.internal.core.application.port.ConnectionRepository
import pt.canja.api.identity.internal.core.application.port.OAuthClientRepository
import pt.canja.api.identity.internal.core.application.port.OAuthTokenRepository
import pt.canja.api.identity.internal.core.domain.Authorization
import pt.canja.api.identity.internal.core.domain.AuthorizationId
import pt.canja.api.identity.internal.core.domain.AuthorizationRequest
import pt.canja.api.identity.internal.core.domain.ClientDocument
import pt.canja.api.identity.internal.core.domain.ClientIdentifier
import pt.canja.api.identity.internal.core.domain.CodeChallenge
import pt.canja.api.identity.internal.core.domain.CodeVerifier
import pt.canja.api.identity.internal.core.domain.Connection
import pt.canja.api.identity.internal.core.domain.OAuthClient
import pt.canja.api.identity.internal.core.domain.OAuthToken
import pt.canja.api.identity.internal.core.domain.RedirectUri
import pt.canja.api.identity.internal.core.domain.Token
import pt.canja.api.identity.internal.core.domain.error.IdentityErrors
import pt.canja.api.platform.command.InAccount
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.platform.error.NotFound
import pt.canja.api.platform.error.Refused
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.PersonId
import java.time.Clock

@Service
class AuthorizationStore(
    private val authorizations: AuthorizationRepository,
    private val clients: OAuthClientRepository,
    private val connections: ConnectionRepository,
    private val tokens: OAuthTokenRepository,
    private val clock: Clock,
) {
    @Transactional
    @OutsideAccount
    fun start(
        resolved: ResolvedClient,
        redirectUri: RedirectUri,
        challenge: CodeChallenge,
        state: String?,
    ): Authorization {
        val client = resolved.client
        val document =
            if (resolved.fetched) {
                ClientDocument(client.redirectUris, checkNotNull(client.fetchedAt))
            } else {
                null
            }
        val request =
            AuthorizationRequest(
                client.clientId,
                client.name,
                document,
                redirectUri,
                challenge,
                state,
            )
        val authorization = Authorization.start(request, clock.instant())
        authorizations.insert(authorization)
        return authorization
    }

    @Transactional
    fun approve(
        @InAccount account: AccountId,
        id: AuthorizationId,
        person: PersonId,
    ): Approved {
        val authorization = lockPresent(id)
        val client = clientOf(authorization.request)
        val now = clock.instant()
        val code = Token.generate()
        val connection =
            Connection.open(account, person, client.id, authorization.request.redirectUri, now)
        authorization.approve(connection.id, code.hash(), now)
        client.use(now)
        check(clients.update(client)) { "${client.id} changed while $id was being approved" }
        connections.insert(connection)
        check(authorizations.update(authorization)) { "$id changed while it was being approved" }
        return Approved(connection, code, authorization)
    }

    private fun clientOf(request: AuthorizationRequest): OAuthClient {
        val document =
            request.document
                ?: return checkNotNull(clients.lockByClientId(request.clientId)) {
                    "${request.clientId} is registered, but isn't saved"
                }
        return clients.upsertDocument(
            OAuthClient.fromDocument(
                request.clientId,
                request.clientName,
                document.redirectUris,
                document.fetchedAt,
            ),
        )
    }

    @Transactional
    @OutsideAccount
    fun deny(id: AuthorizationId): Authorization {
        val authorization = lockPresent(id)
        authorization.deny(clock.instant())
        check(authorizations.update(authorization)) { "$id changed while it was being denied" }
        return authorization
    }

    @Transactional
    @OutsideAccount
    fun redeem(
        code: Token,
        clientId: ClientIdentifier,
        redirectUri: String,
        verifier: CodeVerifier,
    ): IssuedTokens {
        val authorization = authorizations.lockByCodeHash(code.hash()) ?: throw codeInvalid()
        val approval = checkNotNull(authorization.approval) { "${authorization.id} has no code" }
        val connection = connections.findAcrossAccounts(approval.connection) ?: throw codeInvalid()
        val now = clock.instant()
        authorization.redeem(connection, clientId, redirectUri, verifier, now)
        check(authorizations.update(authorization)) {
            "${authorization.id} changed while it was being redeemed"
        }
        val pair = OAuthToken.pair(connection.id, now)
        tokens.insert(pair.access)
        tokens.insert(pair.refresh)
        return IssuedTokens.of(pair)
    }

    @Transactional
    @OutsideAccount
    fun deleteDead(): Int {
        val now = clock.instant()
        return authorizations.deleteDead(now) +
            tokens.deleteExpired(now) +
            tokens.deleteOrphaned() +
            clients.deleteUnused(now)
    }

    private fun codeInvalid() = Refused(IdentityErrors.OAUTH_CODE_INVALID)

    private fun lockPresent(id: AuthorizationId): Authorization =
        authorizations.lock(id) ?: throw NotFound(IdentityErrors.AUTHORIZATION_NOT_FOUND)
}
