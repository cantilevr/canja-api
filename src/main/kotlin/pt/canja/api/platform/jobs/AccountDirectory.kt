package pt.canja.api.platform.jobs

import pt.canja.api.shared.AccountId

interface AccountDirectory {
    fun openAccounts(): List<AccountId>
}
