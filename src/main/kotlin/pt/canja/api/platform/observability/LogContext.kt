package pt.canja.api.platform.observability

import org.slf4j.MDC
import pt.canja.api.platform.security.Actor
import pt.canja.api.platform.security.AdminActor
import pt.canja.api.platform.security.AgentActor
import pt.canja.api.platform.security.AnonymousActor
import pt.canja.api.platform.security.PersonActor
import pt.canja.api.platform.security.SystemActor

object LogContext {
    fun <T> with(
        fields: Map<LogField, Any?>,
        block: () -> T,
    ): T {
        val before = MDC.getCopyOfContextMap()
        fields.forEach { (field, value) -> value?.let { put(field, it) } }
        try {
            return block()
        } finally {
            if (before == null) MDC.clear() else MDC.setContextMap(before)
        }
    }

    fun put(
        field: LogField,
        value: Any,
    ) {
        MDC.put(field.key, textOf(value))
    }

    private fun textOf(value: Any): String = if (value is Actor) nameOf(value) else value.toString()

    private fun nameOf(actor: Actor): String =
        when (actor) {
            is PersonActor -> actor.person.toString()
            is AgentActor -> "agent:${actor.connection.value}"
            AdminActor -> "admin"
            SystemActor -> "system"
            AnonymousActor -> "anonymous"
        }
}
