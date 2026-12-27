package pt.canja.api.identity.internal.core.application.port

import pt.canja.api.identity.internal.core.domain.MagicLink
import pt.canja.api.identity.internal.core.domain.TokenHash
import pt.canja.api.shared.MagicLinkId
import pt.canja.api.shared.PersonId
import java.time.Instant

interface MagicLinkRepository {
    fun lock(id: MagicLinkId): MagicLink?

    fun findByTokenHash(hash: TokenHash): MagicLink?

    fun lockLinksOf(person: PersonId): List<MagicLink>

    fun insert(link: MagicLink)

    fun update(link: MagicLink): Boolean

    fun deleteDead(now: Instant): Int
}
