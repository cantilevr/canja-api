package pt.canja.api.cellar.internal.core.application.view

import pt.canja.api.cellar.internal.core.application.port.WineFilters
import pt.canja.api.cellar.internal.core.application.service.Seller
import pt.canja.api.shared.Languages

data class SellerView(
    val name: String,
    val logoUrl: String?,
    val whatsapp: String?,
    val languages: Languages,
    val filters: WineFilters,
) {
    companion object {
        fun from(
            seller: Seller,
            filters: WineFilters,
        ): SellerView =
            SellerView(
                seller.details.name,
                seller.details.logoUrl,
                seller.details.whatsapp,
                seller.details.languages,
                filters,
            )
    }
}
