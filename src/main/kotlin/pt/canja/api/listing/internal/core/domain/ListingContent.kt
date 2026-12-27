package pt.canja.api.listing.internal.core.domain

data class ListingContent(
    val name: TranslatedText?,
    val description: TranslatedText?,
    val offers: List<Offer>,
)
