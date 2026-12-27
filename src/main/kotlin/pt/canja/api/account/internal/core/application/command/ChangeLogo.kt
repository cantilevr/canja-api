package pt.canja.api.account.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.account.internal.core.application.permission.AccountPermissions
import pt.canja.api.account.internal.core.application.service.AccountAccess
import pt.canja.api.account.internal.core.application.service.AccountStore
import pt.canja.api.account.internal.core.application.service.LogoFiles
import pt.canja.api.account.internal.core.application.view.AccountView
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.files.FileKey
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.shared.AccountId
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class ChangeLogo(
    private val store: AccountStore,
    private val logos: LogoFiles,
    private val access: AccountAccess,
) : CommandUseCase<ChangeLogo.Command, AccountView> {
    override val permission = AccountPermissions.LOGO_CHANGE

    override fun execute(input: Command): AccountView {
        val logo = logos.accept(input.account, input.pendingKey)
        val account = store.changeLogo(input.account, input.version, logo)
        return AccountView.from(
            account,
            account.logo?.let { logos.publicUrl(it).toString() },
            access.permissionsOf(CurrentCall.get().actor, account),
        )
    }

    data class Command(
        override val account: AccountId,
        val version: Long,
        val pendingKey: FileKey,
    ) : PlatformCommand<AccountView>,
        ForAccount
}
