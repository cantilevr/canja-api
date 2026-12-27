package pt.canja.api.cellar.internal.adapter.event

import org.springframework.stereotype.Component
import pt.canja.api.account.events.LanguagesChanged
import pt.canja.api.cellar.internal.core.application.command.UnpublishUnnamed
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.event.Listener

@Component
class UnpublishUnnamedListener(
    private val dispatcher: Dispatcher,
) {
    @Listener(NAME)
    fun on(event: LanguagesChanged) {
        if (event.removed.isEmpty()) return
        dispatcher.send(
            UnpublishUnnamed.Command(checkNotNull(event.header.accountId), event.removed),
        )
    }

    companion object {
        const val NAME = "cellar:unpublish-unnamed"
    }
}
