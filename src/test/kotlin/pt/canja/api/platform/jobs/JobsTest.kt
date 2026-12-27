package pt.canja.api.platform.jobs

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.micrometer.core.instrument.MeterRegistry
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Isolated
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Import
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.security.SystemActor
import pt.canja.api.platform.testing.UseCaseTest
import pt.canja.api.platform.testing.fixtures.TestClock
import pt.canja.api.platform.testing.fixtures.attempt
import pt.canja.api.platform.testing.fixtures.module.TestGates
import pt.canja.api.platform.testing.fixtures.module.TestJobs
import pt.canja.api.platform.testing.fixtures.module.TestPermissions
import pt.canja.api.platform.testing.fixtures.refusalCode
import pt.canja.api.shared.AccountId
import java.time.Duration
import java.util.UUID
import kotlin.math.abs

@Isolated
@Import(TestGates::class, TestJobs::class)
class JobsTest(
    dispatcher: Dispatcher,
    private val clock: TestClock,
    private val gates: TestGates,
    private val testJobs: TestJobs,
    private val meters: MeterRegistry,
    private val context: ApplicationContext,
) : UseCaseTest(dispatcher, clock) {
    @Test
    fun `a job sends its commands through the dispatcher as System at the clock's now`() {
        // given
        val account = AccountId(UUID.randomUUID())
        gates.grant(SystemActor, account, TestPermissions.WIDGETS_ADD)
        clock.advance(Duration.ofDays(3))

        // when
        testJobs.sends(account)

        // then
        val call = testJobs.calls.last()
        call.actor shouldBe SystemActor
        call.occurredAt shouldBe clock.now()
    }

    @Test
    fun `a job's commands are refused like anyone's when System lacks the permission`() {
        // when
        val result = attempt { testJobs.sends(AccountId(UUID.randomUUID())) }

        // then
        refusalCode(result) shouldBe "access.denied"
    }

    @Test
    fun `a job's command runs in an account with its product off`() {
        // given
        val account = AccountId(UUID.randomUUID())
        gates.grant(SystemActor, account, TestPermissions.WINES_ADD)

        // when
        testJobs.sendsProduct(account)

        // then
        val call = testJobs.calls.last()
        call.actor shouldBe SystemActor
        call.job shouldBe TestJobs.SENDS_PRODUCT
    }

    @Test
    fun `a job that hasn't run since the API started shows the start time as its last success`() {
        // given
        val contextStarted = context.startupDate / MILLIS_PER_SECOND

        // when
        val lastSuccess = lastSuccess(TestJobs.NEVER_RUNS)

        // then
        abs(lastSuccess - contextStarted) shouldBeLessThan 60.0
    }

    @Test
    fun `a done run is measured and moves the job's last success`() {
        // given
        val before = runs(TestJobs.SUCCEEDS, "done")
        clock.advance(Duration.ofHours(1))

        // when
        testJobs.succeeds()

        // then
        runs(TestJobs.SUCCEEDS, "done") shouldBe before + 1
        lastSuccess(TestJobs.SUCCEEDS) shouldBe clock.now().epochSecond.toDouble()
    }

    @Test
    fun `a failed run is measured and leaves the job's last success where it was`() {
        // given
        val before = runs(TestJobs.FAILS, "failed")
        val success = lastSuccess(TestJobs.FAILS)
        clock.advance(Duration.ofHours(1))

        // when
        shouldThrow<IllegalStateException> { testJobs.fails() }

        // then
        runs(TestJobs.FAILS, "failed") shouldBe before + 1
        lastSuccess(TestJobs.FAILS) shouldBe success
    }

    private fun runs(
        job: String,
        outcome: String,
    ): Long =
        meters
            .find("canja.job.run")
            .tags("job", job, "outcome", outcome)
            .timer()
            ?.count() ?: 0

    private fun lastSuccess(job: String): Double =
        checkNotNull(meters.find("canja.job.last_success").tag("job", job).gauge()).value()

    private companion object {
        const val MILLIS_PER_SECOND = 1000.0
    }
}
