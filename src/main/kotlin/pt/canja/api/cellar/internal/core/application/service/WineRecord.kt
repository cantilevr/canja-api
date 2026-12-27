package pt.canja.api.cellar.internal.core.application.service

import pt.canja.api.cellar.internal.core.domain.Wine
import pt.canja.api.listing.ListingDetails
import pt.canja.api.shared.Languages

data class WineRecord(
    val wine: Wine,
    val listing: ListingDetails,
    val languages: Languages,
)
