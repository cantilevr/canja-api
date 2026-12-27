package pt.canja.api.identity.testing

import org.springframework.boot.test.context.TestComponent
import org.springframework.http.HttpHeaders
import pt.canja.api.identity.IdentityApi
import pt.canja.api.identity.LinkPurpose
import pt.canja.api.identity.internal.adapter.security.SessionCookie
import pt.canja.api.identity.internal.core.application.port.SessionRepository
import pt.canja.api.identity.internal.core.application.service.SessionStore
import pt.canja.api.identity.internal.core.domain.Session
import pt.canja.api.identity.internal.core.domain.Token
import pt.canja.api.shared.MagicLinkId
import java.util.function.Consumer

@TestComponent
class SessionBuilder(
    private val people: PersonBuilder,
    private val identity: IdentityApi,
    private val store: SessionStore,
    private val sessions: SessionRepository,
) {
    fun signedIn(person: TestPerson): Consumer<HttpHeaders> = withCookie(signIn(person))

    fun signIn(
        person: TestPerson,
        userAgent: String = "canja-test",
    ): Token = store.signIn(aLiveLink(person).token, userAgent).token

    fun aLiveLink(
        person: TestPerson,
        purpose: LinkPurpose = LinkPurpose.SIGN_IN,
    ): LiveLink {
        val issued = checkNotNull(identity.issueLink(people.aRequestedLink(person, purpose)))
        return LiveLink(issued.link, Token(issued.token))
    }

    fun issueAgain(link: MagicLinkId): Token = Token(checkNotNull(identity.issueLink(link)).token)

    fun sessionOf(token: Token): Session = checkNotNull(sessions.findByTokenHash(token.hash()))

    data class LiveLink(
        val id: MagicLinkId,
        val token: Token,
    )

    companion object {
        fun withCookie(token: Token): Consumer<HttpHeaders> =
            Consumer { it.add(HttpHeaders.COOKIE, "${SessionCookie.NAME}=${token.value}") }
    }
}
