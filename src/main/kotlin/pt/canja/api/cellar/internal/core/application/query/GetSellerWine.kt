package pt.canja.api.cellar.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.service.SellerReader
import pt.canja.api.cellar.internal.core.application.service.WineReader
import pt.canja.api.cellar.internal.core.application.view.InLanguage
import pt.canja.api.cellar.internal.core.application.view.PublicWineView
import pt.canja.api.cellar.internal.core.domain.error.CellarErrors
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.platform.error.NotFound
import pt.canja.api.platform.files.FileIntake
import pt.canja.api.shared.Language
import pt.canja.api.shared.ListingId
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class GetSellerWine(
    private val sellers: SellerReader,
    private val wines: WineReader,
    private val intake: FileIntake,
) : QueryUseCase<GetSellerWine.Query, InLanguage<PublicWineView>> {
    override val permission = CellarPermissions.CATALOGUE_VIEW

    override fun execute(input: Query): InLanguage<PublicWineView> {
        val seller = sellers.resolve(input.address) ?: throw NotFound(CellarErrors.SELLER_NOT_FOUND)
        val language = seller.languageFor(input.accepted)
        val record = wines.published(seller.account, input.wine)
        val view =
            PublicWineView.from(
                record,
                language,
                seller.details.languages,
                sheetUrl = record.wine.sheet?.let { intake.publicUrl(it).toString() },
            )
        return InLanguage(language, view)
    }

    data class Query(
        val address: String,
        val wine: ListingId,
        val accepted: List<Language>,
    ) : PlatformQuery<InLanguage<PublicWineView>>
}
