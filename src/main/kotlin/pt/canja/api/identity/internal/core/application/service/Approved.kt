package pt.canja.api.identity.internal.core.application.service

import pt.canja.api.identity.internal.core.domain.Authorization
import pt.canja.api.identity.internal.core.domain.Connection
import pt.canja.api.identity.internal.core.domain.Token

class Approved(
    val connection: Connection,
    val code: Token,
    val authorization: Authorization,
)
