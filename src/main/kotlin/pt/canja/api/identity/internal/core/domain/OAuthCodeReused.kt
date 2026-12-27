package pt.canja.api.identity.internal.core.domain

import pt.canja.api.platform.security.ConnectionId
import pt.canja.api.shared.AccountId

class OAuthCodeReused(
    val account: AccountId,
    val connection: ConnectionId,
) : RuntimeException("$connection's code was redeemed again")
