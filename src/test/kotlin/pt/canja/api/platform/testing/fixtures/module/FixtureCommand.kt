package pt.canja.api.platform.testing.fixtures.module

import org.springframework.boot.test.context.TestComponent
import pt.canja.api.platform.command.CommandId
import pt.canja.api.platform.command.CommandLog
import pt.canja.api.platform.command.LogEntry
import pt.canja.api.platform.command.RunningCommand
import pt.canja.api.shared.AccountId
import java.time.Clock

@TestComponent
class FixtureCommand(
    private val log: CommandLog,
) {
    fun logUnlessRunning(account: AccountId) {
        if (RunningCommand.current() != null) return
        val now = Clock.systemUTC().instant()
        val entry =
            LogEntry(
                CommandId.new(Clock.systemUTC()),
                "account:widgets:fixture",
                "system",
                null,
                now,
                now,
            )
        log.written(account, RunningCommand(entry, run = null))
    }
}
