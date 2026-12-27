package pt.canja.api.cellar.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.port.WineQuery
import pt.canja.api.cellar.internal.core.application.service.WineReader
import pt.canja.api.cellar.internal.core.application.view.WineView
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.platform.files.FileIntake
import pt.canja.api.platform.web.Page
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.shared.AccountId
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class ListWines(
    private val reader: WineReader,
    private val intake: FileIntake,
) : QueryUseCase<ListWines.Query, Page<WineView>> {
    override val permission = CellarPermissions.WINES_LIST

    override fun execute(input: Query): Page<WineView> {
        val page = reader.page(input.account, input.page, input.wines)
        return Page(
            page.items.map { record ->
                WineView.from(
                    record,
                    sheetUrl = record.wine.sheet?.let { intake.publicUrl(it).toString() },
                )
            },
            page.next,
            page.total,
        )
    }

    data class Query(
        override val account: AccountId,
        val page: PageRequest,
        val wines: WineQuery,
    ) : PlatformQuery<Page<WineView>>,
        ForAccount
}
