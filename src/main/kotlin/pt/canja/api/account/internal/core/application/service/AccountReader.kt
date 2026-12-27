package pt.canja.api.account.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.account.AccountAddress
import pt.canja.api.account.internal.core.application.port.AccountRepository
import pt.canja.api.account.internal.core.domain.Account
import pt.canja.api.account.internal.core.domain.PublicAddress
import pt.canja.api.account.internal.core.domain.error.AccountErrors
import pt.canja.api.identity.IdentityApi
import pt.canja.api.platform.command.EveryAccount
import pt.canja.api.platform.command.InAccount
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.platform.error.NotFound
import pt.canja.api.platform.web.Page
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Email
import pt.canja.api.shared.Module
import pt.canja.api.shared.PersonId

@Service
class AccountReader(
    private val accounts: AccountRepository,
    private val identity: IdentityApi,
) {
    @Transactional(readOnly = true)
    fun get(
        @InAccount id: AccountId,
    ): Account = accounts.find(id) ?: throw NotFound(AccountErrors.ACCOUNT_NOT_FOUND)

    @Transactional(readOnly = true)
    fun find(
        @InAccount id: AccountId,
    ): Account? = accounts.find(id)

    @Transactional(readOnly = true)
    @EveryAccount
    fun openIds(): List<AccountId> = accounts.ids()

    @Transactional(readOnly = true)
    @EveryAccount
    fun page(request: PageRequest): Page<Account> =
        accounts.page(request).let { page ->
            if (request.count) page.copy(total = accounts.count()) else page
        }

    @Transactional(readOnly = true)
    @OutsideAccount
    fun ownersOf(accounts: Collection<AccountId>): Map<AccountId, List<Email>> =
        identity.ownersOf(accounts)

    @Transactional(readOnly = true)
    @OutsideAccount
    fun accountOwnedBy(email: Email): AccountId? = identity.accountOwnedBy(email)

    @Transactional(readOnly = true)
    @OutsideAccount
    fun idsOf(person: PersonId): List<AccountId> = identity.accountsOf(person)

    @Transactional(readOnly = true)
    @OutsideAccount
    fun byAddress(address: PublicAddress): AccountId? = accounts.findByAddress(address)

    @Transactional(readOnly = true)
    @EveryAccount
    fun addressesWith(
        product: Module,
        request: PageRequest,
    ): Page<AccountAddress> = accounts.addressesWith(product, request)
}
