package pt.canja.api.cellar.internal.core.application.service

import org.springframework.stereotype.Service
import pt.canja.api.account.AccountApi
import pt.canja.api.shared.Module

@Service
class SellerReader(
    private val accounts: AccountApi,
) {
    fun resolve(address: String): Seller? {
        val account = accounts.byAddress(address) ?: return null
        val details = accounts.get(account)
        return if (Module.CELLAR in details.products) Seller(account, details) else null
    }
}
