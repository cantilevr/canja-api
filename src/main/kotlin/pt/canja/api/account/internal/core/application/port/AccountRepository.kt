package pt.canja.api.account.internal.core.application.port

import pt.canja.api.account.AccountAddress
import pt.canja.api.account.internal.core.domain.Account
import pt.canja.api.account.internal.core.domain.PublicAddress
import pt.canja.api.platform.web.Page
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Module
import java.time.Instant

interface AccountRepository {
    fun find(id: AccountId): Account?

    fun lock(id: AccountId): Account?

    fun ids(): List<AccountId>

    fun page(request: PageRequest): Page<Account>

    fun count(): Long

    fun findByAddress(address: PublicAddress): AccountId?

    fun addressesWith(
        product: Module,
        request: PageRequest,
    ): Page<AccountAddress>

    fun insert(account: Account)

    fun update(
        account: Account,
        now: Instant,
    ): Boolean
}
