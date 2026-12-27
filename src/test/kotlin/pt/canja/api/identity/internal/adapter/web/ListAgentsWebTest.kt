package pt.canja.api.identity.internal.adapter.web

import org.junit.jupiter.api.Test
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.client.RestTestClient
import pt.canja.api.account.testing.AccountBuilder
import pt.canja.api.account.testing.AccountFixtures
import pt.canja.api.identity.internal.core.domain.ClientName
import pt.canja.api.identity.internal.core.domain.PersonName
import pt.canja.api.identity.internal.core.domain.RedirectUri
import pt.canja.api.identity.testing.AgentBuilder
import pt.canja.api.identity.testing.IdentityFixtures
import pt.canja.api.identity.testing.PersonBuilder
import pt.canja.api.identity.testing.SessionBuilder
import pt.canja.api.platform.testing.WebTest

@Import(IdentityFixtures::class, AccountFixtures::class)
class ListAgentsWebTest(
    client: RestTestClient,
    private val accounts: AccountBuilder,
    private val people: PersonBuilder,
    private val signedIn: SessionBuilder,
    private val agents: AgentBuilder,
) : WebTest(client) {
    private val account by lazy { accounts.anAccount().id }

    @Test
    fun `answers 200 with each agent, who connected it, when, and when it was last used`() {
        // given
        val owner = people.anOwner(account)
        val ana = people.aPerson(name = PersonName.of("Ana"))
        people.makeOwner(account, ana)
        val claude =
            agents.aClient(
                redirectUris = listOf(RedirectUri.of("https://claude.ai/api/mcp/auth_callback")),
                name = ClientName.of("Claude"),
            )
        val agent = agents.aConnection(account, ana, claude)

        // when
        val response =
            client
                .get()
                .uri(AGENTS, account.value)
                .headers(signedIn.signedIn(owner))
                .exchange()

        // then
        val connection = agent.connection
        val personId =
            ana.person.id.value
                .toString()
        response
            .expectStatus()
            .isOk
            .expectBody()
            .jsonPath("$.length()")
            .isEqualTo(1)
            .jsonPath("$[0].id")
            .isEqualTo(connection.id.value.toString())
            .jsonPath("$[0].clientName")
            .isEqualTo("Claude")
            .jsonPath("$[0].redirectHost")
            .isEqualTo("claude.ai")
            .jsonPath("$[0].personId")
            .isEqualTo(personId)
            .jsonPath("$[0].personName")
            .isEqualTo("Ana")
            .jsonPath("$[0].connectedAt")
            .isEqualTo(connection.createdAt.toString())
            .jsonPath("$[0].lastUsedAt")
            .isEqualTo(connection.createdAt.toString())
    }

    @Test
    fun `answers 401 without a session`() {
        client
            .get()
            .uri(AGENTS, account.value)
            .exchange()
            .expectStatus()
            .isUnauthorized
    }

    @Test
    fun `answers 403 to someone who isn't an owner there`() {
        client
            .get()
            .uri(AGENTS, account.value)
            .headers(signedIn.signedIn(people.aPerson()))
            .exchange()
            .expectStatus()
            .isForbidden
    }

    private companion object {
        const val AGENTS = "/accounts/{accountId}/identity/agents"
    }
}
