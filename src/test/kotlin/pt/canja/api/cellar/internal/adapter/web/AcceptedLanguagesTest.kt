package pt.canja.api.cellar.internal.adapter.web

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import org.junit.jupiter.api.Test
import pt.canja.api.shared.Language.EN
import pt.canja.api.shared.Language.PT

class AcceptedLanguagesTest {
    @Test
    fun `reads the languages in order of q, each by its primary tag, once`() {
        // when
        val accepted = AcceptedLanguages.of("pt-PT;q=0.5, en-GB, en;q=0.9, fr;q=0.8")

        // then
        accepted shouldContainExactly listOf(EN, PT)
    }

    @Test
    fun `leaves out a language with q 0, which isn't accepted`() {
        // when
        val accepted = AcceptedLanguages.of("en;q=0, pt;q=0.4")

        // then
        accepted shouldContainExactly listOf(PT)
    }

    @Test
    fun `reads none from a missing, blank, wildcard or unreadable header`() {
        // when, then
        AcceptedLanguages.of(null).shouldBeEmpty()
        AcceptedLanguages.of(" ").shouldBeEmpty()
        AcceptedLanguages.of("*").shouldBeEmpty()
        AcceptedLanguages.of("en;q=abc").shouldBeEmpty()
    }
}
