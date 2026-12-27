package pt.canja.api.cellar.internal.core.domain

import pt.canja.api.listing.QuantityUnit

object WineOffers {
    fun check(offers: List<WineOffer>) {
        offers.forEachIndexed { i, offer ->
            if (offer.quantity?.unit != QuantityUnit.ML) {
                error("A wine's offer $i has no quantity in millilitres")
            }
        }
    }
}
