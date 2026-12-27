package pt.canja.api.account.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.account.internal.core.application.permission.AccountPermissions
import pt.canja.api.account.internal.core.application.service.AccountReader
import pt.canja.api.account.internal.core.application.view.AdminAccountView
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.platform.web.Page
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class ListAccounts(
    private val reader: AccountReader,
) : QueryUseCase<ListAccounts.Query, Page<AdminAccountView>> {
    override val permission = AccountPermissions.ACCOUNTS_LIST

    override fun execute(input: Query): Page<AdminAccountView> {
        val page = reader.page(input.page)
        val owners = reader.ownersOf(page.items.map { it.id })
        return Page(
            page.items.map { AdminAccountView.from(it, owners[it.id].orEmpty()) },
            page.next,
            page.total,
        )
    }

    data class Query(
        val page: PageRequest,
    ) : PlatformQuery<Page<AdminAccountView>>
}
