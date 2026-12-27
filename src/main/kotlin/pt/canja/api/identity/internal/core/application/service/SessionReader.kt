package pt.canja.api.identity.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.SessionRepository
import pt.canja.api.identity.internal.core.domain.Session
import pt.canja.api.identity.internal.core.domain.TokenHash
import pt.canja.api.platform.command.OutsideAccount
import java.time.Clock

@Service
class SessionReader(
    private val sessions: SessionRepository,
    private val clock: Clock,
) {
    @Transactional(readOnly = true)
    @OutsideAccount
    fun active(hash: TokenHash): Session? =
        sessions.findByTokenHash(hash)?.takeIf { it.isActive(clock.instant()) }
}
