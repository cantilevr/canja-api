package pt.canja.api.account.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.account.internal.core.application.permission.AccountPermissions
import pt.canja.api.account.internal.core.application.service.AccountReader
import pt.canja.api.account.internal.core.application.service.AccountStore
import pt.canja.api.account.internal.core.domain.AccountName
import pt.canja.api.account.internal.core.domain.error.AccountErrors
import pt.canja.api.identity.PersonName
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.error.ErrorCode
import pt.canja.api.platform.error.FieldError
import pt.canja.api.platform.error.Invalid
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Email
import pt.canja.api.shared.Language
import pt.canja.api.shared.Module
import java.time.Clock
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class InviteOwner(
    private val reader: AccountReader,
    private val store: AccountStore,
    private val clock: Clock,
) : CommandUseCase<InviteOwner.Command, InviteOwner.Invited> {
    override val permission = AccountPermissions.OWNERS_INVITE

    override fun execute(input: Command): Invited {
        val owned = reader.accountOwnedBy(input.email)
        if (owned == null && input.accountName == null) refuseNoAccountName()
        return store.invite(owned ?: AccountId.new(clock), input, expectsNew = owned == null)
    }

    private fun refuseNoAccountName(): Nothing =
        throw Invalid(
            listOf(FieldError(ACCOUNT_NAME_FIELD, ErrorCode(AccountErrors.NAME_REQUIRED))),
        )

    data class Command(
        val email: Email,
        val ownerName: PersonName?,
        val language: Language,
        val accountName: AccountName?,
        val products: Set<Module>,
    ) : PlatformCommand<Invited>

    data class Invited(
        val account: AccountId,
        val created: Boolean,
        val products: Set<Module>,
    )

    private companion object {
        const val ACCOUNT_NAME_FIELD = "account.name"
    }
}
