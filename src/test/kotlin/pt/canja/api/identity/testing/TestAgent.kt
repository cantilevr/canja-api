package pt.canja.api.identity.testing

import pt.canja.api.identity.internal.core.domain.Connection
import pt.canja.api.identity.internal.core.domain.OAuthClient
import pt.canja.api.identity.internal.core.domain.OAuthTokenValue

data class TestAgent(
    val connection: Connection,
    val client: OAuthClient,
    val access: OAuthTokenValue,
    val refresh: OAuthTokenValue,
)
