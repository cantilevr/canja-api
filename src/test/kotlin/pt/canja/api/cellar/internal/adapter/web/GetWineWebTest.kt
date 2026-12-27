package pt.canja.api.cellar.internal.adapter.web

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.client.RestTestClient
import pt.canja.api.account.testing.AccountBuilder
import pt.canja.api.account.testing.AccountFixtures
import pt.canja.api.cellar.internal.core.domain.Producer
import pt.canja.api.cellar.internal.core.domain.WineFacts
import pt.canja.api.cellar.testing.CellarFixtures
import pt.canja.api.cellar.testing.WineBuilder
import pt.canja.api.identity.testing.IdentityFixtures
import pt.canja.api.identity.testing.PersonBuilder
import pt.canja.api.identity.testing.SessionBuilder
import pt.canja.api.identity.testing.TestPerson
import pt.canja.api.platform.testing.WebTest
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Language.PT
import pt.canja.api.shared.Module
import java.util.UUID

@Import(AccountFixtures::class, IdentityFixtures::class, CellarFixtures::class)
class GetWineWebTest(
    client: RestTestClient,
    private val accounts: AccountBuilder,
    private val people: PersonBuilder,
    private val signedIn: SessionBuilder,
    private val wines: WineBuilder,
) : WebTest(client) {
    @Nested
    inner class `An owner` {
        @Test
        fun `answers 200 with the wine`() {
            // given
            val (account, owner) = aSeller()
            val record =
                wines.aWine(
                    account,
                    WineFacts(producer = Producer.of("Luis Pato")),
                    name = wines.aText(PT to "Vinhas Velhas"),
                    offers = listOf(wines.anOffer()),
                )

            // when
            val response = get(owner, account, record.listing.id.value)

            // then
            response
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.id")
                .isEqualTo(
                    record.listing.id.value
                        .toString(),
                ).jsonPath("$.producer")
                .isEqualTo("Luis Pato")
                .jsonPath("$.name.pt")
                .isEqualTo("Vinhas Velhas")
                .jsonPath("$.offers[0].volumeMl")
                .isEqualTo(750)
                .jsonPath("$.offers[0].units")
                .isEqualTo(1)
                .jsonPath("$.offers[0].price.cents")
                .isEqualTo(1250)
                .jsonPath("$.sheetUrl")
                .isEqualTo(null)
                .jsonPath("$.status")
                .isEqualTo("DRAFT")
                .jsonPath("$.version")
                .isEqualTo(0)
        }
    }

    @Nested
    inner class Refused {
        @Test
        fun `a wine not in the account is 404 not found`() {
            // given
            val (account, owner) = aSeller()

            // when
            val response = get(owner, account, UUID.randomUUID())

            // then
            response
                .expectStatus()
                .isNotFound
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("cellar.wine.not_found")
        }

        @Test
        fun `a wine id that isn't one is malformed on wineId`() {
            // given
            val (account, owner) = aSeller()

            // when
            val response =
                client
                    .get()
                    .uri("/accounts/{accountId}/cellar/wines/{wineId}", account.value, "nope")
                    .headers(signedIn.signedIn(owner))
                    .exchange()

            // then
            response
                .expectStatus()
                .isBadRequest
                .expectBody()
                .jsonPath("$.errors[0].field")
                .isEqualTo("wineId")
        }
    }

    private fun aSeller(): Pair<AccountId, TestPerson> {
        val account = accounts.anAccount(products = setOf(Module.CELLAR)).id
        return account to people.anOwner(account)
    }

    private fun get(
        person: TestPerson,
        account: AccountId,
        wine: UUID,
    ): RestTestClient.ResponseSpec =
        client
            .get()
            .uri("/accounts/{accountId}/cellar/wines/{wineId}", account.value, wine)
            .headers(signedIn.signedIn(person))
            .exchange()
}
