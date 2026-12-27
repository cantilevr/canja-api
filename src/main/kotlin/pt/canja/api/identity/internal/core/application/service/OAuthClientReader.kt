package pt.canja.api.identity.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.OAuthClientRepository
import pt.canja.api.identity.internal.core.domain.ClientIdentifier
import pt.canja.api.identity.internal.core.domain.OAuthClient
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.shared.InvalidValue

@Service
class OAuthClientReader(
    private val clients: OAuthClientRepository,
) {
    @Transactional(readOnly = true)
    @OutsideAccount
    fun byClientId(clientId: ClientIdentifier): OAuthClient? = clients.findByClientId(clientId)

    @Transactional(readOnly = true)
    @OutsideAccount
    fun byClientId(raw: String): OAuthClient? {
        val clientId =
            try {
                ClientIdentifier.parse(raw)
            } catch (_: InvalidValue) {
                return null
            }
        return clients.findByClientId(clientId)
    }
}
