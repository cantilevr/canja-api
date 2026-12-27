package pt.canja.api.account.internal.core.application.command

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.Import
import pt.canja.api.account.internal.core.domain.PublicAddress
import pt.canja.api.account.testing.AccountBuilder
import pt.canja.api.account.testing.AccountFixtures
import pt.canja.api.identity.testing.IdentityFixtures
import pt.canja.api.identity.testing.PersonBuilder
import pt.canja.api.platform.command.CommandId
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.error.Invalid
import pt.canja.api.platform.error.NotAllowed
import pt.canja.api.platform.testing.UseCaseTest
import pt.canja.api.platform.testing.fixtures.CommandRows
import java.time.Clock
import java.util.UUID

@Import(AccountFixtures::class, IdentityFixtures::class, CommandRows::class)
class ClaimAddressTest(
    dispatcher: Dispatcher,
    private val clock: Clock,
    private val accounts: AccountBuilder,
    private val people: PersonBuilder,
    private val commands: CommandRows,
) : UseCaseTest(dispatcher, clock) {
    @Nested
    inner class `An owner` {
        @Test
        fun `claims the address, answering the account with it, logged under its name`() {
            // given
            val account = accounts.anAccount()
            val owner = people.anOwner(account.id)
            val address = anAddress()
            val id = CommandId.new(clock)

            // when
            val view =
                send(ClaimAddress.Command(account.id, address), by = owner.actor, commandId = id)

            // then
            view.address shouldBe address.value
            view.version shouldBe account.version
            accounts.load(account.id).address shouldBe address
            commands.logged(account.id, id)?.name shouldBe "account:address:claim"
        }

        @Test
        fun `claiming the address it has changes nothing`() {
            // given
            val address = anAddress()
            val account = accounts.anAccount(address = address)
            val owner = people.anOwner(account.id)
            val before = commands.changes(account.id).size

            // when
            val view = send(ClaimAddress.Command(account.id, address), by = owner.actor)

            // then
            view.address shouldBe address.value
            commands.changes(account.id).size shouldBe before
        }
    }

    @Nested
    inner class Refused {
        @Test
        fun `another account's address is taken, on the field address`() {
            // given
            val address = anAddress()
            accounts.anAccount(address = address)
            val account = accounts.anAccount()
            val owner = people.anOwner(account.id)

            // when
            val refusal =
                shouldThrow<Invalid> {
                    send(ClaimAddress.Command(account.id, address), by = owner.actor)
                }

            // then
            refusal.errors.map { it.field to it.code.key } shouldContainExactly
                listOf("address" to "account.address.taken")
            accounts.load(account.id).address shouldBe null
        }

        @Test
        fun `a person who isn't a member of the account is refused`() {
            // given
            val account = accounts.anAccount()
            val stranger = people.anOwner(accounts.anAccount().id)

            // when / then
            shouldThrow<NotAllowed> {
                send(ClaimAddress.Command(account.id, anAddress()), by = stranger.actor)
            }
            accounts.load(account.id).address shouldBe null
        }
    }

    private fun anAddress() = PublicAddress.of("a-${UUID.randomUUID().toString().take(8)}")
}
