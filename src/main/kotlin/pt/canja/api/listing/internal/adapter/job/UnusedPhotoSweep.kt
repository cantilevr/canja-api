package pt.canja.api.listing.internal.adapter.job

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import pt.canja.api.listing.internal.core.application.command.SweepUnusedPhotos
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.jobs.AccountDirectory

@Component
class UnusedPhotoSweep(
    private val dispatcher: Dispatcher,
    private val accounts: AccountDirectory,
) {
    @Scheduled(cron = "\${canja.photos.sweep-unused-cron:0 30 4 * * *}", zone = "UTC")
    @SchedulerLock(name = "sweep-unused-photos")
    fun run() {
        accounts.openAccounts().forEach { dispatcher.send(SweepUnusedPhotos.Command(it)) }
    }
}
