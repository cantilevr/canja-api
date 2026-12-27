package pt.canja.api.notification.internal.core.application.permission

import pt.canja.api.platform.security.DeclaredPermissions
import pt.canja.api.platform.security.Permission
import pt.canja.api.shared.Module

object NotificationPermissions : DeclaredPermissions {
    val SIGN_IN_EMAILS_SEND = Permission(Module.NOTIFICATION, "sign-in-emails", "send")

    override val roles = emptySet<Permission>()
    override val person = emptySet<Permission>()
    override val admin = emptySet<Permission>()
    override val system = setOf(SIGN_IN_EMAILS_SEND)
}
