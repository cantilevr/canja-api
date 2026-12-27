package pt.canja.api.cellar.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.service.WineStore
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.ListingId
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class RemoveWine(
    private val store: WineStore,
) : CommandUseCase<RemoveWine.Command, Unit> {
    override val permission = CellarPermissions.WINES_REMOVE

    override fun execute(input: Command) = store.remove(input.account, input.wine, input.version)

    data class Command(
        override val account: AccountId,
        val wine: ListingId,
        val version: Long,
    ) : PlatformCommand<Unit>,
        ForAccount
}
