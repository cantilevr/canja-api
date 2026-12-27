package pt.canja.api.identity.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.ConnectionStore
import pt.canja.api.identity.internal.core.application.service.OAuthClientReader
import pt.canja.api.identity.internal.core.application.service.OAuthTokenReader
import pt.canja.api.identity.internal.core.domain.ConnectionEndReason
import pt.canja.api.identity.internal.core.domain.OAuthTokenValue
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class RevokeToken(
    private val clients: OAuthClientReader,
    private val reader: OAuthTokenReader,
    private val connections: ConnectionStore,
) : CommandUseCase<RevokeToken.Command, Unit> {
    override val permission = IdentityPermissions.OAUTH_TOKENS_REVOKE

    override fun execute(input: Command) {
        val token = input.token ?: return
        val client = clients.byClientId(input.clientId) ?: return
        val connection = reader.liveConnectionOf(token, client.id) ?: return
        connections.end(connection.account, connection.id, ConnectionEndReason.REVOKED)
    }

    data class Command(
        val token: OAuthTokenValue?,
        val clientId: String,
    ) : PlatformCommand<Unit>
}
