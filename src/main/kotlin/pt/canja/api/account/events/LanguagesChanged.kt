package pt.canja.api.account.events

import pt.canja.api.platform.event.AccountEvent
import pt.canja.api.platform.event.EventHeader
import pt.canja.api.shared.Language

data class LanguagesChanged(
    override val header: EventHeader,
    val removed: List<Language>,
) : AccountEvent(header)
