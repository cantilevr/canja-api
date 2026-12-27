package pt.canja.api.identity.internal.core.application.port

import pt.canja.api.identity.internal.core.domain.ClientIdentifier

interface ClientMetadataFetcher {
    fun fetch(url: ClientIdentifier): ClientMetadata
}
