package pt.canja.api.identity.internal.core.domain

enum class ConnectionEndReason {
    DISCONNECTED,
    REVOKED,
    REFRESH_REUSED,
    MEMBERSHIP_GONE,
}
