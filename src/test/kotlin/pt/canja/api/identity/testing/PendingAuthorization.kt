package pt.canja.api.identity.testing

import pt.canja.api.identity.internal.core.domain.Authorization
import pt.canja.api.identity.internal.core.domain.CodeVerifier

data class PendingAuthorization(
    val authorization: Authorization,
    val verifier: CodeVerifier,
)
