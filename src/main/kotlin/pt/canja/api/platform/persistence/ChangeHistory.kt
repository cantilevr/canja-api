package pt.canja.api.platform.persistence

import pt.canja.api.shared.AccountId
import java.util.UUID

interface ChangeHistory {
    fun erase(
        account: AccountId,
        table: String,
        ids: Collection<UUID>,
    ): Int
}
