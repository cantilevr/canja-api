package pt.canja.api.cellar.internal.adapter.mcp

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.adapter.web.WineResponse
import pt.canja.api.cellar.internal.core.application.command.UnpublishWine
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.mcp.ToolDefinition
import pt.canja.api.platform.mcp.ToolHints
import pt.canja.api.platform.security.AgentActor
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.shared.ListingId
import kotlin.reflect.typeOf

@Component
class UnpublishWineTool(
    private val dispatcher: Dispatcher,
) : ToolDefinition<WineVersionInput>(
        name = "cellar_unpublish_wine",
        title = "Unpublish a wine",
        description =
            "Take a published wine of the account's catalogue off the seller's shared link, " +
                "back to a draft, keeping everything, by its `wineId`, with the `version` " +
                "cellar_get_wine answered: to hide a wine that's sold out. Unpublishing a draft " +
                "changes nothing. A stale version is refused as `conflict.stale`: the wine " +
                "changed since you read it, perhaps by this very call, so read it again before " +
                "unpublishing it again. Photos and technical sheets are kept in Console.",
        input = WineVersionInput::class,
        output = typeOf<WineResponse>(),
        sends = UnpublishWine.Command::class,
        hints = ToolHints(readOnly = false, idempotent = true),
    ) {
    override fun run(input: WineVersionInput): WineResponse {
        val account = (CurrentCall.get().actor as AgentActor).account
        return WineResponse.of(
            dispatcher.send(UnpublishWine.Command(account, ListingId(input.wineId), input.version)),
        )
    }
}
