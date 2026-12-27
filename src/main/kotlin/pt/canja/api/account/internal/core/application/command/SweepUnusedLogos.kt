package pt.canja.api.account.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.account.internal.core.application.permission.AccountPermissions
import pt.canja.api.account.internal.core.application.service.AccountReader
import pt.canja.api.account.internal.core.application.service.LogoFiles
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.shared.AccountId
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class SweepUnusedLogos(
    private val reader: AccountReader,
    private val logos: LogoFiles,
) : CommandUseCase<SweepUnusedLogos.Command, Unit> {
    override val permission = AccountPermissions.LOGOS_SWEEP

    override fun execute(input: Command) {
        val current = reader.get(input.account).logo
        logos.delete(logos.unused(input.account, current))
    }

    data class Command(
        override val account: AccountId,
    ) : PlatformCommand<Unit>,
        ForAccount
}
