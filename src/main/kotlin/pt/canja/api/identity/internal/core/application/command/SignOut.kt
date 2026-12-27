package pt.canja.api.identity.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.SessionStore
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.security.SessionId
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class SignOut(
    private val store: SessionStore,
) : CommandUseCase<SignOut.Command, Unit> {
    override val permission = IdentityPermissions.SESSIONS_END

    override fun execute(input: Command) = store.signOut(input.session)

    data class Command(
        val session: SessionId,
    ) : PlatformCommand<Unit>
}
