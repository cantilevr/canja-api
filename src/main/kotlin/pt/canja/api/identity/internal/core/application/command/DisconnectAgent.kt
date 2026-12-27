package pt.canja.api.identity.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.ConnectionStore
import pt.canja.api.identity.internal.core.domain.ConnectionEndReason
import pt.canja.api.identity.internal.core.domain.error.IdentityErrors
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.error.NotFound
import pt.canja.api.platform.security.ConnectionId
import pt.canja.api.shared.AccountId
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class DisconnectAgent(
    private val connections: ConnectionStore,
) : CommandUseCase<DisconnectAgent.Command, Unit> {
    override val permission = IdentityPermissions.AGENTS_DISCONNECT

    override fun execute(input: Command) {
        if (!connections.end(input.account, input.connection, ConnectionEndReason.DISCONNECTED)) {
            throw NotFound(IdentityErrors.AGENT_NOT_FOUND)
        }
    }

    data class Command(
        override val account: AccountId,
        val connection: ConnectionId,
    ) : PlatformCommand<Unit>,
        ForAccount
}
