package pt.canja.api.identity.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.ConnectionRepository
import pt.canja.api.identity.internal.core.application.view.ConnectionView
import pt.canja.api.platform.command.InAccount
import pt.canja.api.shared.AccountId
import java.time.Clock

@Service
class ConnectionReader(
    private val connections: ConnectionRepository,
    private val clock: Clock,
) {
    @Transactional(readOnly = true)
    fun list(
        @InAccount account: AccountId,
    ): List<ConnectionView> =
        connections.listActive(account, clock.instant()).map(ConnectionView::from)
}
