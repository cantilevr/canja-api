package pt.canja.api.listing

data class ListingChange(
    val listing: ListingDetails,
    val changed: Boolean,
)
