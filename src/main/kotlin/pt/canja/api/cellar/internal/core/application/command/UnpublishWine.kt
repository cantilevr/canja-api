package pt.canja.api.cellar.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.service.WineStore
import pt.canja.api.cellar.internal.core.application.view.WineView
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.files.FileIntake
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.ListingId
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class UnpublishWine(
    private val store: WineStore,
    private val intake: FileIntake,
) : CommandUseCase<UnpublishWine.Command, WineView> {
    override val permission = CellarPermissions.WINES_UNPUBLISH

    override fun execute(input: Command): WineView {
        val record = store.unpublish(input.account, input.wine, input.version)
        return WineView.from(
            record,
            sheetUrl = record.wine.sheet?.let { intake.publicUrl(it).toString() },
        )
    }

    data class Command(
        override val account: AccountId,
        val wine: ListingId,
        val version: Long,
    ) : PlatformCommand<WineView>,
        ForAccount
}
