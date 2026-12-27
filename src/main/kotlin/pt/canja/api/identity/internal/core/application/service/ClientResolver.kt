package pt.canja.api.identity.internal.core.application.service

import org.springframework.stereotype.Service
import pt.canja.api.identity.internal.core.application.port.ClientMetadata
import pt.canja.api.identity.internal.core.application.port.ClientMetadataFetcher
import pt.canja.api.identity.internal.core.domain.ClientIdentifier
import pt.canja.api.identity.internal.core.domain.ClientName
import pt.canja.api.identity.internal.core.domain.OAuthClient
import pt.canja.api.identity.internal.core.domain.RedirectUri
import pt.canja.api.identity.internal.core.domain.error.IdentityErrors
import pt.canja.api.platform.error.Refused
import pt.canja.api.shared.InvalidValue
import java.time.Clock
import java.time.Instant

@Service
class ClientResolver(
    private val reader: OAuthClientReader,
    private val fetcher: ClientMetadataFetcher,
    private val clock: Clock,
) {
    fun resolve(clientId: ClientIdentifier): ResolvedClient {
        val saved = reader.byClientId(clientId)
        if (!clientId.isDocument) {
            return ResolvedClient(
                saved ?: throw Refused(IdentityErrors.OAUTH_CLIENT_UNKNOWN),
                false,
            )
        }
        val now = clock.instant()
        if (saved != null && !saved.isStale(now)) return ResolvedClient(saved, false)
        return try {
            ResolvedClient(fromDocument(clientId, saved, fetcher.fetch(clientId), now), true)
        } catch (unreadable: Refused) {
            if (saved == null || !saved.isServable(now)) throw unreadable
            ResolvedClient(saved, false)
        }
    }

    private fun fromDocument(
        url: ClientIdentifier,
        saved: OAuthClient?,
        document: ClientMetadata,
        now: Instant,
    ): OAuthClient {
        if (!isAcceptable(url, document)) throw unreadable()
        try {
            val name = ClientName.orHostOf(document.clientName, url.value)
            val redirectUris = document.redirectUris.map(RedirectUri::of)
            return saved?.apply { refresh(name, redirectUris, now) }
                ?: OAuthClient.fromDocument(url, name, redirectUris, now)
        } catch (_: InvalidValue) {
            throw unreadable()
        }
    }

    private fun isAcceptable(
        url: ClientIdentifier,
        document: ClientMetadata,
    ): Boolean =
        document.clientId == url.value &&
            document.redirectUris.isNotEmpty() &&
            document.tokenEndpointAuthMethod in setOf(null, PUBLIC_AUTH_METHOD)

    private fun unreadable() = Refused(IdentityErrors.OAUTH_CLIENT_UNREADABLE)

    private companion object {
        const val PUBLIC_AUTH_METHOD = "none"
    }
}
