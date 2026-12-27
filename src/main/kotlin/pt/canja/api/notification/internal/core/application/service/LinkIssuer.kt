package pt.canja.api.notification.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.IdentityApi
import pt.canja.api.identity.IssuedLink
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.shared.MagicLinkId

@Service
class LinkIssuer(
    private val identity: IdentityApi,
) {
    @Transactional
    @OutsideAccount
    fun issue(link: MagicLinkId): IssuedLink? = identity.issueLink(link)
}
