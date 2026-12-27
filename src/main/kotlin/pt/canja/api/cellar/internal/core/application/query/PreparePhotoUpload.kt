package pt.canja.api.cellar.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.service.FileRefusals
import pt.canja.api.listing.ListingApi
import pt.canja.api.listing.ListingCodes
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.platform.files.FileIntake
import pt.canja.api.platform.files.Upload
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.ListingId
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class PreparePhotoUpload(
    private val intake: FileIntake,
    private val listings: ListingApi,
) : QueryUseCase<PreparePhotoUpload.Query, Upload> {
    override val permission = CellarPermissions.PHOTOS_UPLOAD

    override fun execute(input: Query): Upload =
        FileRefusals.onField({ if (it == ListingCodes.PHOTO_WRONG_TYPE) CONTENT_TYPE else SIZE }) {
            intake.prepareUpload(input.account, listings.photoRules, input.contentType, input.size)
        }

    data class Query(
        override val account: AccountId,
        val wine: ListingId,
        val contentType: String,
        val size: Long,
    ) : PlatformQuery<Upload>,
        ForAccount

    private companion object {
        const val CONTENT_TYPE = "contentType"
        const val SIZE = "size"
    }
}
