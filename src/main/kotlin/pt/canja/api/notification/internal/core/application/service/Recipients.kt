package pt.canja.api.notification.internal.core.application.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.account.AccountApi
import pt.canja.api.identity.IdentityApi
import pt.canja.api.identity.PersonSummary
import pt.canja.api.platform.command.InAccount
import pt.canja.api.platform.command.OutsideAccount
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.PersonId

@Service
class Recipients(
    private val identity: IdentityApi,
    private val accounts: AccountApi,
) {
    @Transactional(readOnly = true)
    @OutsideAccount
    fun person(id: PersonId): PersonSummary = identity.person(id)

    @Transactional(readOnly = true)
    fun accountName(
        @InAccount account: AccountId,
    ): String = accounts.get(account).name
}
