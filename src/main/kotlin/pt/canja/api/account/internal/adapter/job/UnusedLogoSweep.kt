package pt.canja.api.account.internal.adapter.job

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import pt.canja.api.account.internal.core.application.command.SweepUnusedLogos
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.jobs.AccountDirectory

@Component
class UnusedLogoSweep(
    private val dispatcher: Dispatcher,
    private val accounts: AccountDirectory,
) {
    @Scheduled(cron = "\${canja.logos.sweep-unused-cron:0 15 4 * * *}", zone = "UTC")
    @SchedulerLock(name = "sweep-unused-logos")
    fun run() {
        accounts.openAccounts().forEach { dispatcher.send(SweepUnusedLogos.Command(it)) }
    }
}
