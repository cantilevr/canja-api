package pt.canja.api.identity.internal.adapter.job

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.command.DeleteEndedSessions
import pt.canja.api.platform.command.Dispatcher

@Component
class EndedSessionSweep(
    private val dispatcher: Dispatcher,
) {
    @Scheduled(cron = "\${canja.sessions.sweep-ended-cron:0 0 4 * * *}", zone = "UTC")
    @SchedulerLock(name = "sweep-ended-sessions")
    fun run(): Int? = dispatcher.send(DeleteEndedSessions.Command)
}
