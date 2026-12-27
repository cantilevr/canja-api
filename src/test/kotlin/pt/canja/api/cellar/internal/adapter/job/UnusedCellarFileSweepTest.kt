package pt.canja.api.cellar.internal.adapter.job

import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Isolated
import org.springframework.context.annotation.Import
import pt.canja.api.account.testing.AccountBuilder
import pt.canja.api.account.testing.AccountFixtures
import pt.canja.api.cellar.testing.CellarFixtures
import pt.canja.api.cellar.testing.WineBuilder
import pt.canja.api.platform.command.CommandId
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.files.FileBytes
import pt.canja.api.platform.files.FileIntake
import pt.canja.api.platform.files.FileKey
import pt.canja.api.platform.files.FileKeys
import pt.canja.api.platform.files.FileType
import pt.canja.api.platform.testing.UseCaseTest
import pt.canja.api.platform.testing.fixtures.CommandRows
import pt.canja.api.platform.testing.fixtures.FakeFileStore
import pt.canja.api.platform.testing.fixtures.TestClock
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Module
import java.time.Duration
import java.time.Instant

@Isolated
@Import(AccountFixtures::class, CellarFixtures::class, CommandRows::class)
class UnusedCellarFileSweepTest(
    dispatcher: Dispatcher,
    private val clock: TestClock,
    private val accounts: AccountBuilder,
    private val wines: WineBuilder,
    private val files: FakeFileStore,
    private val commands: CommandRows,
    private val sweep: UnusedCellarFileSweep,
) : UseCaseTest(dispatcher, clock) {
    @Test
    fun `deletes every account's old sheets no wine points to, Cellar on or off, only those`() {
        // given
        val now = clock.now()
        val cutoff = now - FileIntake.KEPT_UNUSED
        val cellarOn = accounts.anAccount(products = setOf(Module.CELLAR)).id
        val sheet = aFile(cellarOn, Module.CELLAR, at = cutoff - OLD)
        val otherSheet = aFile(cellarOn, Module.CELLAR, at = cutoff - OLD)
        wines.aWine(cellarOn, sheet = sheet)
        wines.aPublishedWine(cellarOn, sheet = otherSheet)
        wines.aWine(cellarOn)
        val cellarOff = accounts.anAccount().id
        val offSheet = aFile(cellarOff, Module.CELLAR, at = cutoff - OLD)
        wines.aWine(cellarOff, sheet = offSheet)
        val gone =
            listOf(
                aFile(cellarOn, Module.CELLAR, at = cutoff - OLD),
                aFile(cellarOn, Module.CELLAR, at = cutoff),
                aFile(cellarOff, Module.CELLAR, at = cutoff),
            )
        val kept =
            listOf(
                sheet,
                otherSheet,
                offSheet,
                aFile(cellarOn, Module.CELLAR, at = cutoff + TICK),
                aFile(cellarOff, Module.CELLAR, at = now),
                aFile(cellarOn, Module.LISTING, at = cutoff - OLD),
                putAt(FileKeys.pending(cellarOn), at = cutoff - OLD),
            )

        // when
        sweep.run()

        // then
        val left = files.files.keys.filter { it in gone + kept }
        left shouldContainExactlyInAnyOrder kept
        listOf(cellarOn, cellarOff).forEach { account ->
            commands
                .ids(account)
                .mapNotNull { commands.logged(account, CommandId(it)) }
                .filter { it.name == "cellar:files:sweep" } shouldHaveSize 1
        }
    }

    private fun aFile(
        account: AccountId,
        module: Module,
        at: Instant,
    ) = putAt(FileKeys.final(account, module, FileType.PDF), at)

    private fun putAt(
        key: FileKey,
        at: Instant,
    ): FileKey {
        val now = clock.now()
        clock.set(at)
        files.put(key, FileBytes.PDF)
        clock.set(now)
        return key
    }

    private companion object {
        val TICK: Duration = Duration.ofNanos(1_000)
        val OLD: Duration = Duration.ofDays(10)
    }
}
