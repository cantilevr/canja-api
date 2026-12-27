package pt.canja.api.identity.testing

import org.springframework.boot.test.context.TestComponent
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.AuthorizationRepository
import pt.canja.api.identity.internal.core.domain.Authorization
import pt.canja.api.identity.internal.core.domain.AuthorizationId
import pt.canja.api.identity.internal.core.domain.TokenHash
import pt.canja.api.platform.command.OutsideAccount

@TestComponent
class AuthorizationRows(
    private val authorizations: AuthorizationRepository,
) {
    @Transactional(readOnly = true)
    @OutsideAccount
    fun find(id: AuthorizationId): Authorization? = authorizations.find(id)

    @Transactional
    @OutsideAccount
    fun lock(id: AuthorizationId): Authorization? = authorizations.lock(id)

    @Transactional(readOnly = true)
    @OutsideAccount
    fun findByCodeHash(hash: TokenHash): Authorization? = authorizations.findByCodeHash(hash)

    @Transactional
    @OutsideAccount
    fun lockByCodeHash(hash: TokenHash): Authorization? = authorizations.lockByCodeHash(hash)

    @Transactional
    @OutsideAccount
    fun insert(authorization: Authorization) = authorizations.insert(authorization)

    @Transactional
    @OutsideAccount
    fun update(authorization: Authorization): Boolean = authorizations.update(authorization)
}
