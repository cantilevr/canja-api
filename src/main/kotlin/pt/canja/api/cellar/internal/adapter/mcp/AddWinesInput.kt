package pt.canja.api.cellar.internal.adapter.mcp

import io.swagger.v3.oas.annotations.media.ArraySchema
import pt.canja.api.cellar.internal.adapter.web.AddWineRequest
import pt.canja.api.cellar.internal.core.application.command.AddWines

data class AddWinesInput(
    @field:ArraySchema(minItems = 1, maxItems = AddWines.MAX)
    val wines: List<AddWineRequest>,
)
