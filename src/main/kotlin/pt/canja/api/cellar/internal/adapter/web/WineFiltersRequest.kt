package pt.canja.api.cellar.internal.adapter.web

import pt.canja.api.cellar.internal.core.application.port.WineQuery
import pt.canja.api.cellar.internal.core.domain.WineStatus

data class WineFiltersRequest(
    val status: WineStatus? = null,
    val producer: String? = null,
    val region: String? = null,
    val grape: String? = null,
) {
    fun query() = WineQuery(status, producer.trimmed(), region.trimmed(), grape.trimmed())

    private fun String?.trimmed(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
}
