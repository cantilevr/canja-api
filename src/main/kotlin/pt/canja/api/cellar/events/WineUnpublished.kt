package pt.canja.api.cellar.events

import pt.canja.api.platform.event.AccountEvent
import pt.canja.api.platform.event.EventHeader
import pt.canja.api.shared.ListingId

data class WineUnpublished(
    override val header: EventHeader,
    val wine: ListingId,
) : AccountEvent(header)
