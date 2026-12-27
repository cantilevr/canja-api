package pt.canja.api.cellar.internal.core.application.query

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.Import
import pt.canja.api.account.internal.core.domain.PublicAddress
import pt.canja.api.account.testing.AccountBuilder
import pt.canja.api.account.testing.AccountFixtures
import pt.canja.api.cellar.testing.CellarFixtures
import pt.canja.api.cellar.testing.WineBuilder
import pt.canja.api.identity.testing.IdentityFixtures
import pt.canja.api.identity.testing.PersonBuilder
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.error.ErrorCode
import pt.canja.api.platform.error.FieldError
import pt.canja.api.platform.error.Invalid
import pt.canja.api.platform.error.PlatformErrors
import pt.canja.api.platform.security.Actor
import pt.canja.api.platform.security.AnonymousActor
import pt.canja.api.platform.testing.UseCaseTest
import pt.canja.api.platform.testing.fixtures.TestClock
import pt.canja.api.platform.testing.fixtures.attempt
import pt.canja.api.platform.web.Cursor
import pt.canja.api.platform.web.Page
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Module
import java.util.UUID

/**
 * The list reads across every account, and other tests add sellers as they run, so each test gives
 * its sellers addresses under a prefix of its own and starts the list just before it.
 */
@Import(AccountFixtures::class, IdentityFixtures::class, CellarFixtures::class)
class ListSellersTest(
    dispatcher: Dispatcher,
    clock: TestClock,
    private val accounts: AccountBuilder,
    private val people: PersonBuilder,
    private val wines: WineBuilder,
) : UseCaseTest(dispatcher, clock) {
    private val prefix = "s${UUID.randomUUID().toString().take(8)}"

    @Nested
    inner class Anyone {
        @Test
        fun `lists the addresses of the sellers with a published wine, sorted`() {
            // given
            aSellerWithAPublishedWine("$prefix-c")
            aSellerWithAPublishedWine("$prefix-a")
            aSellerWithAPublishedWine("$prefix-b")

            // when
            val addresses = ours(list(from(prefix)))

            // then
            addresses shouldContainExactly listOf("$prefix-a", "$prefix-b", "$prefix-c")
        }

        @Test
        fun `leaves out a seller with only drafts, or none, and an account with Cellar off`() {
            // given
            aSellerWithAPublishedWine("$prefix-a")
            wines.aWine(aSeller("$prefix-b"))
            aSeller("$prefix-c")
            wines.aPublishedWine(anAccount("$prefix-d", products = emptySet()))

            // when
            val addresses = ours(list(from(prefix)))

            // then
            addresses shouldContainExactly listOf("$prefix-a")
        }

        @Test
        fun `includes a signed-in person`() {
            // given
            aSellerWithAPublishedWine("$prefix-a")

            // when
            val addresses = ours(list(from(prefix), by = people.aPerson().actor))

            // then
            addresses shouldContainExactly listOf("$prefix-a")
        }
    }

    @Nested
    inner class Paging {
        @Test
        fun `pages by address, each page going on from the last`() {
            // given
            aSellerWithAPublishedWine("$prefix-a")
            aSellerWithAPublishedWine("$prefix-b")
            aSellerWithAPublishedWine("$prefix-c")

            // when
            val first = list(from(prefix, limit = 2))
            val second = list(PageRequest(first.next, limit = 2, count = false))

            // then
            first.items shouldContainExactly listOf("$prefix-a", "$prefix-b")
            second.items.first() shouldBe "$prefix-c"
        }

        @Test
        fun `a page that keeps fewer than its limit still has next`() {
            // given
            aSellerWithAPublishedWine("$prefix-a")
            wines.aWine(aSeller("$prefix-b"))
            aSellerWithAPublishedWine("$prefix-c")

            // when
            val first = list(from(prefix, limit = 2))
            val second = list(PageRequest(first.next.shouldNotBeNull(), limit = 2, count = false))

            // then
            first.items shouldContainExactly listOf("$prefix-a")
            second.items.first() shouldBe "$prefix-c"
        }
    }

    @Nested
    inner class `Refuses on after` {
        @Test
        fun `a cursor of another list`() {
            // given
            val cursor = Cursor.encode("name", emptyMap(), listOf(prefix), UUID.randomUUID())

            // when
            val refused = attempt { list(PageRequest(cursor, limit = 50, count = false)) }

            // then
            (refused.exceptionOrNull() as Invalid).errors shouldContainExactly
                listOf(FieldError("after", ErrorCode(PlatformErrors.PAGING_CURSOR_INVALID)))
        }

        @Test
        fun `a cursor of another product's list`() {
            // given
            val cursor =
                Cursor.encode(
                    "address",
                    mapOf("product" to "menu"),
                    listOf(prefix),
                    UUID.randomUUID(),
                )

            // when
            val refused = attempt { list(PageRequest(cursor, limit = 50, count = false)) }

            // then
            (refused.exceptionOrNull() as Invalid).errors shouldContainExactly
                listOf(FieldError("after", ErrorCode(PlatformErrors.PAGING_CURSOR_INVALID)))
        }
    }

    private fun aSellerWithAPublishedWine(address: String): AccountId =
        aSeller(address).also { wines.aPublishedWine(it) }

    private fun aSeller(address: String): AccountId = anAccount(address, setOf(Module.CELLAR))

    private fun anAccount(
        address: String,
        products: Set<Module>,
    ): AccountId = accounts.anAccount(products = products, address = PublicAddress.of(address)).id

    private fun from(
        start: String,
        limit: Int = PageRequest.MAX_LIMIT,
    ): PageRequest =
        PageRequest(
            Cursor.encode("address", mapOf("product" to "cellar"), listOf(start), UUID(0, 0)),
            limit,
            count = false,
        )

    private fun ours(page: Page<String>): List<String> =
        page.items.filter { it.startsWith("$prefix-") }

    private fun list(
        page: PageRequest,
        by: Actor = AnonymousActor,
    ): Page<String> = ask(ListSellers.Query(page), by = by)
}
