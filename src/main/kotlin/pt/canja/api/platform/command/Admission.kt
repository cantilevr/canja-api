package pt.canja.api.platform.command

import org.springframework.stereotype.Component
import pt.canja.api.platform.error.NotAllowed
import pt.canja.api.platform.error.PlatformErrors
import pt.canja.api.platform.error.Refusal
import pt.canja.api.platform.error.Unauthenticated
import pt.canja.api.platform.security.Actor
import pt.canja.api.platform.security.AnonymousActor
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.platform.security.Permission
import pt.canja.api.platform.security.PermissionGate
import pt.canja.api.platform.security.ProductGate

@Component
class Admission(
    private val permissionGate: PermissionGate,
    private val productGate: ProductGate,
) {
    fun admit(
        permission: Permission,
        input: Any,
    ) {
        val call = CurrentCall.get()
        val actor = call.actor
        val account = (input as? ForAccount)?.account
        if (!permissionGate.allows(actor, account, permission)) throw denied(actor)
        if (account == null || !permission.module.isProduct || call.job != null) return
        if (productGate.hasProduct(account, permission.module)) return
        throw NotAllowed(PlatformErrors.PRODUCT_OFF)
    }

    private fun denied(actor: Actor): Refusal =
        if (actor == AnonymousActor) {
            Unauthenticated(PlatformErrors.AUTH_REQUIRED)
        } else {
            NotAllowed(PlatformErrors.ACCESS_DENIED)
        }
}
