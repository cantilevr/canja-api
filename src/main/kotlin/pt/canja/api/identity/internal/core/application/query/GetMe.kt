package pt.canja.api.identity.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.PersonReader
import pt.canja.api.identity.internal.core.application.view.MeView
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.shared.PersonId
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class GetMe(
    private val reader: PersonReader,
) : QueryUseCase<GetMe.Query, MeView> {
    override val permission = IdentityPermissions.ME_VIEW

    override fun execute(input: Query) = MeView.from(reader.get(input.person))

    data class Query(
        val person: PersonId,
    ) : PlatformQuery<MeView>
}
