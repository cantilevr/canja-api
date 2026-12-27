package pt.canja.api.cellar.internal.adapter.web

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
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
import pt.canja.api.shared.Module

@Import(AccountFixtures::class, IdentityFixtures::class, CellarFixtures::class)
class SuggestWebTest(
    client: RestTestClient,
    private val accounts: AccountBuilder,
    private val people: PersonBuilder,
    private val signedIn: SessionBuilder,
    private val wines: WineBuilder,
) : WebTest(client) {
    @Nested
    inner class `An owner` {
        @Test
        fun `answers 200 with the values starting with the prefix`() {
            // given
            val (account, owner) = aSeller()
            wines.aWine(account, WineFacts(producer = Producer.of("Quinta do Crasto")))
            wines.aWine(account, WineFacts(producer = Producer.of("Luis Pato")))

            // when
            val response = suggest(owner, account, "field" to "producer", "prefix" to " quín")

            // then
            response
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.values")
                .isEqualTo(listOf("Quinta do Crasto"))
        }
    }

    @Nested
    inner class Refused {
        @ParameterizedTest
        @ValueSource(strings = ["PRODUCER", "name", ""])
        fun `a field not one of the three is malformed on field`(field: String) {
            // given
            val (account, owner) = aSeller()

            // when
            val response = suggest(owner, account, "field" to field, "prefix" to "q")

            // then
            response.shouldBeMalformedOn("field")
        }

        @Test
        fun `a field left out is malformed on field`() {
            // given
            val (account, owner) = aSeller()

            // when
            val response = suggest(owner, account, "prefix" to "q")

            // then
            response.shouldBeMalformedOn("field")
        }

        @Test
        fun `a prefix left out is malformed on prefix`() {
            // given
            val (account, owner) = aSeller()

            // when
            val response = suggest(owner, account, "field" to "grape")

            // then
            response.shouldBeMalformedOn("prefix")
        }

        @Test
        fun `someone without cellar wines list, 403 access denied`() {
            // given
            val (account, _) = aSeller()
            val stranger = people.aPerson()

            // when
            val response = suggest(stranger, account, "field" to "grape", "prefix" to "t")

            // then
            response
                .expectStatus()
                .isForbidden
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("access.denied")
        }
    }

    private fun RestTestClient.ResponseSpec.shouldBeMalformedOn(field: String) {
        expectStatus()
            .isBadRequest
            .expectBody()
            .jsonPath("$.code")
            .isEqualTo("request.malformed")
            .jsonPath("$.errors[0].field")
            .isEqualTo(field)
            .jsonPath("$.errors[0].code")
            .isEqualTo("request.field.malformed")
    }

    private fun aSeller(): Pair<AccountId, TestPerson> {
        val account = accounts.anAccount(products = setOf(Module.CELLAR)).id
        return account to people.anOwner(account)
    }

    private fun suggest(
        person: TestPerson,
        account: AccountId,
        vararg params: Pair<String, String>,
    ): RestTestClient.ResponseSpec =
        client
            .get()
            .uri { builder ->
                params
                    .fold(
                        builder.path("/accounts/{accountId}/cellar/suggestions"),
                    ) { uri, (name, value) ->
                        uri.queryParam(name, value)
                    }.build(account.value)
            }.headers(signedIn.signedIn(person))
            .exchange()
}
