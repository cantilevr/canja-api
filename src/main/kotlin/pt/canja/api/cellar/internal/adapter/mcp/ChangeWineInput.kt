package pt.canja.api.cellar.internal.adapter.mcp

import pt.canja.api.cellar.internal.adapter.web.ChangeWineRequest
import java.util.UUID

data class ChangeWineInput(
    val wineId: UUID,
    val wine: ChangeWineRequest,
)
