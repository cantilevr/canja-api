package pt.canja.api.account.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.account.internal.core.application.permission.AccountPermissions
import pt.canja.api.account.internal.core.application.service.AccountAccess
import pt.canja.api.account.internal.core.application.service.AccountStore
import pt.canja.api.account.internal.core.application.service.LogoFiles
import pt.canja.api.account.internal.core.application.view.AccountView
import pt.canja.api.account.internal.core.domain.AccountName
import pt.canja.api.account.internal.core.domain.PhoneNumber
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.platform.web.Change
import pt.canja.api.shared.AccountId
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class ChangeAccountDetails(
    private val store: AccountStore,
    private val logos: LogoFiles,
    private val access: AccountAccess,
) : CommandUseCase<ChangeAccountDetails.Command, AccountView> {
    override val permission = AccountPermissions.DETAILS_CHANGE

    override fun execute(input: Command): AccountView {
        val account = store.changeDetails(input.account, input.version, input.name, input.whatsapp)
        return AccountView.from(
            account,
            account.logo?.let { logos.publicUrl(it).toString() },
            access.permissionsOf(CurrentCall.get().actor, account),
        )
    }

    data class Command(
        override val account: AccountId,
        val version: Long,
        val name: Change<AccountName>,
        val whatsapp: Change<PhoneNumber?>,
    ) : PlatformCommand<AccountView>,
        ForAccount
}
