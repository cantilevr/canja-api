package pt.canja.api.identity.internal.core.application.view

import pt.canja.api.identity.internal.core.application.port.ConnectionRow
import pt.canja.api.identity.internal.core.domain.ClientName
import pt.canja.api.platform.security.ConnectionId
import pt.canja.api.shared.PersonId
import java.time.Instant

data class ConnectionView(
    val id: ConnectionId,
    val clientName: ClientName,
    val redirectHost: String,
    val person: PersonId,
    val personName: String,
    val connectedAt: Instant,
    val lastUsedAt: Instant,
) {
    companion object {
        fun from(row: ConnectionRow) =
            ConnectionView(
                row.connection.id,
                row.clientName,
                row.redirectHost,
                row.connection.person,
                row.personName.value,
                row.connection.createdAt,
                row.lastUsedAt,
            )
    }
}
