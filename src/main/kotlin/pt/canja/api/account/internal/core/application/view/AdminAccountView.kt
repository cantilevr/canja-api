package pt.canja.api.account.internal.core.application.view

import pt.canja.api.account.internal.core.domain.Account
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Email
import pt.canja.api.shared.Module
import java.time.Instant

data class AdminAccountView(
    val id: AccountId,
    val name: String,
    val owners: List<Email>,
    val products: Set<Module>,
    val openedAt: Instant,
) {
    companion object {
        fun from(
            account: Account,
            owners: List<Email>,
        ) = AdminAccountView(
            account.id,
            account.name.value,
            owners,
            account.products,
            account.openedAt,
        )
    }
}
