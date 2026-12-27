package pt.canja.api.cellar.internal.adapter.mcp

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.adapter.web.WineResponse
import pt.canja.api.cellar.internal.core.application.query.GetWine
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.mcp.ToolDefinition
import pt.canja.api.platform.mcp.ToolHints
import pt.canja.api.platform.security.AgentActor
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.shared.ListingId
import kotlin.reflect.typeOf

@Component
class GetWineTool(
    private val dispatcher: Dispatcher,
) : ToolDefinition<GetWineInput>(
        name = "cellar_get_wine",
        title = "Read a wine",
        description =
            "Read one wine of the account's catalogue, a draft or published, by its `id` as " +
                "cellar_list_wines answers it, with its offers and its `version`. " + WINE_TERMS,
        input = GetWineInput::class,
        output = typeOf<WineResponse>(),
        sends = GetWine.Query::class,
        hints = ToolHints(readOnly = true),
    ) {
    override fun run(input: GetWineInput): WineResponse {
        val account = (CurrentCall.get().actor as AgentActor).account
        return WineResponse.of(dispatcher.ask(GetWine.Query(account, ListingId(input.wineId))))
    }
}
