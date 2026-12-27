package pt.canja.api.identity.testing

import org.springframework.boot.test.context.TestComponent
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.OAuthClientRepository
import pt.canja.api.identity.internal.core.domain.ClientIdentifier
import pt.canja.api.identity.internal.core.domain.OAuthClient
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.platform.security.OAuthClientId

@TestComponent
class ClientRows(
    private val clients: OAuthClientRepository,
) {
    @Transactional(readOnly = true)
    @OutsideAccount
    fun find(id: OAuthClientId): OAuthClient? = clients.find(id)

    @Transactional(readOnly = true)
    @OutsideAccount
    fun findByClientId(clientId: ClientIdentifier): OAuthClient? = clients.findByClientId(clientId)

    @Transactional
    @OutsideAccount
    fun lockByClientId(clientId: ClientIdentifier): OAuthClient? = clients.lockByClientId(clientId)

    @Transactional
    @OutsideAccount
    fun upsertDocument(client: OAuthClient): OAuthClient = clients.upsertDocument(client)

    @Transactional
    @OutsideAccount
    fun update(client: OAuthClient): Boolean = clients.update(client)
}
