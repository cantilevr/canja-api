package pt.canja.api.identity.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.ConnectionRepository
import pt.canja.api.identity.internal.core.application.port.OAuthTokenRepository
import pt.canja.api.identity.internal.core.domain.ConnectionEndReason
import pt.canja.api.platform.command.InAccount
import pt.canja.api.platform.persistence.ChangeHistory
import pt.canja.api.platform.security.ConnectionId
import pt.canja.api.shared.AccountId
import java.time.Clock

@Service
class ConnectionStore(
    private val connections: ConnectionRepository,
    private val tokens: OAuthTokenRepository,
    private val history: ChangeHistory,
    private val clock: Clock,
) {
    @Transactional
    fun end(
        @InAccount account: AccountId,
        id: ConnectionId,
        reason: ConnectionEndReason,
    ): Boolean {
        val connection = connections.lock(account, id) ?: return false
        if (connection.isEnded) return true
        connection.end(reason, clock.instant())
        check(connections.update(connection)) { "$id changed while it was being ended" }
        tokens.deleteOf(listOf(id))
        return true
    }

    @Transactional
    fun deleteInactive(
        @InAccount account: AccountId,
    ): Int {
        val deleted = connections.deleteInactive(account, clock.instant())
        tokens.deleteOf(deleted)
        history.erase(account, ConnectionRepository.TABLE, deleted.map { it.value })
        return deleted.size
    }
}
