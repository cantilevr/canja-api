package pt.canja.api.cellar.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.service.WineStore
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Language
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class UnpublishUnnamed(
    private val store: WineStore,
) : CommandUseCase<UnpublishUnnamed.Command, Int> {
    override val permission = CellarPermissions.WINES_UNPUBLISH_UNNAMED

    override fun execute(input: Command): Int = store.unpublishUnnamed(input.account, input.removed)

    data class Command(
        override val account: AccountId,
        val removed: List<Language>,
    ) : PlatformCommand<Int>,
        ForAccount
}
