package pt.canja.api.platform.command

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import pt.canja.api.platform.jobs.AccountDirectory
import java.time.Clock
import java.time.Duration

@Component
class DeleteOldCommands(
    private val accounts: AccountDirectory,
    private val log: CommandLog,
    private val clock: Clock,
) {
    @Scheduled(cron = "\${canja.commands.delete-old-cron:0 15 3 * * *}", zone = "UTC")
    @SchedulerLock(name = "delete-old-commands")
    fun run(): Int? {
        val before = clock.instant().minus(KEPT)
        return accounts.openAccounts().sumOf { log.deleteOld(it, before) }
    }

    companion object {
        val KEPT: Duration = Duration.ofDays(90)
    }
}
