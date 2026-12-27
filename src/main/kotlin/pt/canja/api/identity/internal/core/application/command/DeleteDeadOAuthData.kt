package pt.canja.api.identity.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.AuthorizationStore
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class DeleteDeadOAuthData(
    private val store: AuthorizationStore,
) : CommandUseCase<DeleteDeadOAuthData.Command, Int> {
    override val permission = IdentityPermissions.OAUTH_DATA_DELETE_DEAD

    override fun execute(input: Command) = store.deleteDead()

    data object Command : PlatformCommand<Int>
}
