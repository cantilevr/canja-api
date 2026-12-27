package pt.canja.api.cellar.internal.adapter.web

import io.swagger.v3.oas.annotations.media.Schema
import pt.canja.api.cellar.internal.core.application.view.OfferView
import pt.canja.api.cellar.internal.core.application.view.WineView
import pt.canja.api.listing.TranslatedText
import pt.canja.api.shared.Money

data class WineResponse(
    val id: String,
    @field:Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    val producer: String?,
    @field:Schema(
        ref = "#/components/schemas/listing.name",
        requiredMode = Schema.RequiredMode.REQUIRED,
    )
    val name: Map<String, String>?,
    @field:Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    val region: String?,
    val grapes: List<String>,
    @field:Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    val vintage: Int?,
    @field:Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    val alcohol: Int?,
    @field:Schema(
        ref = "#/components/schemas/listing.description",
        requiredMode = Schema.RequiredMode.REQUIRED,
    )
    val notes: Map<String, String>?,
    val offers: List<OfferResponse>,
    @field:Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    val photoUrl: String?,
    @field:Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    val sheetUrl: String?,
    val status: String,
    val missing: List<String>,
    val version: Long,
) {
    companion object {
        fun of(view: WineView) =
            WineResponse(
                view.id.value.toString(),
                view.producer,
                textOf(view.name),
                view.region,
                view.grapes,
                view.vintage,
                view.alcohol,
                textOf(view.notes),
                view.offers.map(OfferResponse::of),
                view.photoUrl,
                view.sheetUrl,
                view.status.name,
                view.missing,
                view.version,
            )
    }
}

data class OfferResponse(
    val volumeMl: Int,
    val units: Int,
    @field:Schema(ref = "#/components/schemas/money")
    val price: Money,
) {
    companion object {
        fun of(view: OfferView) = OfferResponse(view.volumeMl, view.units, view.price)
    }
}

private fun textOf(text: TranslatedText?): Map<String, String>? =
    text?.values?.mapKeys { (language, _) -> language.key }
