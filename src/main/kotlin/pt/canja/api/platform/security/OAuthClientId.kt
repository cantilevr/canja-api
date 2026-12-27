package pt.canja.api.platform.security

import java.util.UUID

@JvmInline
value class OAuthClientId(
    val value: UUID,
) {
    override fun toString() = "oauth-client:$value"
}
