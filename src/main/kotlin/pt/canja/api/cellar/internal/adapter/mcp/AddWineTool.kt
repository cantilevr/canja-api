package pt.canja.api.cellar.internal.adapter.mcp

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.adapter.web.AddWineRequest
import pt.canja.api.cellar.internal.adapter.web.WineForm
import pt.canja.api.cellar.internal.adapter.web.WineResponse
import pt.canja.api.cellar.internal.core.application.command.AddWine
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.error.Fields
import pt.canja.api.platform.mcp.ToolDefinition
import pt.canja.api.platform.mcp.ToolHints
import pt.canja.api.platform.security.AgentActor
import pt.canja.api.platform.security.CurrentCall
import kotlin.reflect.typeOf

@Component
class AddWineTool(
    private val dispatcher: Dispatcher,
    private val form: WineForm,
) : ToolDefinition<AddWineRequest>(
        name = "cellar_add_wine",
        title = "Add a wine",
        description =
            "Add a wine to the account's catalogue. A wine the catalogue already has, the same " +
                "producer, vintage and a name alike, is refused as `cellar.wine.duplicate`, " +
                "naming it in `wine`: it's already there, so don't add it again. After a call " +
                "that failed or timed out, look for the wine with cellar_list_wines before " +
                "adding it again. Photos and technical sheets are added in Console. " + WINE_TERMS,
        input = AddWineRequest::class,
        output = typeOf<WineResponse>(),
        sends = AddWine.Command::class,
        hints = ToolHints(readOnly = false),
    ) {
    override fun run(input: AddWineRequest): WineResponse {
        val account = (CurrentCall.get().actor as AgentActor).account
        val fields = Fields()
        val facts = form.facts(fields, input)
        val listing = form.listing(fields, input)
        fields.orThrow()
        return WineResponse.of(dispatcher.send(AddWine.Command(account, facts, listing)))
    }
}
