package pt.canja.api.cellar.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.service.FileRefusals
import pt.canja.api.cellar.internal.core.application.service.WineStore
import pt.canja.api.cellar.internal.core.application.view.WineView
import pt.canja.api.listing.ListingApi
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.files.FileIntake
import pt.canja.api.platform.files.FileKey
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.ListingId
import pt.canja.api.shared.Module
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class ChangePhoto(
    private val store: WineStore,
    private val intake: FileIntake,
    private val listings: ListingApi,
) : CommandUseCase<ChangePhoto.Command, WineView> {
    override val permission = CellarPermissions.PHOTOS_CHANGE

    override fun execute(input: Command): WineView {
        val key =
            FileRefusals.onField({ KEY }) {
                intake.accept(input.account, Module.LISTING, input.pendingKey, listings.photoRules)
            }
        val record = store.changePhoto(input.account, input.wine, input.version, key)
        return WineView.from(
            record,
            sheetUrl = record.wine.sheet?.let { intake.publicUrl(it).toString() },
        )
    }

    data class Command(
        override val account: AccountId,
        val wine: ListingId,
        val version: Long,
        val pendingKey: FileKey,
    ) : PlatformCommand<WineView>,
        ForAccount

    private companion object {
        const val KEY = "key"
    }
}
