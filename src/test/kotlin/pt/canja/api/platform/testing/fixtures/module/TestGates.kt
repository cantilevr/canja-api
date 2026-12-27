package pt.canja.api.platform.testing.fixtures.module

import org.springframework.boot.test.context.TestComponent
import org.springframework.context.annotation.Primary
import pt.canja.api.platform.security.Actor
import pt.canja.api.platform.security.Permission
import pt.canja.api.platform.security.PermissionGate
import pt.canja.api.platform.security.ProductGate
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Module
import java.util.concurrent.ConcurrentHashMap

@TestComponent
@Primary
class TestGates :
    PermissionGate,
    ProductGate {
    private val grants = ConcurrentHashMap.newKeySet<Grant>()
    private val products = ConcurrentHashMap.newKeySet<Pair<AccountId, Module>>()

    fun grant(
        actor: Actor,
        account: AccountId?,
        permission: Permission,
    ) {
        grants.add(Grant(actor, account, permission))
    }

    fun turnOn(
        account: AccountId,
        product: Module,
    ) {
        products.add(account to product)
    }

    override fun allows(
        actor: Actor,
        account: AccountId?,
        permission: Permission,
    ) = Grant(actor, account, permission) in grants

    override fun granted(
        actor: Actor,
        account: AccountId,
    ): Set<Permission> =
        grants.filter { it.actor == actor && it.account == account }.map { it.permission }.toSet()

    override fun hasProduct(
        account: AccountId,
        product: Module,
    ) = (account to product) in products

    private data class Grant(
        val actor: Actor,
        val account: AccountId?,
        val permission: Permission,
    )
}
