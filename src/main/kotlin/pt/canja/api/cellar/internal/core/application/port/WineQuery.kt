package pt.canja.api.cellar.internal.core.application.port

import pt.canja.api.cellar.internal.core.domain.WineStatus
import pt.canja.api.shared.ListingId

data class WineQuery(
    val status: WineStatus? = null,
    val producer: String? = null,
    val region: String? = null,
    val grape: String? = null,
    val ids: Set<ListingId>? = null,
)
