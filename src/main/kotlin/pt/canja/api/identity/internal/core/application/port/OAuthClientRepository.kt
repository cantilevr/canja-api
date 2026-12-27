package pt.canja.api.identity.internal.core.application.port

import pt.canja.api.identity.internal.core.domain.ClientIdentifier
import pt.canja.api.identity.internal.core.domain.OAuthClient
import pt.canja.api.platform.security.OAuthClientId
import java.time.Instant

interface OAuthClientRepository {
    fun find(id: OAuthClientId): OAuthClient?

    fun findByClientId(clientId: ClientIdentifier): OAuthClient?

    fun lockByClientId(clientId: ClientIdentifier): OAuthClient?

    fun upsertDocument(client: OAuthClient): OAuthClient

    fun insert(client: OAuthClient)

    fun update(client: OAuthClient): Boolean

    fun deleteUnused(now: Instant): Int
}
