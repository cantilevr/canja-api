package pt.canja.api.cellar.internal.core.application.service

import pt.canja.api.cellar.internal.core.domain.WineListing
import pt.canja.api.cellar.internal.core.domain.WineOffer
import pt.canja.api.listing.ListingDetails
import pt.canja.api.listing.NewListing
import pt.canja.api.listing.TranslatedText
import pt.canja.api.shared.Languages

object WineListings {
    fun of(
        listing: ListingDetails,
        languages: Languages,
    ): WineListing =
        WineListing(
            named(listing.name, languages),
            listing.offers.map { WineOffer(it.quantity, it.units) },
        )

    fun of(
        listing: NewListing,
        languages: Languages,
    ): WineListing =
        WineListing(
            named(listing.name, languages),
            listing.offers.map { WineOffer(it.quantity, it.units) },
        )

    private fun named(
        name: TranslatedText?,
        languages: Languages,
    ): Boolean =
        name
            ?.values
            ?.keys
            .orEmpty()
            .any(languages::has)
}
