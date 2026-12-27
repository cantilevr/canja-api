package pt.canja.api.platform.files

import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Module
import java.util.UUID

object FileKeys {
    fun pending(account: AccountId) = FileKey("${pendingPrefix(account)}${UUID.randomUUID()}")

    fun final(
        account: AccountId,
        module: Module,
        type: FileType,
    ) = FileKey("${prefix(account, module)}${UUID.randomUUID()}.${type.extension}")

    fun pendingPrefix(account: AccountId) = "pending/accounts/${account.value}/"

    fun prefix(
        account: AccountId,
        module: Module,
    ) = "accounts/${account.value}/${module.key}/"
}
