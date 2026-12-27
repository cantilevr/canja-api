package pt.canja.api.account.internal.core.application.port

import java.util.UUID

interface PersonRepository {
    fun find(id: UUID): String?
}
