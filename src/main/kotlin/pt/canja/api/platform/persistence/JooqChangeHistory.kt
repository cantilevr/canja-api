package pt.canja.api.platform.persistence

import org.jooq.DSLContext
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import pt.canja.api.platform.command.InAccount
import pt.canja.api.shared.AccountId
import java.util.UUID

@Component
class JooqChangeHistory(
    private val db: DSLContext,
) : ChangeHistory {
    @Transactional(propagation = Propagation.MANDATORY)
    override fun erase(
        @InAccount account: AccountId,
        table: String,
        ids: Collection<UUID>,
    ): Int =
        db
            .fetchSingle("select platform.erase_changes(?, ?::uuid[])", table, ids.toTypedArray())
            .get(0, Int::class.java)
}
