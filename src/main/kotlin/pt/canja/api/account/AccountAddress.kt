package pt.canja.api.account

import pt.canja.api.shared.AccountId

data class AccountAddress(
    val account: AccountId,
    val address: String,
)
