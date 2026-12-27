package pt.canja.api.identity.internal.core.application.query

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.Import
import pt.canja.api.identity.internal.core.application.view.MeView
import pt.canja.api.identity.testing.IdentityFixtures
import pt.canja.api.identity.testing.PersonBuilder
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.error.Unauthenticated
import pt.canja.api.platform.security.AnonymousActor
import pt.canja.api.platform.testing.UseCaseTest
import pt.canja.api.shared.Language
import java.time.Clock

@Import(IdentityFixtures::class)
class GetMeTest(
    dispatcher: Dispatcher,
    clock: Clock,
    private val people: PersonBuilder,
) : UseCaseTest(dispatcher, clock) {
    @Test
    fun `answers the person who asks`() {
        // given
        val person = people.aPerson(language = Language.EN)

        // when
        val me = ask(GetMe.Query(person.person.id), by = person.actor)

        // then
        me shouldBe
            MeView(person.person.id, person.person.name.value, person.person.email, Language.EN)
    }

    @Test
    fun `refuses the anonymous actor`() {
        // given
        val person = people.aPerson()

        // when / then
        shouldThrow<Unauthenticated> { ask(GetMe.Query(person.person.id), by = AnonymousActor) }
    }
}
