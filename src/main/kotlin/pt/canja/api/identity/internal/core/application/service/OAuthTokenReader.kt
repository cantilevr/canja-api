package pt.canja.api.identity.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.ConnectionRepository
import pt.canja.api.identity.internal.core.application.port.OAuthTokenRepository
import pt.canja.api.identity.internal.core.domain.Connection
import pt.canja.api.identity.internal.core.domain.OAuthTokenKind
import pt.canja.api.identity.internal.core.domain.OAuthTokenValue
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.platform.security.OAuthClientId
import java.time.Clock

@Service
class OAuthTokenReader(
    private val tokens: OAuthTokenRepository,
    private val connections: ConnectionRepository,
    private val clock: Clock,
) {
    @Transactional(readOnly = true)
    @OutsideAccount
    fun active(value: OAuthTokenValue): ActiveOAuthToken? {
        val token =
            tokens
                .findByHash(value.hash(), OAuthTokenKind.ACCESS)
                ?.takeIf { it.isLive(clock.instant()) } ?: return null
        val connection =
            connections.findAcrossAccounts(token.connection)?.takeIf { !it.isEnded } ?: return null
        return ActiveOAuthToken(token, connection)
    }

    @Transactional(readOnly = true)
    @OutsideAccount
    fun connectionOf(
        value: OAuthTokenValue,
        client: OAuthClientId,
    ): Connection? {
        val token = tokens.findByHash(value.hash(), OAuthTokenKind.REFRESH) ?: return null
        return connections.findAcrossAccounts(token.connection)?.takeIf { it.client == client }
    }

    @Transactional(readOnly = true)
    @OutsideAccount
    fun liveConnectionOf(
        value: OAuthTokenValue,
        client: OAuthClientId,
    ): Connection? {
        val token =
            tokens
                .findByHash(value.hash(), value.kind)
                ?.takeIf { it.isLive(clock.instant()) } ?: return null
        return connections
            .findAcrossAccounts(token.connection)
            ?.takeIf { it.client == client && !it.isEnded }
    }
}
