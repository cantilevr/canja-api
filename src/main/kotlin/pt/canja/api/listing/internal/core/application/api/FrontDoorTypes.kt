package pt.canja.api.listing.internal.core.application.api

import org.springframework.stereotype.Component
import pt.canja.api.listing.ListingDetails
import pt.canja.api.listing.ListingOffer
import pt.canja.api.listing.NewListing
import pt.canja.api.listing.NewOffer
import pt.canja.api.listing.internal.core.domain.Listing
import pt.canja.api.listing.internal.core.domain.ListingContent
import pt.canja.api.listing.internal.core.domain.Offer
import pt.canja.api.listing.internal.core.domain.Quantity
import pt.canja.api.listing.internal.core.domain.QuantityUnit
import pt.canja.api.listing.internal.core.domain.TranslatedText
import pt.canja.api.listing.internal.core.domain.error.ListingErrors
import pt.canja.api.platform.error.Fields
import pt.canja.api.platform.files.FileStore
import pt.canja.api.shared.OfferId
import pt.canja.api.shared.TextId
import java.time.Clock
import pt.canja.api.listing.Quantity as FrontQuantity
import pt.canja.api.listing.QuantityUnit as FrontUnit
import pt.canja.api.listing.TranslatedText as FrontText

@Component
class FrontDoorTypes(
    private val files: FileStore,
    private val clock: Clock,
) {
    fun content(listing: NewListing): ListingContent {
        val fields = Fields()
        val name = name(fields, listing.name)
        val description = description(fields, listing.description)
        val offers =
            listing.offers.mapIndexedNotNull { i, offer ->
                offer(fields, "offers[$i]", OfferId.new(clock), offer)
            }
        fields.orThrow()
        return ListingContent(name, description, offers)
    }

    fun details(listing: Listing): ListingDetails =
        ListingDetails(
            listing.id,
            front(listing.name, Listing.NAME_MAX, ListingErrors.NAME_TOO_LONG),
            front(listing.description, Listing.DESCRIPTION_MAX, ListingErrors.DESCRIPTION_TOO_LONG),
            listing.photo?.let { files.publicUrl(it).toString() },
            listing.offers.map(::front),
        )

    private fun name(
        fields: Fields,
        name: FrontText?,
    ): TranslatedText? = text(fields, "name", name, Listing.NAME_MAX, ListingErrors.NAME_TOO_LONG)

    private fun description(
        fields: Fields,
        description: FrontText?,
    ): TranslatedText? =
        text(
            fields,
            "description",
            description,
            Listing.DESCRIPTION_MAX,
            ListingErrors.DESCRIPTION_TOO_LONG,
        )

    private fun offer(
        fields: Fields,
        field: String,
        id: OfferId,
        offer: NewOffer,
    ): Offer? {
        val quantity =
            offer.quantity?.let {
                fields.field(
                    "$field.quantity",
                ) { Quantity.of(it.amount, QuantityUnit.valueOf(it.unit.name)) }
            }
        return fields.field(field) { Offer.of(id, quantity, offer.units, offer.price) }
    }

    private fun text(
        fields: Fields,
        field: String,
        text: FrontText?,
        max: Int,
        tooLong: String,
    ): TranslatedText? =
        text?.let {
            fields.field(field) {
                checkNotNull(TranslatedText.of(TextId.new(clock), it.values, max, tooLong)) {
                    "a front door's text always has a translation"
                }
            }
        }

    private fun front(offer: Offer): ListingOffer =
        ListingOffer(
            offer.quantity?.let { FrontQuantity.of(it.amount, FrontUnit.valueOf(it.unit.name)) },
            offer.units,
            offer.price,
        )

    private fun front(
        text: TranslatedText?,
        max: Int,
        tooLong: String,
    ): FrontText? = text?.let { FrontText.of(it.values, max, tooLong) }
}
