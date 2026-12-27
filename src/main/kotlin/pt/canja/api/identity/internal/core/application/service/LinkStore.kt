package pt.canja.api.identity.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.MagicLinkRepository
import pt.canja.api.identity.internal.core.domain.MagicLink
import pt.canja.api.identity.internal.core.domain.Token
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.shared.MagicLinkId
import java.time.Clock

@Service
class LinkStore(
    private val links: MagicLinkRepository,
    private val clock: Clock,
) {
    @Transactional
    @OutsideAccount
    fun issue(id: MagicLinkId): Issued? {
        val link = links.lock(id)?.takeIf { it.isOpen } ?: return null
        val token = Token.generate()
        link.issue(token.hash(), clock.instant())
        check(links.update(link)) { "$id changed while it was being issued" }
        return Issued(link, token)
    }

    @Transactional
    @OutsideAccount
    fun deleteDead(): Int = links.deleteDead(clock.instant())

    class Issued(
        val link: MagicLink,
        val token: Token,
    )
}
