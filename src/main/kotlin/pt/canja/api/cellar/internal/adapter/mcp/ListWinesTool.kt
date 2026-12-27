package pt.canja.api.cellar.internal.adapter.mcp

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.adapter.web.WineResponse
import pt.canja.api.cellar.internal.core.application.query.ListWines
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.mcp.ToolDefinition
import pt.canja.api.platform.mcp.ToolHints
import pt.canja.api.platform.security.AgentActor
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.platform.web.PageResponse
import kotlin.reflect.typeOf

@Component
class ListWinesTool(
    private val dispatcher: Dispatcher,
) : ToolDefinition<ListWinesInput>(
        name = "cellar_list_wines",
        title = "List the wines",
        description =
            "List the wines of the account's catalogue, drafts and published, a page at a time, " +
                "sorted by producer, region and vintage. Each filter, `status`, `producer`, " +
                "`region` and `grape`, matches a whole value, case and accents ignored; leave " +
                "them out for every wine. Pass the answer's `next` as `after` for the next " +
                "page, with the same filters; `count` true adds the `total`. " + WINE_TERMS,
        input = ListWinesInput::class,
        output = typeOf<PageResponse<WineResponse>>(),
        sends = ListWines.Query::class,
        hints = ToolHints(readOnly = true),
    ) {
    override fun run(input: ListWinesInput): PageResponse<WineResponse> {
        val account = (CurrentCall.get().actor as AgentActor).account
        return PageResponse.of(
            dispatcher.ask(
                ListWines.Query(
                    account,
                    PageRequest.of(input.after, input.limit, input.count ?: false),
                    input.filters.query(),
                ),
            ),
            WineResponse::of,
        )
    }
}
