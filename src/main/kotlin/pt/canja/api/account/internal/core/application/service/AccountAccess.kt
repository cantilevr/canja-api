package pt.canja.api.account.internal.core.application.service

import org.springframework.stereotype.Service
import pt.canja.api.account.internal.core.domain.Account
import pt.canja.api.platform.security.Actor
import pt.canja.api.platform.security.Permission
import pt.canja.api.platform.security.PermissionGate

@Service
class AccountAccess(
    private val gate: PermissionGate,
) {
    fun permissionsOf(
        actor: Actor,
        account: Account,
    ): Set<Permission> =
        gate
            .granted(actor, account.id)
            .filter { !it.module.isProduct || it.module in account.products }
            .toSet()
}
