package pt.canja.api.account

import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Languages
import pt.canja.api.shared.Module

data class AccountSummary(
    val id: AccountId,
    val name: String,
    val logoUrl: String?,
    val whatsapp: String?,
    val products: Set<Module>,
    val languages: Languages,
)
