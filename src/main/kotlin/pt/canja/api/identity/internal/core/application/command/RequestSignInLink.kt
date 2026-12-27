package pt.canja.api.identity.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.PersonStore
import pt.canja.api.identity.internal.core.domain.AuthorizationId
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.shared.Email
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class RequestSignInLink(
    private val store: PersonStore,
) : CommandUseCase<RequestSignInLink.Command, Unit> {
    override val permission = IdentityPermissions.SIGN_IN_LINKS_REQUEST

    override fun execute(input: Command) = store.requestSignInLink(input.email, input.authorization)

    data class Command(
        val email: Email,
        val authorization: AuthorizationId?,
    ) : PlatformCommand<Unit>
}
