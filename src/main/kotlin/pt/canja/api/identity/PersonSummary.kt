package pt.canja.api.identity

import pt.canja.api.shared.Email
import pt.canja.api.shared.Language
import pt.canja.api.shared.PersonId

data class PersonSummary(
    val id: PersonId,
    val name: PersonName,
    val email: Email,
    val language: Language,
)
