package pt.canja.api.identity.internal.adapter.security

import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import org.junit.jupiter.api.Test
import pt.canja.api.identity.internal.core.domain.Token

class SessionCookieTest {
    @Test
    fun `is set on the configured domain`() {
        // given
        val cookie = SessionCookie(".lumeserve.com")

        // when
        val opened = cookie.opened(Token.generate())
        val cleared = cookie.cleared()

        // then
        opened shouldContain "Domain=.lumeserve.com"
        cleared shouldContain "Domain=.lumeserve.com"
    }

    @Test
    fun `is host-only when no domain is configured`() {
        // given
        val cookie = SessionCookie(null)

        // when
        val opened = cookie.opened(Token.generate())

        // then
        opened shouldNotContain "Domain="
    }
}
