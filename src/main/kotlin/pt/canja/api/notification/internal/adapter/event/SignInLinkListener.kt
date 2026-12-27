package pt.canja.api.notification.internal.adapter.event

import org.springframework.stereotype.Component
import pt.canja.api.identity.events.SignInLinkRequested
import pt.canja.api.notification.internal.core.application.command.SendSignInEmail
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.event.Listener

@Component
class SignInLinkListener(
    private val dispatcher: Dispatcher,
) {
    @Listener(NAME)
    fun on(event: SignInLinkRequested) {
        dispatcher.send(
            SendSignInEmail.Command(
                event.person,
                event.link,
                event.purpose,
                event.account,
                event.authorization,
            ),
        )
    }

    companion object {
        const val NAME = "notification:send-sign-in-email"
    }
}
