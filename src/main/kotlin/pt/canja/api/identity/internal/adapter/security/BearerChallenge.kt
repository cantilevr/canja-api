package pt.canja.api.identity.internal.adapter.security

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.service.OAuthIssuer

@Component
class BearerChallenge(
    issuer: OAuthIssuer,
) {
    private val resourceMetadata = "resource_metadata=\"${issuer.resourceMetadata}\""

    fun header(invalidToken: Boolean): String =
        if (invalidToken) {
            "Bearer error=\"invalid_token\", $resourceMetadata"
        } else {
            "Bearer $resourceMetadata"
        }
}
