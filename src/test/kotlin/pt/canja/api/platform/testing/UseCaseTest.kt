package pt.canja.api.platform.testing

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import pt.canja.api.platform.command.Command
import pt.canja.api.platform.command.CommandId
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.command.Query
import pt.canja.api.platform.security.Actor
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.platform.testing.fixtures.FakeFileStore
import pt.canja.api.platform.testing.fixtures.TestClock
import pt.canja.api.platform.testing.fixtures.TestDatabase
import pt.canja.api.platform.testing.fixtures.module.TestUseCases
import java.time.Clock
import java.time.Instant

@IntegrationTest
@SpringBootTest
@Import(TestDatabase::class, TestClock::class, FakeFileStore::class, TestUseCases::class)
open class UseCaseTest(
    protected val dispatcher: Dispatcher,
    private val clock: Clock,
) {
    fun <R> send(
        command: Command<R>,
        by: Actor,
        occurredAt: Instant = clock.instant(),
        commandId: CommandId? = CommandId.new(clock),
    ): R = CurrentCall(by, commandId, occurredAt).around { dispatcher.send(command) }

    fun <R> ask(
        query: Query<R>,
        by: Actor,
    ): R = CurrentCall(by, null, clock.instant()).around { dispatcher.ask(query) }
}
