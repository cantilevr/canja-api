package pt.canja.api.listing.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.listing.internal.core.application.permission.ListingPermissions
import pt.canja.api.listing.internal.core.application.service.ListingReader
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.files.FileIntake
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Module
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class SweepUnusedPhotos(
    private val reader: ListingReader,
    private val files: FileIntake,
) : CommandUseCase<SweepUnusedPhotos.Command, Unit> {
    override val permission = ListingPermissions.PHOTOS_SWEEP

    override fun execute(input: Command) {
        val inUse = reader.photosInUse(input.account)
        files.delete(files.unused(input.account, Module.LISTING, inUse))
    }

    data class Command(
        override val account: AccountId,
    ) : PlatformCommand<Unit>,
        ForAccount
}
