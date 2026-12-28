package pt.canja.api.account.internal.adapter.mcp

import org.springframework.stereotype.Component
import pt.canja.api.account.internal.adapter.web.AccountResponse
import pt.canja.api.account.internal.core.application.query.GetAccount
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.mcp.NoInput
import pt.canja.api.platform.mcp.ToolDefinition
import pt.canja.api.platform.mcp.ToolHints
import pt.canja.api.platform.security.AgentActor
import pt.canja.api.platform.security.CurrentCall
import kotlin.reflect.typeOf

@Component
class GetAccountTool(
    private val dispatcher: Dispatcher,
) : ToolDefinition<NoInput>(
        name = "account_get_account",
        title = "Read the account",
        description =
            "Read the Canja account you're connected to: its name, its languages (the first is " +
                "its main one, and any text you write, such as a wine's name, may be in these " +
                "only), the products it has on, and the permissions you hold in it. Call it first.",
        input = NoInput::class,
        output = typeOf<AccountResponse>(),
        sends = GetAccount.Query::class,
        hints = ToolHints(readOnly = true),
    ) {
    override fun run(input: NoInput): AccountResponse {
        val account = (CurrentCall.get().actor as AgentActor).account
        return AccountResponse.of(dispatcher.ask(GetAccount.Query(account)))
    }
}
