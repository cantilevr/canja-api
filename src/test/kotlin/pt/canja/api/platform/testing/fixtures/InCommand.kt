package pt.canja.api.platform.testing.fixtures

import org.springframework.boot.test.context.TestComponent
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.platform.command.CommandId
import pt.canja.api.platform.command.InAccount
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.platform.security.SystemActor
import pt.canja.api.platform.testing.fixtures.module.FixtureCommand
import pt.canja.api.shared.AccountId
import java.time.Clock

@TestComponent
class InCommand(
    private val command: FixtureCommand,
    private val clock: Clock,
) {
    @Transactional
    fun <R> inAccount(
        @InAccount account: AccountId,
        work: () -> R,
    ): R =
        CurrentCall(SystemActor, CommandId.new(clock), clock.instant()).around {
            command.logUnlessRunning(account)
            work()
        }
}
