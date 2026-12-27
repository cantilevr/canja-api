package pt.canja.api.cellar.internal.core.application.view

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import pt.canja.api.cellar.internal.core.application.service.WineRecord
import pt.canja.api.cellar.internal.core.domain.Alcohol
import pt.canja.api.cellar.internal.core.domain.Producer
import pt.canja.api.cellar.internal.core.domain.Wine
import pt.canja.api.cellar.internal.core.domain.WineFacts
import pt.canja.api.listing.ListingDetails
import pt.canja.api.listing.ListingOffer
import pt.canja.api.listing.Quantity
import pt.canja.api.listing.QuantityUnit
import pt.canja.api.listing.TranslatedText
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Language
import pt.canja.api.shared.Language.EN
import pt.canja.api.shared.Language.PT
import pt.canja.api.shared.Languages
import pt.canja.api.shared.ListingId
import pt.canja.api.shared.Money
import java.time.Instant
import java.util.UUID

class WineViewTest {
    @Nested
    inner class Missing {
        @Test
        fun `a name only in a language the account doesn't have is missing`() {
            // given
            val record =
                aCompleteWine(name = EN to "Old Vines", languages = Languages.of(listOf(PT)))

            // when
            val view = WineView.from(record, sheetUrl = null)

            // then
            view.missing shouldContainExactly listOf("name")
        }

        @Test
        fun `a name in one of the account's languages is not missing`() {
            // given
            val record =
                aCompleteWine(name = EN to "Old Vines", languages = Languages.of(listOf(PT, EN)))

            // when
            val view = WineView.from(record, sheetUrl = null)

            // then
            view.missing.shouldBeEmpty()
        }
    }

    private fun aCompleteWine(
        name: Pair<Language, String>,
        languages: Languages,
    ): WineRecord {
        val id = ListingId(UUID.randomUUID())
        val facts = WineFacts(producer = Producer.of("Luis Pato"), alcohol = Alcohol.of(135))
        val wine = Wine.add(id, AccountId(UUID.randomUUID()), facts, Instant.EPOCH)
        val offer =
            ListingOffer(Quantity.of(750, QuantityUnit.ML), 1, Money.euros(1250))
        val text = TranslatedText.of(mapOf(name), max = 120, tooLong = "test.too_long")
        return WineRecord(wine, ListingDetails(id, text, null, null, listOf(offer)), languages)
    }
}
