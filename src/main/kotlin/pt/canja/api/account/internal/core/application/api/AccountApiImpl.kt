package pt.canja.api.account.internal.core.application.api

import org.springframework.stereotype.Component
import pt.canja.api.account.AccountAddress
import pt.canja.api.account.AccountApi
import pt.canja.api.account.AccountSummary
import pt.canja.api.account.internal.core.application.service.AccountReader
import pt.canja.api.account.internal.core.application.service.LogoFiles
import pt.canja.api.account.internal.core.domain.PublicAddress
import pt.canja.api.platform.jobs.AccountDirectory
import pt.canja.api.platform.security.ProductGate
import pt.canja.api.platform.web.Page
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Module

@Component
class AccountApiImpl(
    private val reader: AccountReader,
    private val logos: LogoFiles,
) : AccountApi,
    ProductGate,
    AccountDirectory {
    override fun get(accountId: AccountId): AccountSummary =
        reader.get(accountId).let { account ->
            AccountSummary(
                account.id,
                account.name.value,
                account.logo?.let { logos.publicUrl(it).toString() },
                account.whatsapp?.international,
                account.products,
                account.languages,
            )
        }

    override fun byAddress(address: String): AccountId? =
        PublicAddress.parse(address)?.let(reader::byAddress)

    override fun addressesWith(
        product: Module,
        page: PageRequest,
    ): Page<AccountAddress> = reader.addressesWith(product, page)

    override fun hasProduct(
        account: AccountId,
        product: Module,
    ): Boolean = reader.find(account)?.products?.contains(product) == true

    override fun openAccounts(): List<AccountId> = reader.openIds()
}
