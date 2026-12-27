package pt.canja.api.cellar.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.account.AccountApi
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.service.WineReader
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.platform.web.Page
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.shared.Module
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class ListSellers(
    private val accounts: AccountApi,
    private val wines: WineReader,
) : QueryUseCase<ListSellers.Query, Page<String>> {
    override val permission = CellarPermissions.SELLERS_LIST

    override fun execute(input: Query): Page<String> {
        val page = accounts.addressesWith(Module.CELLAR, input.page)
        val selling = wines.withPublished(page.items.map { it.account }.toSet())
        return Page(
            page.items.filter { it.account in selling }.map { it.address },
            page.next,
            total = null,
        )
    }

    data class Query(
        val page: PageRequest,
    ) : PlatformQuery<Page<String>>
}
