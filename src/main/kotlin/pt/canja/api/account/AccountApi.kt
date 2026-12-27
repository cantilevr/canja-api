package pt.canja.api.account

import pt.canja.api.platform.web.Page
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Module

interface AccountApi {
    fun get(accountId: AccountId): AccountSummary

    fun byAddress(address: String): AccountId?

    fun addressesWith(
        product: Module,
        page: PageRequest,
    ): Page<AccountAddress>
}
