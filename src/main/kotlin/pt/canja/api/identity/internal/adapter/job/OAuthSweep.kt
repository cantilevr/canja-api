package pt.canja.api.identity.internal.adapter.job

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.command.DeleteDeadOAuthData
import pt.canja.api.identity.internal.core.application.command.DeleteEndedConnections
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.jobs.AccountDirectory

@Component
class OAuthSweep(
    private val dispatcher: Dispatcher,
    private val accounts: AccountDirectory,
) {
    @Scheduled(cron = "\${canja.oauth.sweep-cron:0 0 5 * * *}", zone = "UTC")
    @SchedulerLock(name = "sweep-oauth")
    fun run(): Int? {
        val dead = dispatcher.send(DeleteDeadOAuthData.Command)
        val ended =
            accounts.openAccounts().sumOf {
                dispatcher.send(
                    DeleteEndedConnections.Command(it),
                )
            }
        return dead + ended
    }
}
