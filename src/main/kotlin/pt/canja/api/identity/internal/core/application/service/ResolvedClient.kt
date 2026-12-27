package pt.canja.api.identity.internal.core.application.service

import pt.canja.api.identity.internal.core.domain.OAuthClient

data class ResolvedClient(
    val client: OAuthClient,
    val fetched: Boolean,
)
