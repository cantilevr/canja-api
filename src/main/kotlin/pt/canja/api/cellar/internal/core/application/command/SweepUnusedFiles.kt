package pt.canja.api.cellar.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.service.WineReader
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.files.FileIntake
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Module
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class SweepUnusedFiles(
    private val reader: WineReader,
    private val files: FileIntake,
) : CommandUseCase<SweepUnusedFiles.Command, Unit> {
    override val permission = CellarPermissions.FILES_SWEEP

    override fun execute(input: Command) {
        val inUse = reader.filesInUse(input.account)
        files.delete(files.unused(input.account, Module.CELLAR, inUse))
    }

    data class Command(
        override val account: AccountId,
    ) : PlatformCommand<Unit>,
        ForAccount
}
