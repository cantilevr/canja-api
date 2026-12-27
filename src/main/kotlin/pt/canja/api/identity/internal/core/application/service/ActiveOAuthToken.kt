package pt.canja.api.identity.internal.core.application.service

import pt.canja.api.identity.internal.core.domain.Connection
import pt.canja.api.identity.internal.core.domain.OAuthToken

class ActiveOAuthToken(
    val token: OAuthToken,
    val connection: Connection,
)
