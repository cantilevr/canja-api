package pt.canja.api.platform.event

import io.micrometer.tracing.Tracer
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionSynchronizationManager
import pt.canja.api.platform.command.CanjaTransactionManager
import pt.canja.api.platform.command.TransactionAccount
import pt.canja.api.platform.security.CurrentCall
import java.time.Clock

@Component
class ModulithEventPublisher(
    private val events: ApplicationEventPublisher,
    private val tracer: Tracer,
    private val clock: Clock,
) : EventPublisher {
    override fun header(): EventHeader {
        val call = CurrentCall.get()
        return EventHeader(
            eventId = EventId.new(clock),
            actor = call.causedBy ?: call.actor,
            occurredAt = call.occurredAt,
            accountId = (CanjaTransactionManager.openAccount() as? TransactionAccount.In)?.account,
            commandId = call.commandId,
            traceparent = tracer.currentSpan()?.context()?.let(Traceparent::of),
        )
    }

    override fun publish(event: Event) {
        check(TransactionSynchronizationManager.isActualTransactionActive()) {
            "${event.javaClass.simpleName} was published outside a transaction, so no listener would get it"
        }
        events.publishEvent(event)
    }
}
