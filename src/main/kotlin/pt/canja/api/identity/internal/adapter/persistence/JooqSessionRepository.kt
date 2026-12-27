package pt.canja.api.identity.internal.adapter.persistence

import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import pt.canja.api.identity.internal.adapter.persistence.jooq.tables.records.SessionRecord
import pt.canja.api.identity.internal.adapter.persistence.jooq.tables.references.SESSION
import pt.canja.api.identity.internal.core.application.port.SessionRepository
import pt.canja.api.identity.internal.core.domain.Session
import pt.canja.api.identity.internal.core.domain.TokenHash
import pt.canja.api.platform.security.SessionId
import pt.canja.api.shared.PersonId
import java.time.Instant

@Repository
class JooqSessionRepository(
    private val db: DSLContext,
) : SessionRepository {
    override fun findByTokenHash(hash: TokenHash): Session? =
        db.selectFrom(SESSION).where(SESSION.TOKEN_HASH.eq(hash.value)).fetchOne(::sessionOf)

    override fun lock(id: SessionId): Session? =
        db
            .selectFrom(SESSION)
            .where(SESSION.ID.eq(id.value))
            .forUpdate()
            .fetchOne(::sessionOf)

    override fun insert(session: Session) {
        db
            .insertInto(SESSION)
            .set(SESSION.ID, session.id.value)
            .set(SESSION.PERSON_ID, session.person.value)
            .set(SESSION.TOKEN_HASH, session.tokenHash.value)
            .set(SESSION.USER_AGENT, session.userAgent)
            .set(SESSION.CREATED_AT, session.createdAt)
            .set(SESSION.LAST_USED_AT, session.lastUsedAt)
            .set(SESSION.ENDED_AT, session.endedAt)
            .set(SESSION.VERSION, session.version)
            .execute()
    }

    override fun update(session: Session): Boolean =
        db
            .update(SESSION)
            .set(SESSION.LAST_USED_AT, session.lastUsedAt)
            .set(SESSION.ENDED_AT, session.endedAt)
            .set(SESSION.VERSION, session.version + 1)
            .where(SESSION.ID.eq(session.id.value))
            .and(SESSION.VERSION.eq(session.version))
            .execute() == 1

    override fun deleteEnded(now: Instant): Int {
        val ended = now - Session.KEPT_ENDED
        return db
            .deleteFrom(SESSION)
            .where(SESSION.ENDED_AT.le(ended))
            .or(SESSION.LAST_USED_AT.le(ended - Session.LIFETIME))
            .execute()
    }

    private fun sessionOf(row: SessionRecord) =
        Session(
            SessionId(row.id),
            PersonId(row.personId),
            TokenHash(row.tokenHash),
            row.userAgent,
            row.createdAt,
            row.lastUsedAt,
            row.endedAt,
            row.version,
        )
}
