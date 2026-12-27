package pt.canja.api.notification.internal.core.application.port

import pt.canja.api.notification.internal.core.domain.EmailKind
import pt.canja.api.shared.Language

interface EmailTemplates {
    fun render(
        kind: EmailKind,
        language: Language,
        values: Map<String, String>,
    ): Rendered
}

data class Rendered(
    val subject: String,
    val html: String,
    val text: String,
)
