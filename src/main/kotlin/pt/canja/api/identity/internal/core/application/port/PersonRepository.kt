package pt.canja.api.identity.internal.core.application.port

import pt.canja.api.identity.internal.core.domain.Person
import pt.canja.api.shared.Email
import pt.canja.api.shared.PersonId

interface PersonRepository {
    fun find(id: PersonId): Person?

    fun findByEmail(email: Email): Person?

    fun lock(id: PersonId): Person?

    fun lockByEmail(email: Email): Person?

    fun insert(person: Person)

    fun update(person: Person): Boolean
}
