package pt.canja.api.identity.internal.core.application.port

import pt.canja.api.identity.internal.core.domain.Session
import pt.canja.api.identity.internal.core.domain.TokenHash
import pt.canja.api.platform.security.SessionId
import java.time.Instant

interface SessionRepository {
    fun findByTokenHash(hash: TokenHash): Session?

    fun lock(id: SessionId): Session?

    fun insert(session: Session)

    fun update(session: Session): Boolean

    fun deleteEnded(now: Instant): Int
}
