package pt.canja.api.cellar.internal.adapter.mcp

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.command.RemoveWine
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.mcp.NoOutput
import pt.canja.api.platform.mcp.ToolDefinition
import pt.canja.api.platform.mcp.ToolHints
import pt.canja.api.platform.security.AgentActor
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.shared.ListingId
import kotlin.reflect.typeOf

@Component
class RemoveWineTool(
    private val dispatcher: Dispatcher,
) : ToolDefinition<WineVersionInput>(
        name = "cellar_remove_wine",
        title = "Remove a wine",
        description =
            "Remove a wine of the account's catalogue, a draft or published, with its offers, " +
                "texts, photo and technical sheet, by its `wineId`, with the `version` " +
                "cellar_get_wine answered. It can't be undone, so ask the seller first. A wine " +
                "the catalogue doesn't have is refused as `cellar.wine.not_found`: removed " +
                "already, perhaps by this very call, or never there, so look for it with " +
                "cellar_list_wines before telling the seller it's gone. A stale version is " +
                "refused as `conflict.stale`: the wine changed since you read it, so read it " +
                "again before removing it. Photos and technical sheets are handled only in " +
                "Console.",
        input = WineVersionInput::class,
        output = typeOf<NoOutput>(),
        sends = RemoveWine.Command::class,
        hints = ToolHints(readOnly = false, destructive = true, idempotent = true),
    ) {
    override fun run(input: WineVersionInput): NoOutput {
        val account = (CurrentCall.get().actor as AgentActor).account
        dispatcher.send(RemoveWine.Command(account, ListingId(input.wineId), input.version))
        return NoOutput
    }
}
