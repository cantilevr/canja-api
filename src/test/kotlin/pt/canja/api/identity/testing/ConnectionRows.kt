package pt.canja.api.identity.testing

import org.springframework.boot.test.context.TestComponent
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.ConnectionRepository
import pt.canja.api.identity.internal.core.domain.Connection
import pt.canja.api.platform.command.InAccount
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.platform.security.ConnectionId
import pt.canja.api.platform.testing.fixtures.InCommand
import pt.canja.api.shared.AccountId

@TestComponent
class ConnectionRows(
    private val connections: ConnectionRepository,
    private val command: InCommand,
) {
    @Transactional(readOnly = true)
    fun find(
        @InAccount account: AccountId,
        id: ConnectionId,
    ): Connection? = connections.find(account, id)

    @Transactional
    fun lock(
        @InAccount account: AccountId,
        id: ConnectionId,
    ): Connection? = connections.lock(account, id)

    @Transactional(readOnly = true)
    @OutsideAccount
    fun findAcrossAccounts(id: ConnectionId): Connection? = connections.findAcrossAccounts(id)

    fun insert(connection: Connection) =
        command.inAccount(connection.account) { connections.insert(connection) }

    fun update(connection: Connection): Boolean =
        command.inAccount(connection.account) { connections.update(connection) }
}
