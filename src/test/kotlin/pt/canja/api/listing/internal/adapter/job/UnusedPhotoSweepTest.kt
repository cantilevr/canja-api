package pt.canja.api.listing.internal.adapter.job

import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Isolated
import org.springframework.context.annotation.Import
import pt.canja.api.account.testing.AccountBuilder
import pt.canja.api.account.testing.AccountFixtures
import pt.canja.api.listing.testing.ListingBuilder
import pt.canja.api.listing.testing.ListingFixtures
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
@Import(AccountFixtures::class, ListingFixtures::class, CommandRows::class)
class UnusedPhotoSweepTest(
    dispatcher: Dispatcher,
    private val clock: TestClock,
    private val accounts: AccountBuilder,
    private val listings: ListingBuilder,
    private val files: FakeFileStore,
    private val commands: CommandRows,
    private val sweep: UnusedPhotoSweep,
) : UseCaseTest(dispatcher, clock) {
    @Test
    fun `deletes each account's photos a day old that no listing points to, and nothing else`() {
        // given
        val now = clock.now()
        val cutoff = now - FileIntake.KEPT_UNUSED
        val withPhotos = accounts.anAccount().id
        val photo = aPhoto(withPhotos, at = cutoff - OLD)
        val otherPhoto = aPhoto(withPhotos, at = cutoff - OLD)
        listings.aListing(withPhotos, photo = photo)
        listings.aListing(withPhotos, photo = otherPhoto)
        listings.aListing(withPhotos)
        val withoutPhotos = accounts.anAccount().id
        val gone =
            listOf(
                aPhoto(withPhotos, at = cutoff - OLD),
                aPhoto(withPhotos, at = cutoff),
                aPhoto(withoutPhotos, at = cutoff),
            )
        val kept =
            listOf(
                photo,
                otherPhoto,
                aPhoto(withPhotos, at = cutoff + TICK),
                aPhoto(withoutPhotos, at = now),
                aPendingFile(withPhotos, at = cutoff - OLD),
            )

        // when
        sweep.run()

        // then
        val left = files.files.keys.filter { it in gone + kept }
        left shouldContainExactlyInAnyOrder kept
        listOf(withPhotos, withoutPhotos).forEach { account ->
            commands
                .ids(account)
                .mapNotNull { commands.logged(account, CommandId(it)) }
                .filter { it.name == "listing:photos:sweep" } shouldHaveSize 1
        }
    }

    private fun aPhoto(
        account: AccountId,
        at: Instant,
    ) = putAt(FileKeys.final(account, Module.LISTING, FileType.PNG), at)

    private fun aPendingFile(
        account: AccountId,
        at: Instant,
    ) = putAt(FileKeys.pending(account), at)

    private fun putAt(
        key: FileKey,
        at: Instant,
    ): FileKey {
        val now = clock.now()
        clock.set(at)
        files.put(key, FileBytes.PNG)
        clock.set(now)
        return key
    }

    private companion object {
        val TICK: Duration = Duration.ofNanos(1_000)
        val OLD: Duration = Duration.ofDays(10)
    }
}
