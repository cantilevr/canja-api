package pt.canja.api.identity.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.identity.events.SignInLinkRequested
import pt.canja.api.identity.internal.core.application.port.MagicLinkRepository
import pt.canja.api.identity.internal.core.application.port.MembershipRepository
import pt.canja.api.identity.internal.core.application.port.PersonRepository
import pt.canja.api.identity.internal.core.domain.AuthorizationId
import pt.canja.api.identity.internal.core.domain.LinkPurpose
import pt.canja.api.identity.internal.core.domain.MagicLink
import pt.canja.api.identity.internal.core.domain.Membership
import pt.canja.api.identity.internal.core.domain.Person
import pt.canja.api.identity.internal.core.domain.PersonName
import pt.canja.api.identity.internal.core.domain.error.IdentityErrors
import pt.canja.api.platform.command.InAccount
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.platform.error.ErrorCode
import pt.canja.api.platform.error.FieldError
import pt.canja.api.platform.error.Invalid
import pt.canja.api.platform.error.TryLater
import pt.canja.api.platform.event.EventPublisher
import pt.canja.api.platform.web.Change
import pt.canja.api.platform.web.or
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Email
import pt.canja.api.shared.Language
import pt.canja.api.shared.MagicLinkId
import pt.canja.api.shared.PersonId
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.UUID
import pt.canja.api.identity.LinkPurpose as RequestedPurpose

@Service
class PersonStore(
    private val people: PersonRepository,
    private val memberships: MembershipRepository,
    private val links: MagicLinkRepository,
    private val events: EventPublisher,
    private val clock: Clock,
) {
    @Transactional
    @OutsideAccount
    fun requestSignInLink(
        email: Email,
        authorization: AuthorizationId?,
    ) {
        val person = people.lockByEmail(email) ?: refuseUnknown()
        val held = links.lockLinksOf(person.id)
        val now = clock.instant()
        refuseTooSoon(held, now)
        cancelOpen(held, now)
        val link = requestLink(person, LinkPurpose.SIGN_IN, now)
        publishRequested(
            person,
            link,
            RequestedPurpose.SIGN_IN,
            account = null,
            authorization = authorization?.value,
        )
    }

    private fun refuseUnknown(): Nothing =
        throw Invalid(listOf(FieldError(EMAIL_FIELD, ErrorCode(IdentityErrors.EMAIL_UNKNOWN))))

    private fun refuseTooSoon(
        held: List<MagicLink>,
        now: Instant,
    ) {
        val latest = held.filter { it.purpose == LinkPurpose.SIGN_IN }.maxOfOrNull { it.createdAt }
        val allowedAt = latest?.plus(SIGN_IN_INTERVAL) ?: return
        if (allowedAt.isAfter(now)) {
            val left = Duration.between(now, allowedAt)
            throw TryLater(
                IdentityErrors.LINK_TOO_SOON,
                left,
                mapOf("retryAfter" to TryLater.wholeSeconds(left)),
            )
        }
    }

    @Transactional
    @OutsideAccount
    fun changeLanguage(
        id: PersonId,
        language: Change<Language>,
    ): Person {
        val person = checkNotNull(people.lock(id)) { "$id doesn't exist" }
        if (person.changeLanguage(language.or(person.language))) {
            check(people.update(person)) { "$id changed while its language was being changed" }
        }
        return person
    }

    @Transactional
    fun inviteOwner(
        @InAccount account: AccountId,
        email: Email,
        name: PersonName?,
        language: Language,
    ) {
        val existing = people.lockByEmail(email)
        val held = existing?.let { links.lockLinksOf(it.id) }.orEmpty()
        val now = clock.instant()
        val person = existing ?: newPerson(email, name, language, now)
        ensureOwner(account, person, now)
        cancelOpen(held, now)
        val link = requestLink(person, LinkPurpose.INVITE, now)
        publishRequested(person, link, RequestedPurpose.INVITE, account, authorization = null)
    }

    private fun newPerson(
        email: Email,
        name: PersonName?,
        language: Language,
        now: Instant,
    ): Person = Person.create(name ?: refuseNoName(), email, language, now).also(people::insert)

    private fun refuseNoName(): Nothing =
        throw Invalid(listOf(FieldError(NAME_FIELD, ErrorCode(IdentityErrors.NAME_REQUIRED))))

    private fun ensureOwner(
        account: AccountId,
        person: Person,
        now: Instant,
    ) {
        if (memberships.find(account, person.id) == null) {
            memberships.insert(Membership.owner(account, person.id, now))
        }
    }

    private fun cancelOpen(
        held: List<MagicLink>,
        now: Instant,
    ) {
        held.filter { it.isOpen }.forEach { link ->
            link.cancel(now)
            check(links.update(link)) { "${link.id} changed while it was being cancelled" }
        }
    }

    private fun requestLink(
        person: Person,
        purpose: LinkPurpose,
        now: Instant,
    ): MagicLinkId = MagicLink.request(person.id, purpose, now).also(links::insert).id

    private fun publishRequested(
        person: Person,
        link: MagicLinkId,
        purpose: RequestedPurpose,
        account: AccountId?,
        authorization: UUID?,
    ) {
        events.publish(
            SignInLinkRequested(events.header(), person.id, link, purpose, account, authorization),
        )
    }

    private companion object {
        const val NAME_FIELD = "person.name"
        const val EMAIL_FIELD = "email"
        val SIGN_IN_INTERVAL: Duration = Duration.ofMinutes(1)
    }
}
