package pt.canja.api.account.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.account.internal.core.application.permission.AccountPermissions
import pt.canja.api.account.internal.core.application.service.AccountAccess
import pt.canja.api.account.internal.core.application.service.AccountStore
import pt.canja.api.account.internal.core.application.service.LogoFiles
import pt.canja.api.account.internal.core.application.view.AccountView
import pt.canja.api.account.internal.core.domain.PublicAddress
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.shared.AccountId
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class ClaimAddress(
    private val store: AccountStore,
    private val logos: LogoFiles,
    private val access: AccountAccess,
) : CommandUseCase<ClaimAddress.Command, AccountView> {
    override val permission = AccountPermissions.ADDRESS_CLAIM

    override fun execute(input: Command): AccountView {
        val account = store.claimAddress(input.account, input.address)
        return AccountView.from(
            account,
            account.logo?.let { logos.publicUrl(it).toString() },
            access.permissionsOf(CurrentCall.get().actor, account),
        )
    }

    data class Command(
        override val account: AccountId,
        val address: PublicAddress,
    ) : PlatformCommand<AccountView>,
        ForAccount
}
