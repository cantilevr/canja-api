package pt.canja.api.cellar.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.service.WineStore
import pt.canja.api.cellar.internal.core.application.view.WineView
import pt.canja.api.cellar.internal.core.domain.WineFacts
import pt.canja.api.listing.NewListing
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.error.Invalid
import pt.canja.api.platform.files.FileIntake
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.ListingId
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class ChangeWine(
    private val store: WineStore,
    private val intake: FileIntake,
) : CommandUseCase<ChangeWine.Command, WineView> {
    override val permission = CellarPermissions.WINES_CHANGE

    override fun execute(input: Command): WineView {
        val record =
            try {
                store.change(input.account, input.wine, input.version, input.facts, input.listing)
            } catch (invalid: Invalid) {
                throw ListingFields.onRequest(invalid)
            }
        return WineView.from(
            record,
            sheetUrl = record.wine.sheet?.let { intake.publicUrl(it).toString() },
        )
    }

    data class Command(
        override val account: AccountId,
        val wine: ListingId,
        val version: Long,
        val facts: WineFacts,
        val listing: NewListing,
    ) : PlatformCommand<WineView>,
        ForAccount
}
