package pt.canja.api.identity.internal.core.domain

import pt.canja.api.identity.internal.core.domain.error.IdentityErrors
import pt.canja.api.shared.InvalidValue
import pt.canja.api.shared.UuidV7
import java.net.URI
import java.net.URISyntaxException
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

@JvmInline
value class ClientIdentifier private constructor(
    val value: String,
) {
    val isDocument: Boolean get() = value.startsWith(DOCUMENT_PREFIX)

    companion object {
        const val MAX = 2_000
        private const val DOCUMENT_PREFIX = "https://"
        private const val REGISTERED_PREFIX = "canja-client-"

        fun parse(raw: String?): ClientIdentifier {
            val value = raw.orEmpty()
            if (!isDocumentUrl(value) && !isRegisteredId(value)) {
                throw InvalidValue(IdentityErrors.OAUTH_CLIENT_UNKNOWN)
            }
            return ClientIdentifier(value)
        }

        /** An id already saved, which may have a prefix no longer given out. */
        fun stored(value: String) = ClientIdentifier(value)

        fun registered(now: Instant) =
            ClientIdentifier(
                REGISTERED_PREFIX + UuidV7.next(Clock.fixed(now, ZoneOffset.UTC)),
            )

        private fun isDocumentUrl(value: String): Boolean {
            if (value.length > MAX) return false
            val uri = uriOf(value) ?: return false
            return uri.scheme == "https" &&
                !uri.host.isNullOrEmpty() &&
                !uri.rawPath.isNullOrEmpty() &&
                uri.rawFragment == null
        }

        private fun isRegisteredId(value: String): Boolean {
            if (!value.startsWith(REGISTERED_PREFIX)) return false
            val id = value.removePrefix(REGISTERED_PREFIX)
            return uuidOf(id)?.toString() == id
        }

        private fun uriOf(value: String): URI? =
            try {
                URI(value)
            } catch (_: URISyntaxException) {
                null
            }

        private fun uuidOf(value: String): UUID? =
            try {
                UUID.fromString(value)
            } catch (_: IllegalArgumentException) {
                null
            }
    }
}
