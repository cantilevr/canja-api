package pt.canja.api.cellar.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.port.WineQuery
import pt.canja.api.cellar.internal.core.application.service.SellerReader
import pt.canja.api.cellar.internal.core.application.service.WineReader
import pt.canja.api.cellar.internal.core.application.view.InLanguage
import pt.canja.api.cellar.internal.core.application.view.PublicWineView
import pt.canja.api.cellar.internal.core.domain.WineStatus
import pt.canja.api.cellar.internal.core.domain.error.CellarErrors
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.platform.error.NotFound
import pt.canja.api.platform.files.FileIntake
import pt.canja.api.platform.web.Page
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.shared.Language
import pt.canja.api.shared.ListingId
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class ListSellerWines(
    private val sellers: SellerReader,
    private val wines: WineReader,
    private val intake: FileIntake,
) : QueryUseCase<ListSellerWines.Query, InLanguage<Page<PublicWineView>>> {
    override val permission = CellarPermissions.CATALOGUE_LIST

    override fun execute(input: Query): InLanguage<Page<PublicWineView>> {
        val seller = sellers.resolve(input.address) ?: throw NotFound(CellarErrors.SELLER_NOT_FOUND)
        val languages = seller.details.languages
        val language = seller.languageFor(input.accepted)
        val query =
            WineQuery(WineStatus.PUBLISHED, input.producer, input.region, input.grape, input.ids)
        val page = wines.page(seller.account, input.page, query)
        val views =
            page.items.map { record ->
                PublicWineView.from(
                    record,
                    language,
                    languages,
                    sheetUrl = record.wine.sheet?.let { intake.publicUrl(it).toString() },
                )
            }
        return InLanguage(language, Page(views, page.next, page.total))
    }

    data class Query(
        val address: String,
        val page: PageRequest,
        val producer: String?,
        val region: String?,
        val grape: String?,
        val ids: Set<ListingId>?,
        val accepted: List<Language>,
    ) : PlatformQuery<InLanguage<Page<PublicWineView>>>
}
