package pt.canja.api.account.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.account.internal.core.application.permission.AccountPermissions
import pt.canja.api.account.internal.core.application.service.AccountAccess
import pt.canja.api.account.internal.core.application.service.AccountReader
import pt.canja.api.account.internal.core.application.service.LogoFiles
import pt.canja.api.account.internal.core.application.view.AccountView
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.shared.AccountId
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class GetAccount(
    private val reader: AccountReader,
    private val logos: LogoFiles,
    private val access: AccountAccess,
) : QueryUseCase<GetAccount.Query, AccountView> {
    override val permission = AccountPermissions.ACCOUNTS_VIEW

    override fun execute(input: Query): AccountView {
        val account = reader.get(input.account)
        return AccountView.from(
            account,
            account.logo?.let { logos.publicUrl(it).toString() },
            access.permissionsOf(CurrentCall.get().actor, account),
        )
    }

    data class Query(
        override val account: AccountId,
    ) : PlatformQuery<AccountView>,
        ForAccount
}
