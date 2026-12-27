package pt.canja.api.listing

import pt.canja.api.shared.ListingId
import pt.canja.api.shared.Money

data class ListingDetails(
    val id: ListingId,
    val name: TranslatedText?,
    val description: TranslatedText?,
    val photoUrl: String?,
    val offers: List<ListingOffer>,
)

data class ListingOffer(
    val quantity: Quantity?,
    val units: Int,
    val price: Money,
)
