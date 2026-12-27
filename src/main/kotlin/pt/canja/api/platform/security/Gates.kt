package pt.canja.api.platform.security

import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Module

interface PermissionGate {
    fun allows(
        actor: Actor,
        account: AccountId?,
        permission: Permission,
    ): Boolean

    fun granted(
        actor: Actor,
        account: AccountId,
    ): Set<Permission>
}

interface ProductGate {
    fun hasProduct(
        account: AccountId,
        product: Module,
    ): Boolean
}
