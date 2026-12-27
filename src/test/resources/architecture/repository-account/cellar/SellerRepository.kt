package pt.canja.api.cellar.internal.core.application.port

import pt.canja.api.shared.AccountId

interface SellerRepository {
    fun withPublished(accounts: Set<AccountId>): Set<AccountId>

    fun all(): Set<AccountId>
}
