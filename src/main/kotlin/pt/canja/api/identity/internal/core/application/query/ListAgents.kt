package pt.canja.api.identity.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.ConnectionReader
import pt.canja.api.identity.internal.core.application.view.ConnectionView
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.shared.AccountId
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class ListAgents(
    private val reader: ConnectionReader,
) : QueryUseCase<ListAgents.Query, List<ConnectionView>> {
    override val permission = IdentityPermissions.AGENTS_LIST

    override fun execute(input: Query) = reader.list(input.account)

    data class Query(
        override val account: AccountId,
    ) : PlatformQuery<List<ConnectionView>>,
        ForAccount
}
