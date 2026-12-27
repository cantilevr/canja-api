package pt.canja.api.identity.events

import pt.canja.api.identity.LinkPurpose
import pt.canja.api.platform.event.Event
import pt.canja.api.platform.event.EventHeader
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.MagicLinkId
import pt.canja.api.shared.PersonId
import java.util.UUID

data class SignInLinkRequested(
    override val header: EventHeader,
    val person: PersonId,
    val link: MagicLinkId,
    val purpose: LinkPurpose,
    val account: AccountId?,
    val authorization: UUID?,
) : Event
