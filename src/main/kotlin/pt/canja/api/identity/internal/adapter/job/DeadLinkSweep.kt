package pt.canja.api.identity.internal.adapter.job

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.command.DeleteDeadLinks
import pt.canja.api.platform.command.Dispatcher

@Component
class DeadLinkSweep(
    private val dispatcher: Dispatcher,
) {
    @Scheduled(cron = "\${canja.links.sweep-dead-cron:0 45 3 * * *}", zone = "UTC")
    @SchedulerLock(name = "sweep-dead-links")
    fun run(): Int? = dispatcher.send(DeleteDeadLinks.Command)
}
