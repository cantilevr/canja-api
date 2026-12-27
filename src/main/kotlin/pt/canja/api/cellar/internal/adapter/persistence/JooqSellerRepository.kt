package pt.canja.api.cellar.internal.adapter.persistence

import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import pt.canja.api.cellar.internal.adapter.persistence.jooq.tables.references.WINE
import pt.canja.api.cellar.internal.core.application.port.SellerRepository
import pt.canja.api.cellar.internal.core.domain.WineStatus
import pt.canja.api.shared.AccountId

@Repository
class JooqSellerRepository(
    private val db: DSLContext,
) : SellerRepository {
    override fun withPublished(accounts: Set<AccountId>): Set<AccountId> =
        db
            .selectDistinct(WINE.ACCOUNT_ID)
            .from(WINE)
            .where(WINE.ACCOUNT_ID.`in`(accounts.map { it.value }))
            .and(WINE.STATUS.eq(WineStatus.PUBLISHED.name))
            .fetchSet { (account) -> AccountId(checkNotNull(account)) }
}
