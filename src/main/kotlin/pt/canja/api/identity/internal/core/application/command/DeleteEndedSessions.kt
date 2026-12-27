package pt.canja.api.identity.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.SessionStore
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class DeleteEndedSessions(
    private val store: SessionStore,
) : CommandUseCase<DeleteEndedSessions.Command, Int> {
    override val permission = IdentityPermissions.SESSIONS_DELETE_ENDED

    override fun execute(input: Command) = store.deleteEnded()

    data object Command : PlatformCommand<Int>
}
