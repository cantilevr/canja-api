package pt.canja.api.identity.internal.core.application.view

import pt.canja.api.identity.internal.core.domain.Person
import pt.canja.api.shared.Email
import pt.canja.api.shared.Language
import pt.canja.api.shared.PersonId

data class MeView(
    val id: PersonId,
    val name: String,
    val email: Email,
    val language: Language,
) {
    companion object {
        fun from(person: Person) =
            MeView(person.id, person.name.value, person.email, person.language)
    }
}
