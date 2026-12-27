package pt.canja.api.identity.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.internal.core.application.port.AuthorizationRepository
import pt.canja.api.identity.internal.core.application.view.AuthorizationView
import pt.canja.api.identity.internal.core.domain.AuthorizationId
import pt.canja.api.identity.internal.core.domain.error.IdentityErrors
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.platform.error.NotFound
import java.time.Clock

@Service
class AuthorizationReader(
    private val authorizations: AuthorizationRepository,
    private val clock: Clock,
) {
    @Transactional(readOnly = true)
    @OutsideAccount
    fun get(id: AuthorizationId): AuthorizationView {
        val authorization =
            authorizations.find(id) ?: throw NotFound(IdentityErrors.AUTHORIZATION_NOT_FOUND)
        authorization.checkPending(clock.instant())
        return AuthorizationView.from(authorization)
    }
}
