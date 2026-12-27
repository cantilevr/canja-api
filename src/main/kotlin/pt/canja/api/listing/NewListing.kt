package pt.canja.api.listing

import pt.canja.api.shared.Money

data class NewListing(
    val name: TranslatedText?,
    val description: TranslatedText?,
    val offers: List<NewOffer>,
)

data class NewOffer(
    val quantity: Quantity?,
    val units: Int,
    val price: Money,
)
