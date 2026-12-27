package pt.canja.api.identity.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.AuthorizationStore
import pt.canja.api.identity.internal.core.application.service.OAuthIssuer
import pt.canja.api.identity.internal.core.domain.AuthorizationId
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class DenyAuthorization(
    private val store: AuthorizationStore,
    private val issuer: OAuthIssuer,
) : CommandUseCase<DenyAuthorization.Command, String> {
    override val permission = IdentityPermissions.AUTHORIZATIONS_DENY

    override fun execute(input: Command): String {
        val request = store.deny(input.authorization).request
        return request.redirectUri.withError(ACCESS_DENIED, request.state, issuer.issuer)
    }

    data class Command(
        val authorization: AuthorizationId,
    ) : PlatformCommand<String>

    companion object {
        private const val ACCESS_DENIED = "access_denied"
    }
}
