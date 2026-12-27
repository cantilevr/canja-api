package pt.canja.api.identity.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.LinkStore
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class DeleteDeadLinks(
    private val store: LinkStore,
) : CommandUseCase<DeleteDeadLinks.Command, Int> {
    override val permission = IdentityPermissions.LINKS_DELETE_DEAD

    override fun execute(input: Command) = store.deleteDead()

    data object Command : PlatformCommand<Int>
}
