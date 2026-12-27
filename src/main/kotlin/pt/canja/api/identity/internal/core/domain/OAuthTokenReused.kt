package pt.canja.api.identity.internal.core.domain

import pt.canja.api.platform.security.ConnectionId
import pt.canja.api.shared.AccountId

class OAuthTokenReused(
    val account: AccountId,
    val connection: ConnectionId,
) : RuntimeException("$connection's refresh token was used again")
