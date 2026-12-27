package pt.canja.api.identity.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.OAuthClientRepository
import pt.canja.api.identity.internal.core.domain.ClientName
import pt.canja.api.identity.internal.core.domain.OAuthClient
import pt.canja.api.identity.internal.core.domain.RedirectUri
import pt.canja.api.platform.command.OutsideAccount
import java.time.Clock

@Service
class OAuthClientStore(
    private val clients: OAuthClientRepository,
    private val clock: Clock,
) {
    @Transactional
    @OutsideAccount
    fun register(
        name: ClientName?,
        redirectUris: List<RedirectUri>,
    ): OAuthClient {
        val named = name ?: ClientName.orHostOf(null, redirectUris.first().value)
        val client = OAuthClient.register(named, redirectUris, clock.instant())
        clients.insert(client)
        return client
    }
}
