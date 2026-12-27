package pt.canja.api.cellar.internal.core.application.view

import pt.canja.api.cellar.internal.core.application.service.WineRecord
import pt.canja.api.listing.ListingOffer
import pt.canja.api.shared.Language
import pt.canja.api.shared.Languages
import pt.canja.api.shared.ListingId

data class PublicWineView(
    val id: ListingId,
    val producer: String,
    val name: String,
    val region: String?,
    val grapes: List<String>,
    val vintage: Int?,
    val alcohol: Int,
    val notes: String?,
    val offers: List<OfferView>,
    val photoUrl: String?,
    val sheetUrl: String?,
) {
    companion object {
        fun from(
            record: WineRecord,
            language: Language,
            languages: Languages,
            sheetUrl: String?,
        ): PublicWineView {
            val (wine, listing) = record
            val facts = wine.facts
            val name =
                checkNotNull(listing.name) { "The published wine ${wine.listing} has no name" }
            return PublicWineView(
                id = wine.listing,
                producer =
                    checkNotNull(facts.producer) {
                        "The published wine ${wine.listing} has no producer"
                    }.value,
                // A name left only in a removed language still shows: see application.md's views.
                name = name.shownIn(language, languages) ?: name.values.values.first(),
                region = facts.region?.value,
                grapes = facts.grapes.values.map { it.value },
                vintage = facts.vintage?.year,
                alcohol =
                    checkNotNull(facts.alcohol) {
                        "The published wine ${wine.listing} has no alcohol"
                    }.tenths,
                notes = listing.description?.shownIn(language, languages),
                offers = listing.offers.map { OfferView.from(wine.listing, it) },
                photoUrl = listing.photoUrl,
                sheetUrl = sheetUrl,
            )
        }
    }
}
