package pt.canja.api.platform.testing.fixtures.module

import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.boot.test.context.TestComponent
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.mcp.ToolDefinition
import pt.canja.api.platform.mcp.ToolHints
import pt.canja.api.platform.testing.fixtures.CallSeen
import pt.canja.api.shared.Language
import pt.canja.api.shared.Money
import kotlin.reflect.typeOf

@TestComponent
class AddWidgetTool(
    private val dispatcher: Dispatcher,
) : ToolDefinition<WidgetInput>(
        name = "account_add_widget",
        title = "Add a widget",
        description = "Adds a widget, labelled.",
        input = WidgetInput::class,
        output = typeOf<CallSeen>(),
        sends = TestCommand::class,
        hints = ToolHints(readOnly = false),
    ) {
    override fun run(input: WidgetInput): CallSeen =
        CallSeen.of(dispatcher.send(TestCommand(agentsAccount())))
}

data class WidgetInput(
    val label: String,
    val count: Int = 1,
    val price: Money? = null,
    @field:Schema(ref = "#/components/schemas/languages")
    val languages: List<Language>? = null,
)
