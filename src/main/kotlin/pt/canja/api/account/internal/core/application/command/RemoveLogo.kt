package pt.canja.api.account.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.account.internal.core.application.permission.AccountPermissions
import pt.canja.api.account.internal.core.application.service.AccountAccess
import pt.canja.api.account.internal.core.application.service.AccountStore
import pt.canja.api.account.internal.core.application.view.AccountView
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.shared.AccountId
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class RemoveLogo(
    private val store: AccountStore,
    private val access: AccountAccess,
) : CommandUseCase<RemoveLogo.Command, AccountView> {
    override val permission = AccountPermissions.LOGO_REMOVE

    override fun execute(input: Command): AccountView {
        val account = store.removeLogo(input.account, input.version)
        return AccountView.from(
            account,
            null,
            access.permissionsOf(CurrentCall.get().actor, account),
        )
    }

    data class Command(
        override val account: AccountId,
        val version: Long,
    ) : PlatformCommand<AccountView>,
        ForAccount
}
