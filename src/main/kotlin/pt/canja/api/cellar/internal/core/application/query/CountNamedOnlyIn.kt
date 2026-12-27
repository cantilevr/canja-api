package pt.canja.api.cellar.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.service.WineReader
import pt.canja.api.platform.command.ForAccount
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Language
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class CountNamedOnlyIn(
    private val reader: WineReader,
) : QueryUseCase<CountNamedOnlyIn.Query, Long> {
    override val permission = CellarPermissions.WINES_LIST

    override fun execute(input: Query): Long =
        reader.countNamedOnlyIn(input.account, input.language)

    data class Query(
        override val account: AccountId,
        val language: Language,
    ) : PlatformQuery<Long>,
        ForAccount
}
