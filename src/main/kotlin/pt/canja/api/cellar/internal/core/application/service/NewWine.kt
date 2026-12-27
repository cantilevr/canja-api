package pt.canja.api.cellar.internal.core.application.service

import pt.canja.api.cellar.internal.core.domain.WineFacts
import pt.canja.api.listing.NewListing

data class NewWine(
    val index: Int,
    val facts: WineFacts,
    val listing: NewListing,
)
