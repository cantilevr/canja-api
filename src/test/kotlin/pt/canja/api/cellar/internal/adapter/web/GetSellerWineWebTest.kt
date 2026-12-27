package pt.canja.api.cellar.internal.adapter.web

import io.kotest.matchers.collections.shouldContain
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.test.web.servlet.client.RestTestClient
import pt.canja.api.account.internal.core.domain.PublicAddress
import pt.canja.api.account.testing.AccountBuilder
import pt.canja.api.account.testing.AccountFixtures
import pt.canja.api.cellar.testing.CellarFixtures
import pt.canja.api.cellar.testing.WineBuilder
import pt.canja.api.platform.testing.WebTest
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Language.EN
import pt.canja.api.shared.Language.PT
import pt.canja.api.shared.Languages
import pt.canja.api.shared.Module
import java.util.UUID

@Import(AccountFixtures::class, CellarFixtures::class)
class GetSellerWineWebTest(
    client: RestTestClient,
    private val accounts: AccountBuilder,
    private val wines: WineBuilder,
) : WebTest(client) {
    @Nested
    inner class `Without a session` {
        @Test
        fun `answers 200 with the wine in the language asked, saying it`() {
            // given
            val (account, address) = aSeller()
            val wine =
                wines.aPublishedWine(
                    account,
                    name = wines.aText(PT to "Vinhas Velhas", EN to "Old Vines"),
                )
            val id =
                wine.listing.id.value
                    .toString()

            // when
            val response = get(address, id, "en-GB,en;q=0.9,pt;q=0.8")

            // then
            response
                .expectStatus()
                .isOk
                .expectHeader()
                .valueEquals(HttpHeaders.CONTENT_LANGUAGE, "en")
                .expectHeader()
                .values(HttpHeaders.VARY) { it shouldContain HttpHeaders.ACCEPT_LANGUAGE }
                .expectBody()
                .jsonPath("$.id")
                .isEqualTo(id)
                .jsonPath("$.producer")
                .isEqualTo("Luis Pato")
                .jsonPath("$.name")
                .isEqualTo("Old Vines")
                .jsonPath("$.region")
                .isEqualTo("Bairrada")
                .jsonPath("$.grapes")
                .isEqualTo(listOf("Baga"))
                .jsonPath("$.alcohol")
                .isEqualTo(135)
                .jsonPath("$.offers[0].label")
                .doesNotExist()
                .jsonPath("$.offers[0].volumeMl")
                .isEqualTo(750)
                .jsonPath("$.offers[0].price.cents")
                .isEqualTo(1250)
        }

        @Test
        fun `answers in the seller's main language without Accept-Language`() {
            // given
            val (account, address) = aSeller()
            val wine = wines.aPublishedWine(account)

            // when
            val response =
                get(
                    address,
                    wine.listing.id.value
                        .toString(),
                    null,
                )

            // then
            response
                .expectStatus()
                .isOk
                .expectHeader()
                .valueEquals(HttpHeaders.CONTENT_LANGUAGE, "pt")
                .expectHeader()
                .values(HttpHeaders.VARY) { it shouldContain HttpHeaders.ACCEPT_LANGUAGE }
        }
    }

    @Nested
    inner class Refused {
        @Test
        fun `an address no seller has is 404 seller not found`() {
            // when
            val response = get(anAddress(), UUID.randomUUID().toString(), null)

            // then
            response
                .expectStatus()
                .isNotFound
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("cellar.seller.not_found")
        }

        @Test
        fun `a draft is 404 wine not found`() {
            // given
            val (account, address) = aSeller()
            val draft = wines.aWine(account)

            // when
            val response =
                get(
                    address,
                    draft.listing.id.value
                        .toString(),
                    null,
                )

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
            val (_, address) = aSeller()

            // when
            val response = get(address, "nope", null)

            // then
            response
                .expectStatus()
                .isBadRequest
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("request.malformed")
                .jsonPath("$.errors[0].field")
                .isEqualTo("wineId")
        }
    }

    private fun aSeller(): Pair<AccountId, String> {
        val address = anAddress()
        val account =
            accounts
                .anAccount(
                    products = setOf(Module.CELLAR),
                    address = PublicAddress.of(address),
                    languages = Languages.of(listOf(PT, EN)),
                ).id
        return account to address
    }

    private fun anAddress(): String = "casa-${UUID.randomUUID().toString().take(8)}"

    private fun get(
        address: String,
        wineId: String,
        acceptLanguage: String?,
    ): RestTestClient.ResponseSpec =
        client
            .get()
            .uri("/cellar/sellers/{address}/wines/{wineId}", address, wineId)
            .headers { headers ->
                acceptLanguage?.let { headers.set(HttpHeaders.ACCEPT_LANGUAGE, it) }
            }.exchange()
}
