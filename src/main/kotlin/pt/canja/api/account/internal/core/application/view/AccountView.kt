package pt.canja.api.account.internal.core.application.view

import pt.canja.api.account.internal.core.domain.Account
import pt.canja.api.platform.security.Permission
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Languages
import pt.canja.api.shared.Module

data class AccountView(
    val id: AccountId,
    val name: String,
    val logoUrl: String?,
    val whatsapp: String?,
    val products: Set<Module>,
    val address: String?,
    val languages: Languages,
    val permissions: Set<Permission>,
    val version: Long,
) {
    companion object {
        fun from(
            account: Account,
            logoUrl: String?,
            permissions: Set<Permission>,
        ) = AccountView(
            account.id,
            account.name.value,
            logoUrl,
            account.whatsapp?.international,
            account.products,
            account.address?.value,
            account.languages,
            permissions,
            account.version,
        )
    }
}
