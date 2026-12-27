package pt.canja.api.notification.internal.core.application.port

import pt.canja.api.notification.internal.core.domain.OutgoingEmail

interface EmailSender {
    fun send(email: OutgoingEmail)
}
