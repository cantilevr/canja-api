package pt.canja.api.identity.internal.core.application.port

import pt.canja.api.identity.internal.core.domain.ClientName
import pt.canja.api.identity.internal.core.domain.Connection
import pt.canja.api.identity.internal.core.domain.PersonName
import java.time.Instant

data class ConnectionRow(
    val connection: Connection,
    val clientName: ClientName,
    val redirectHost: String,
    val personName: PersonName,
    val lastUsedAt: Instant,
)
