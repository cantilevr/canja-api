package pt.canja.api.cellar.internal.adapter.web

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.domain.Alcohol
import pt.canja.api.cellar.internal.core.domain.Grape
import pt.canja.api.cellar.internal.core.domain.Grapes
import pt.canja.api.cellar.internal.core.domain.Producer
import pt.canja.api.cellar.internal.core.domain.Region
import pt.canja.api.cellar.internal.core.domain.Vintage
import pt.canja.api.cellar.internal.core.domain.WineFacts
import pt.canja.api.listing.ListingCodes
import pt.canja.api.listing.ListingRules
import pt.canja.api.listing.NewListing
import pt.canja.api.listing.NewOffer
import pt.canja.api.listing.Quantity
import pt.canja.api.listing.QuantityUnit
import pt.canja.api.listing.TranslatedText
import pt.canja.api.platform.error.Fields
import pt.canja.api.shared.InvalidValue
import pt.canja.api.shared.Language
import pt.canja.api.shared.SharedErrors
import java.time.Clock
import java.time.Year
import java.util.Optional

@Component
class WineForm(
    private val clock: Clock,
) {
    fun facts(
        fields: Fields,
        request: WineFormRequest,
    ): WineFacts {
        val producer = fields.optional("producer") { Producer.of(request.producer) }
        val region = fields.optional("region") { Region.of(request.region) }
        val grapes = grapes(fields, request.grapes)
        val today = Year.now(clock)
        val vintage = request.vintage?.let { fields.field("vintage") { Vintage.of(it, today) } }
        val alcohol = request.alcohol?.let { fields.field("alcohol") { Alcohol.of(it) } }
        return WineFacts(producer, region, grapes, vintage, alcohol)
    }

    private fun grapes(
        fields: Fields,
        grapes: List<String>,
    ): Grapes {
        val passed =
            grapes.mapIndexedNotNull { i, grape -> fields.field("grapes[$i]") { Grape.of(grape) } }
        return fields.field("grapes") { Grapes.of(passed) } ?: Grapes.NONE
    }

    fun listing(
        fields: Fields,
        request: WineFormRequest,
    ): NewListing =
        NewListing(
            name(fields, request),
            notes(fields, request),
            request.offers.mapIndexedNotNull { i, offer -> offer(fields, "offers[$i]", offer) },
        )

    private fun name(
        fields: Fields,
        request: WineFormRequest,
    ): TranslatedText? =
        text(fields, "name", request.name, ListingRules.NAME_MAX, ListingCodes.NAME_TOO_LONG)

    private fun notes(
        fields: Fields,
        request: WineFormRequest,
    ): TranslatedText? =
        text(
            fields,
            "notes",
            request.notes,
            ListingRules.DESCRIPTION_MAX,
            ListingCodes.DESCRIPTION_TOO_LONG,
        )

    private fun offer(
        fields: Fields,
        field: String,
        offer: OfferRequest,
    ): NewOffer? {
        val quantity = volume(fields, field, offer.volumeMl) ?: return null
        return NewOffer(quantity, offer.units, offer.price)
    }

    private fun volume(
        fields: Fields,
        field: String,
        volumeMl: Int,
    ): Quantity? = fields.field("$field.volumeMl") { Quantity.of(volumeMl, QuantityUnit.ML) }

    private fun text(
        fields: Fields,
        field: String,
        text: Map<String, String>?,
        max: Int,
        tooLong: String,
    ): TranslatedText? {
        if (text == null) return null
        val texts =
            text.entries.mapNotNull { (key, value) ->
                fields.field("$field.$key") { languageOf(key) }?.let { it to value }
            }
        return fields.optional(field) { TranslatedText.of(texts.toMap(), max, tooLong) }
    }

    private fun languageOf(key: String): Language =
        if (key.isBlank()) throw InvalidValue(SharedErrors.LANGUAGE_INVALID) else Language.of(key)

    private fun <T : Any> Fields.optional(
        name: String,
        build: () -> T?,
    ): T? = field(name) { Optional.ofNullable(build()) }?.orElse(null)
}
