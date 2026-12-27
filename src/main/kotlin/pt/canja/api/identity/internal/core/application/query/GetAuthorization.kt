package pt.canja.api.identity.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.AuthorizationReader
import pt.canja.api.identity.internal.core.application.view.AuthorizationView
import pt.canja.api.identity.internal.core.domain.AuthorizationId
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class GetAuthorization(
    private val reader: AuthorizationReader,
) : QueryUseCase<GetAuthorization.Query, AuthorizationView> {
    override val permission = IdentityPermissions.AUTHORIZATIONS_VIEW

    override fun execute(input: Query) = reader.get(input.authorization)

    data class Query(
        val authorization: AuthorizationId,
    ) : PlatformQuery<AuthorizationView>
}
