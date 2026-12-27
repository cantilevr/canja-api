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
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class AddWine(
    private val store: WineStore,
    private val intake: FileIntake,
) : CommandUseCase<AddWine.Command, WineView> {
    override val permission = CellarPermissions.WINES_ADD

    override fun execute(input: Command): WineView {
        val record =
            try {
                store.add(input.account, input.facts, input.listing)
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
        val facts: WineFacts,
        val listing: NewListing,
    ) : PlatformCommand<WineView>,
        ForAccount
}
