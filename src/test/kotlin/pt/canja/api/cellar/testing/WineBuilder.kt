package pt.canja.api.cellar.testing

import org.springframework.boot.test.context.TestComponent
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.account.AccountApi
import pt.canja.api.cellar.internal.core.application.port.SuggestionField
import pt.canja.api.cellar.internal.core.application.port.WineFilters
import pt.canja.api.cellar.internal.core.application.port.WineQuery
import pt.canja.api.cellar.internal.core.application.port.WineRepository
import pt.canja.api.cellar.internal.core.application.service.WineRecord
import pt.canja.api.cellar.internal.core.domain.Alcohol
import pt.canja.api.cellar.internal.core.domain.Grape
import pt.canja.api.cellar.internal.core.domain.Grapes
import pt.canja.api.cellar.internal.core.domain.Producer
import pt.canja.api.cellar.internal.core.domain.Region
import pt.canja.api.cellar.internal.core.domain.Vintage
import pt.canja.api.cellar.internal.core.domain.Wine
import pt.canja.api.cellar.internal.core.domain.WineFacts
import pt.canja.api.cellar.internal.core.domain.WineStatus
import pt.canja.api.listing.ListingApi
import pt.canja.api.listing.ListingRules
import pt.canja.api.listing.NewListing
import pt.canja.api.listing.NewOffer
import pt.canja.api.listing.Quantity
import pt.canja.api.listing.QuantityUnit
import pt.canja.api.listing.TranslatedText
import pt.canja.api.platform.command.InAccount
import pt.canja.api.platform.files.FileKey
import pt.canja.api.platform.testing.fixtures.module.FixtureCommand
import pt.canja.api.platform.web.Page
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Language
import pt.canja.api.shared.ListingId
import pt.canja.api.shared.Money
import java.time.Clock

@TestComponent
class WineBuilder(
    private val wines: WineRepository,
    private val listings: ListingApi,
    private val accounts: AccountApi,
    private val command: FixtureCommand,
    private val clock: Clock,
) {
    @Transactional
    @Suppress("LongParameterList")
    fun aWine(
        @InAccount account: AccountId,
        facts: WineFacts = WineFacts(),
        name: TranslatedText? = null,
        notes: TranslatedText? = null,
        offers: List<NewOffer> = emptyList(),
        status: WineStatus = WineStatus.DRAFT,
        photo: FileKey? = null,
        sheet: FileKey? = null,
    ): WineRecord {
        command.logUnlessRunning(account)
        val languages = accounts.get(account).languages
        val created = listings.create(account, NewListing(name, notes, offers), languages)
        val listing =
            photo?.let { listings.changePhoto(account, created.id, it).listing } ?: created
        val wine = Wine(listing.id, account, facts, sheet, status, clock.instant(), version = 0)
        wines.insert(wine)
        return WineRecord(wine, listing, languages)
    }

    @Transactional
    @Suppress("LongParameterList")
    fun aPublishedWine(
        @InAccount account: AccountId,
        facts: WineFacts =
            WineFacts(
                Producer.of("Luis Pato"),
                Region.of("Bairrada"),
                grapes("Baga"),
                alcohol = Alcohol.of(135),
            ),
        name: TranslatedText? = aText(Language.PT to "Vinhas Velhas"),
        notes: TranslatedText? = null,
        offers: List<NewOffer> = listOf(anOffer()),
        sheet: FileKey? = null,
    ): WineRecord = aWine(account, facts, name, notes, offers, WineStatus.PUBLISHED, sheet = sheet)

    @Transactional
    fun update(
        @InAccount account: AccountId,
        wine: Wine,
    ): Wine? {
        command.logUnlessRunning(account)
        return wines.update(wine)
    }

    @Transactional
    fun delete(
        @InAccount account: AccountId,
        id: ListingId,
        version: Long,
    ): Boolean {
        command.logUnlessRunning(account)
        return wines.delete(account, id, version)
    }

    @Transactional
    fun removeListing(
        @InAccount account: AccountId,
        id: ListingId,
    ) {
        command.logUnlessRunning(account)
        listings.remove(account, id)
    }

    @Transactional(readOnly = true)
    fun load(
        @InAccount account: AccountId,
        id: ListingId,
    ): Wine? = wines.find(account, id)

    @Transactional(readOnly = true)
    @Suppress("UnusedParameter")
    fun pageAndCount(
        @InAccount inAccount: AccountId,
        given: AccountId,
        query: WineQuery = WineQuery(),
    ): Pair<Page<Wine>, Long> =
        wines.page(given, PageRequest(null, PageRequest.MAX_LIMIT, count = true), query) to
            wines.count(given, query)

    @Transactional(readOnly = true)
    @Suppress("UnusedParameter")
    fun suggest(
        @InAccount inAccount: AccountId,
        given: AccountId,
        field: SuggestionField,
        prefix: String,
    ): List<String> = wines.suggest(given, field, prefix)

    @Transactional(readOnly = true)
    @Suppress("UnusedParameter")
    fun filters(
        @InAccount inAccount: AccountId,
        given: AccountId,
    ): WineFilters = wines.filters(given)

    @Transactional(readOnly = true)
    @Suppress("UnusedParameter")
    fun countPublished(
        @InAccount inAccount: AccountId,
        given: AccountId,
        ids: List<ListingId>,
    ): Long = wines.countPublished(given, ids)

    @Transactional(readOnly = true)
    @Suppress("UnusedParameter")
    fun findSame(
        @InAccount inAccount: AccountId,
        given: AccountId,
        producer: Producer,
        vintage: Vintage?,
        except: ListingId? = null,
    ): List<ListingId> = wines.findSame(given, producer, vintage, except)

    @Transactional(readOnly = true)
    fun producersAlike(
        @InAccount account: AccountId,
        producer: Producer,
        others: List<Producer>,
    ): List<Int> = wines.producersAlike(account, producer, others)

    @Transactional(readOnly = true)
    fun grapesAlike(
        @InAccount account: AccountId,
        grapes: Grapes,
    ): Boolean = wines.grapesAlike(account, grapes)

    fun grapes(vararg names: String): Grapes = Grapes.of(names.map(Grape::of))

    fun grapesUnchecked(vararg names: String): Grapes =
        Grapes::class.java
            .getDeclaredMethod("box-impl", List::class.java)
            .invoke(null, names.map(Grape::of)) as Grapes

    fun aText(vararg values: Pair<Language, String>): TranslatedText =
        checkNotNull(
            TranslatedText.of(
                mapOf(*values),
                max = ListingRules.NAME_MAX,
                tooLong = "test.too_long",
            ),
        )

    fun anOffer(
        volumeMl: Int = 750,
        units: Int = 1,
        cents: Long = 1250,
    ): NewOffer = NewOffer(Quantity.of(volumeMl, QuantityUnit.ML), units, Money.euros(cents))
}
