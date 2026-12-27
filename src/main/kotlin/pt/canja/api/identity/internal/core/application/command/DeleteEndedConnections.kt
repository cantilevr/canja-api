package pt.canja.api.identity.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.ConnectionStore
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.shared.AccountId
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class DeleteEndedConnections(
    private val store: ConnectionStore,
) : CommandUseCase<DeleteEndedConnections.Command, Int> {
    override val permission = IdentityPermissions.CONNECTIONS_DELETE_ENDED

    override fun execute(input: Command) = store.deleteInactive(input.account)

    data class Command(
        override val account: AccountId,
    ) : PlatformCommand<Int>,
        ForAccount
}
