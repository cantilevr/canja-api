package pt.canja.api.cellar.internal.adapter.mcp

import io.swagger.v3.oas.annotations.media.Schema
import pt.canja.api.cellar.internal.adapter.web.WineFiltersRequest
import pt.canja.api.platform.web.PageRequest

data class ListWinesInput(
    @field:Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    val filters: WineFiltersRequest = WineFiltersRequest(),
    val after: String? = null,
    @field:Schema(
        minimum = PageRequest.MIN_LIMIT.toString(),
        maximum = PageRequest.MAX_LIMIT.toString(),
        defaultValue = PageRequest.DEFAULT_LIMIT.toString(),
    )
    val limit: Int? = null,
    @field:Schema(defaultValue = "false")
    val count: Boolean? = null,
)
