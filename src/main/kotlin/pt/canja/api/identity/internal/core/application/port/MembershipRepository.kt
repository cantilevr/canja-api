package pt.canja.api.identity.internal.core.application.port

import pt.canja.api.identity.internal.core.domain.Membership
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Email
import pt.canja.api.shared.PersonId

interface MembershipRepository {
    fun find(
        account: AccountId,
        person: PersonId,
    ): Membership?

    fun ownedAccountOf(person: PersonId): AccountId?

    fun accountsOf(person: PersonId): List<AccountId>

    fun ownersOf(accounts: Collection<AccountId>): Map<AccountId, List<Email>>

    fun insert(membership: Membership)
}
