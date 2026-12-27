package pt.canja.api.cellar.internal.core.domain

import pt.canja.api.listing.Quantity

data class WineListing(
    val named: Boolean,
    val offers: List<WineOffer>,
)

data class WineOffer(
    val quantity: Quantity?,
    val units: Int,
)
