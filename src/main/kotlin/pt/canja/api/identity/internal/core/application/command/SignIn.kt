package pt.canja.api.identity.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.SessionStore
import pt.canja.api.identity.internal.core.domain.Token
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.security.SessionId
import java.time.Instant
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class SignIn(
    private val store: SessionStore,
) : CommandUseCase<SignIn.Command, SignIn.OpenedSession> {
    override val permission = IdentityPermissions.SESSIONS_OPEN

    override fun execute(input: Command): OpenedSession {
        val opened = store.signIn(input.token, input.userAgent, input.replacing)
        return OpenedSession(opened.token, opened.expiresAt)
    }

    data class Command(
        val token: Token,
        val userAgent: String,
        val replacing: SessionId? = null,
    ) : PlatformCommand<OpenedSession>

    data class OpenedSession(
        val token: Token,
        val expiresAt: Instant,
    )
}
