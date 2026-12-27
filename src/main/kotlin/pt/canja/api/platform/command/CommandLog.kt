package pt.canja.api.platform.command

import pt.canja.api.platform.security.Actor
import pt.canja.api.platform.security.AdminActor
import pt.canja.api.platform.security.AgentActor
import pt.canja.api.platform.security.AnonymousActor
import pt.canja.api.platform.security.ConnectionId
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.platform.security.PersonActor
import pt.canja.api.platform.security.SystemActor
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.PersonId
import java.time.Clock
import java.time.Instant
import java.util.UUID

interface CommandLog {
    fun claim(
        account: AccountId,
        entry: LogEntry,
        hash: ByteArray,
    ): Claim

    fun written(
        account: AccountId,
        command: RunningCommand,
    )

    fun finish(
        account: AccountId,
        id: CommandId,
        run: RunId,
        answer: String,
    )

    fun release(
        account: AccountId,
        id: CommandId,
        run: RunId,
    )

    fun deleteOld(
        account: AccountId,
        before: Instant,
    ): Int
}

sealed interface Claim {
    data class New(
        val run: RunId,
    ) : Claim

    data object Running : Claim

    data object Written : Claim

    data class Done(
        val answer: String,
    ) : Claim

    data object Reused : Claim
}

data class LogEntry(
    val id: CommandId,
    val name: String,
    val actorKind: String,
    val person: PersonId?,
    val occurredAt: Instant,
    val receivedAt: Instant,
    val causedBy: CommandId? = null,
    val connection: ConnectionId? = null,
) {
    companion object {
        fun of(
            id: CommandId,
            name: String,
            clock: Clock,
        ): LogEntry {
            val call = CurrentCall.get()
            val actor = call.causedBy ?: call.actor
            return LogEntry(
                id = id,
                name = name,
                actorKind = kindOf(actor),
                person = personOf(actor),
                occurredAt = call.occurredAt,
                receivedAt = clock.instant(),
                causedBy = call.causedByCommand,
                connection = (actor as? AgentActor)?.connection,
            )
        }

        private fun personOf(actor: Actor): PersonId? =
            when (actor) {
                is PersonActor -> actor.person
                is AgentActor -> actor.person
                AnonymousActor, AdminActor, SystemActor -> null
            }

        private fun kindOf(actor: Actor): String =
            when (actor) {
                AnonymousActor -> "anonymous"
                is PersonActor -> "person"
                is AgentActor -> "agent"
                AdminActor -> "admin"
                SystemActor -> "system"
            }
    }
}

@JvmInline
value class RunId(
    val value: UUID,
) {
    override fun toString() = "run:$value"

    companion object {
        fun new() = RunId(UUID.randomUUID())
    }
}
