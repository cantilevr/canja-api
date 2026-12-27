package pt.canja.api.cellar.internal.core.application.query

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.permission.CellarPermissions
import pt.canja.api.cellar.internal.core.application.service.SellerReader
import pt.canja.api.cellar.internal.core.application.service.WineReader
import pt.canja.api.cellar.internal.core.application.view.SellerView
import pt.canja.api.cellar.internal.core.domain.error.CellarErrors
import pt.canja.api.platform.command.QueryUseCase
import pt.canja.api.platform.error.NotFound
import pt.canja.api.platform.command.Query as PlatformQuery

@Component
class GetSeller(
    private val sellers: SellerReader,
    private val wines: WineReader,
) : QueryUseCase<GetSeller.Query, SellerView> {
    override val permission = CellarPermissions.SELLERS_VIEW

    override fun execute(input: Query): SellerView {
        val seller = sellers.resolve(input.address) ?: throw NotFound(CellarErrors.SELLER_NOT_FOUND)
        return SellerView.from(seller, wines.filters(seller.account))
    }

    data class Query(
        val address: String,
    ) : PlatformQuery<SellerView>
}
