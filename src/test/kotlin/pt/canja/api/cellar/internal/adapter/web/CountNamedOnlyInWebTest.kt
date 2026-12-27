package pt.canja.api.cellar.internal.adapter.web

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.client.RestTestClient
import pt.canja.api.account.testing.AccountBuilder
import pt.canja.api.account.testing.AccountFixtures
import pt.canja.api.cellar.testing.CellarFixtures
import pt.canja.api.cellar.testing.WineBuilder
import pt.canja.api.identity.testing.IdentityFixtures
import pt.canja.api.identity.testing.PersonBuilder
import pt.canja.api.identity.testing.SessionBuilder
import pt.canja.api.identity.testing.TestPerson
import pt.canja.api.platform.testing.WebTest
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Language.EN
import pt.canja.api.shared.Language.PT
import pt.canja.api.shared.Languages
import pt.canja.api.shared.Module

@Import(AccountFixtures::class, IdentityFixtures::class, CellarFixtures::class)
class CountNamedOnlyInWebTest(
    client: RestTestClient,
    private val accounts: AccountBuilder,
    private val people: PersonBuilder,
    private val signedIn: SessionBuilder,
    private val wines: WineBuilder,
) : WebTest(client) {
    @Nested
    inner class `An owner` {
        @Test
        fun `answers 200 with how many published wines are named only in the language`() {
            // given
            val (account, owner) = aSeller()
            wines.aPublishedWine(account, name = wines.aText(EN to "Old Vines"))
            wines.aPublishedWine(account)

            // when
            val response = count(owner, account, "en")

            // then
            response
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.total")
                .isEqualTo(1)
        }
    }

    @Nested
    inner class Refused {
        @ParameterizedTest
        @ValueSource(strings = ["EN", "fr", ""])
        fun `a language other than pt or en is malformed on language`(language: String) {
            // given
            val (account, owner) = aSeller()

            // when
            val response = count(owner, account, language)

            // then
            response.shouldBeMalformedOn("language")
        }

        @Test
        fun `a language left out is malformed on language`() {
            // given
            val (account, owner) = aSeller()

            // when
            val response = count(owner, account, null)

            // then
            response.shouldBeMalformedOn("language")
        }

        @Test
        fun `someone without cellar wines list, 403 access denied`() {
            // given
            val (account, _) = aSeller()
            val stranger = people.aPerson()

            // when
            val response = count(stranger, account, "en")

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
        val account =
            accounts
                .anAccount(
                    products = setOf(Module.CELLAR),
                    languages = Languages.of(listOf(PT, EN)),
                ).id
        return account to people.anOwner(account)
    }

    private fun count(
        person: TestPerson,
        account: AccountId,
        language: String?,
    ): RestTestClient.ResponseSpec =
        client
            .get()
            .uri { builder ->
                builder
                    .path("/accounts/{accountId}/cellar/named-only-in")
                    .apply { language?.let { queryParam("language", it) } }
                    .build(account.value)
            }.headers(signedIn.signedIn(person))
            .exchange()
}
