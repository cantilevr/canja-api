package pt.canja.api.platform.security

import pt.canja.api.shared.AccountId
import pt.canja.api.shared.PersonId
import java.util.UUID

object Actors {
    @JvmStatic
    fun all(): List<Actor> =
        listOf(
            AnonymousActor,
            PersonActor(PersonId(UUID.randomUUID()), SessionId(UUID.randomUUID())),
            anAgent(AccountId(UUID.randomUUID())),
            AdminActor,
            SystemActor,
        )
}

fun anAgent(account: AccountId) =
    AgentActor(
        PersonId(UUID.randomUUID()),
        account,
        ConnectionId(UUID.randomUUID()),
        OAuthClientId(UUID.randomUUID()),
    )
