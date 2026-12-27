package pt.canja.api.identity

import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Email
import pt.canja.api.shared.Language
import pt.canja.api.shared.MagicLinkId
import pt.canja.api.shared.PersonId

interface IdentityApi {
    fun accountOwnedBy(email: Email): AccountId?

    fun inviteOwner(
        account: AccountId,
        email: Email,
        name: PersonName?,
        language: Language,
    )

    fun accountsOf(person: PersonId): List<AccountId>

    fun ownersOf(accounts: Collection<AccountId>): Map<AccountId, List<Email>>

    fun person(id: PersonId): PersonSummary

    fun issueLink(link: MagicLinkId): IssuedLink?
}
