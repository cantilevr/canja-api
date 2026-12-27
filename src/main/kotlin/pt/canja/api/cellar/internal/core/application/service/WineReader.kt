package pt.canja.api.cellar.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.account.AccountApi
import pt.canja.api.cellar.internal.core.application.port.SellerRepository
import pt.canja.api.cellar.internal.core.application.port.SuggestionField
import pt.canja.api.cellar.internal.core.application.port.WineFilters
import pt.canja.api.cellar.internal.core.application.port.WineQuery
import pt.canja.api.cellar.internal.core.application.port.WineRepository
import pt.canja.api.cellar.internal.core.domain.WineStatus
import pt.canja.api.cellar.internal.core.domain.error.CellarErrors
import pt.canja.api.listing.ListingApi
import pt.canja.api.platform.command.EveryAccount
import pt.canja.api.platform.command.InAccount
import pt.canja.api.platform.error.NotFound
import pt.canja.api.platform.files.FileKey
import pt.canja.api.platform.web.Page
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Language
import pt.canja.api.shared.Languages
import pt.canja.api.shared.ListingId

@Service
class WineReader(
    private val wines: WineRepository,
    private val sellers: SellerRepository,
    private val listings: ListingApi,
    private val accounts: AccountApi,
) {
    @Transactional(readOnly = true)
    fun get(
        @InAccount account: AccountId,
        id: ListingId,
    ): WineRecord {
        val wine = wines.find(account, id) ?: throw NotFound(CellarErrors.WINE_NOT_FOUND)
        return WineRecord(wine, listings.get(account, id), accounts.get(account).languages)
    }

    @Transactional(readOnly = true)
    fun published(
        @InAccount account: AccountId,
        id: ListingId,
    ): WineRecord {
        val wine =
            wines.find(account, id)?.takeIf { it.status == WineStatus.PUBLISHED }
                ?: throw NotFound(CellarErrors.WINE_NOT_FOUND)
        return WineRecord(wine, listings.get(account, id), accounts.get(account).languages)
    }

    @Transactional(readOnly = true)
    fun page(
        @InAccount account: AccountId,
        request: PageRequest,
        query: WineQuery,
    ): Page<WineRecord> {
        val page = wines.page(account, request, query)
        val total = if (request.count) wines.count(account, query) else null
        val listings = listings.getAll(account, page.items.map { it.listing })
        val languages = accounts.get(account).languages
        val records =
            page.items.zip(listings) { wine, listing -> WineRecord(wine, listing, languages) }
        return Page(records, page.next, total)
    }

    @Transactional(readOnly = true)
    fun suggest(
        @InAccount account: AccountId,
        field: SuggestionField,
        prefix: String,
    ): List<String> = wines.suggest(account, field, prefix)

    @Transactional(readOnly = true)
    fun filters(
        @InAccount account: AccountId,
    ): WineFilters = wines.filters(account)

    @Transactional(readOnly = true)
    fun countNamedOnlyIn(
        @InAccount account: AccountId,
        language: Language,
    ): Long =
        wines.countPublished(account, listings.nameOnlyIn(account, Languages.of(listOf(language))))

    @Transactional(readOnly = true)
    fun filesInUse(
        @InAccount account: AccountId,
    ): Set<FileKey> = wines.sheetKeys(account)

    @Transactional(readOnly = true)
    @EveryAccount
    fun withPublished(accounts: Set<AccountId>): Set<AccountId> = sellers.withPublished(accounts)
}
