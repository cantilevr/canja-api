package pt.canja.api.identity.internal.adapter.web

import io.swagger.v3.oas.annotations.media.Schema
import pt.canja.api.identity.internal.core.application.view.AuthorizationView
import pt.canja.api.identity.internal.core.domain.OAuthClientKind
import java.time.Instant

data class AuthorizationResponse(
    val id: String,
    val clientName: String,
    val clientId: String,
    @field:Schema(allowableValues = [METADATA_DOCUMENT, REGISTERED])
    val clientKind: String,
    val redirectHost: String,
    val expiresAt: Instant,
) {
    companion object {
        private const val METADATA_DOCUMENT = "metadata-document"
        private const val REGISTERED = "registered"

        fun of(view: AuthorizationView) =
            AuthorizationResponse(
                view.id.value.toString(),
                view.clientName.value,
                view.clientId,
                when (view.clientKind) {
                    OAuthClientKind.METADATA_DOCUMENT -> METADATA_DOCUMENT
                    OAuthClientKind.REGISTERED -> REGISTERED
                },
                view.redirectHost,
                view.expiresAt,
            )
    }
}
