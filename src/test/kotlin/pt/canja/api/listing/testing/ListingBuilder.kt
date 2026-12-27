package pt.canja.api.listing.testing

import org.springframework.boot.test.context.TestComponent
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.listing.internal.core.application.port.ListingRepository
import pt.canja.api.listing.internal.core.domain.Listing
import pt.canja.api.listing.internal.core.domain.ListingContent
import pt.canja.api.listing.internal.core.domain.Offer
import pt.canja.api.listing.internal.core.domain.Quantity
import pt.canja.api.listing.internal.core.domain.QuantityUnit
import pt.canja.api.listing.internal.core.domain.TranslatedText
import pt.canja.api.listing.internal.core.domain.error.ListingErrors
import pt.canja.api.platform.command.InAccount
import pt.canja.api.platform.files.FileKey
import pt.canja.api.platform.testing.fixtures.module.FixtureCommand
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Language
import pt.canja.api.shared.Languages
import pt.canja.api.shared.ListingId
import pt.canja.api.shared.Money
import pt.canja.api.shared.OfferId
import pt.canja.api.shared.TextId
import java.time.Clock
import java.util.UUID

@TestComponent
class ListingBuilder(
    private val listings: ListingRepository,
    private val command: FixtureCommand,
    private val clock: Clock,
) {
    @Transactional
    @Suppress("LongParameterList")
    fun aListing(
        @InAccount account: AccountId,
        name: TranslatedText? = aText(Language.PT to "Vinho ${UUID.randomUUID()}"),
        description: TranslatedText? = null,
        offers: List<Offer> = listOf(anOffer()),
        languages: Languages = Languages.DEFAULT,
        photo: FileKey? = null,
    ): Listing {
        command.logUnlessRunning(account)
        val listing =
            Listing.create(
                ListingId.new(clock),
                account,
                ListingContent(name, description, offers),
                languages,
                clock.instant(),
            )
        photo?.let(listing::changePhoto)
        listings.insert(listing)
        return listing
    }

    @Transactional
    fun save(
        @InAccount account: AccountId,
        listing: Listing,
    ): Boolean {
        command.logUnlessRunning(account)
        return listings.update(listing)
    }

    @Transactional
    fun delete(
        @InAccount account: AccountId,
        listing: Listing,
    ) {
        command.logUnlessRunning(account)
        listings.delete(listing)
    }

    @Transactional(readOnly = true)
    fun load(
        @InAccount account: AccountId,
        id: ListingId,
    ): Listing? = listings.find(account, id)

    @Transactional(readOnly = true)
    fun loadAll(
        @InAccount account: AccountId,
        ids: List<ListingId>,
    ): List<Listing> = listings.findAll(account, ids)

    fun aText(vararg values: Pair<Language, String>): TranslatedText =
        checkNotNull(
            TranslatedText.of(
                TextId.new(clock),
                mapOf(*values),
                Listing.NAME_MAX,
                ListingErrors.NAME_TOO_LONG,
            ),
        )

    fun anOffer(
        volumeMl: Int? = 750,
        units: Int = 1,
        cents: Long = 1250,
    ): Offer =
        Offer.of(
            OfferId.new(clock),
            volumeMl?.let { Quantity.of(it, QuantityUnit.ML) },
            units,
            Money.euros(cents),
        )
}
