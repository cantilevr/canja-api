package pt.canja.api.account.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.account.internal.core.application.permission.AccountPermissions
import pt.canja.api.account.internal.core.application.service.LogoFiles
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.platform.files.Upload
import pt.canja.api.shared.AccountId
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class PrepareLogoUpload(
    private val logos: LogoFiles,
) : QueryUseCase<PrepareLogoUpload.Query, Upload> {
    override val permission = AccountPermissions.LOGO_UPLOAD

    override fun execute(input: Query): Upload =
        logos.prepareUpload(input.account, input.contentType, input.size)

    data class Query(
        override val account: AccountId,
        val contentType: String,
        val size: Long,
    ) : PlatformQuery<Upload>,
        ForAccount
}
