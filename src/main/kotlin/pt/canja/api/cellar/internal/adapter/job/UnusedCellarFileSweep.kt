package pt.canja.api.cellar.internal.adapter.job

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.command.SweepUnusedFiles
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.jobs.AccountDirectory

@Component
class UnusedCellarFileSweep(
    private val dispatcher: Dispatcher,
    private val accounts: AccountDirectory,
) {
    @Scheduled(cron = "\${canja.cellar-files.sweep-unused-cron:0 45 4 * * *}", zone = "UTC")
    @SchedulerLock(name = "sweep-unused-cellar-files")
    fun run() {
        accounts.openAccounts().forEach { dispatcher.send(SweepUnusedFiles.Command(it)) }
    }
}
