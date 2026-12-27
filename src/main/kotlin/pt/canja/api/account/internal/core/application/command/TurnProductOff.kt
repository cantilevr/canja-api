package pt.canja.api.account.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.account.internal.core.application.permission.AccountPermissions
import pt.canja.api.account.internal.core.application.service.AccountStore
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Module
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class TurnProductOff(
    private val store: AccountStore,
) : CommandUseCase<TurnProductOff.Command, Unit> {
    override val permission = AccountPermissions.PRODUCTS_TURN_OFF

    override fun execute(input: Command) = store.turnOff(input.account, input.product)

    data class Command(
        override val account: AccountId,
        val product: Module,
    ) : PlatformCommand<Unit>,
        ForAccount
}
