package pt.canja.api.cellar.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.service.WineReader
import pt.canja.api.cellar.internal.core.application.view.WineView
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.platform.files.FileIntake
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.ListingId
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class GetWine(
    private val reader: WineReader,
    private val intake: FileIntake,
) : QueryUseCase<GetWine.Query, WineView> {
    override val permission = CellarPermissions.WINES_VIEW

    override fun execute(input: Query): WineView {
        val record = reader.get(input.account, input.wine)
        return WineView.from(
            record,
            sheetUrl = record.wine.sheet?.let { intake.publicUrl(it).toString() },
        )
    }

    data class Query(
        override val account: AccountId,
        val wine: ListingId,
    ) : PlatformQuery<WineView>,
        ForAccount
}
