package pt.canja.api.identity.testing

import org.jooq.DSLContext
import org.springframework.boot.test.context.TestComponent
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.LinkPurpose
import pt.canja.api.identity.internal.adapter.persistence.jooq.tables.references.MEMBERSHIP
import pt.canja.api.identity.internal.core.application.port.MagicLinkRepository
import pt.canja.api.identity.internal.core.application.port.MembershipRepository
import pt.canja.api.identity.internal.core.application.port.PersonRepository
import pt.canja.api.identity.internal.core.domain.MagicLink
import pt.canja.api.identity.internal.core.domain.Membership
import pt.canja.api.identity.internal.core.domain.Person
import pt.canja.api.identity.internal.core.domain.PersonName
import pt.canja.api.platform.command.InAccount
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.platform.security.PersonActor
import pt.canja.api.platform.security.SessionId
import pt.canja.api.platform.testing.fixtures.module.FixtureCommand
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Email
import pt.canja.api.shared.Language
import pt.canja.api.shared.MagicLinkId
import java.time.Clock
import java.util.UUID
import pt.canja.api.identity.internal.core.domain.LinkPurpose as DomainPurpose

@TestComponent
class PersonBuilder(
    private val people: PersonRepository,
    private val memberships: MembershipRepository,
    private val links: MagicLinkRepository,
    private val command: FixtureCommand,
    private val clock: Clock,
    private val db: DSLContext,
) {
    @Transactional
    @OutsideAccount
    fun aPerson(
        email: Email = randomEmail(),
        name: PersonName = PersonName.of("Person ${UUID.randomUUID()}"),
        language: Language = Language.PT,
    ): TestPerson = TestPerson.of(insertPerson(email, name, language))

    @Transactional
    fun anOwner(
        @InAccount account: AccountId,
    ): TestPerson {
        val person =
            insertPerson(randomEmail(), PersonName.of("Owner ${UUID.randomUUID()}"), Language.PT)
        command.logUnlessRunning(account)
        memberships.insert(Membership.owner(account, person.id, now()))
        return TestPerson.of(person)
    }

    @Transactional
    fun makeOwner(
        @InAccount account: AccountId,
        person: TestPerson,
    ): Membership {
        command.logUnlessRunning(account)
        return Membership.owner(account, person.person.id, now()).also(memberships::insert)
    }

    @Transactional
    fun removeMembership(
        @InAccount account: AccountId,
        person: TestPerson,
    ) {
        command.logUnlessRunning(account)
        db
            .deleteFrom(MEMBERSHIP)
            .where(MEMBERSHIP.ACCOUNT_ID.eq(account.value))
            .and(MEMBERSHIP.PERSON_ID.eq(person.person.id.value))
            .execute()
    }

    @Transactional
    @OutsideAccount
    fun aRequestedLink(
        person: TestPerson,
        purpose: LinkPurpose = LinkPurpose.SIGN_IN,
    ): MagicLinkId =
        MagicLink.request(person.person.id, domainPurpose(purpose), now()).also(links::insert).id

    @Transactional
    @OutsideAccount
    fun cancelLink(link: MagicLinkId) {
        val open = checkNotNull(links.lock(link)) { "$link doesn't exist" }
        open.cancel(now())
        check(links.update(open)) { "$link changed while it was being cancelled" }
    }

    private fun domainPurpose(purpose: LinkPurpose): DomainPurpose =
        when (purpose) {
            LinkPurpose.SIGN_IN -> DomainPurpose.SIGN_IN
            LinkPurpose.INVITE -> DomainPurpose.INVITE
        }

    private fun insertPerson(
        email: Email,
        name: PersonName,
        language: Language,
    ): Person = Person.create(name, email, language, now()).also(people::insert)

    private fun now() = clock.instant()

    companion object {
        fun randomEmail(): Email = Email.of("${UUID.randomUUID()}@people.test")
    }
}

data class TestPerson(
    val person: Person,
    val actor: PersonActor,
) {
    companion object {
        fun of(person: Person) =
            TestPerson(person, PersonActor(person.id, SessionId(UUID.randomUUID())))
    }
}
