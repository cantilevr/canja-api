package pt.canja.api.platform.testing.fixtures.module

import org.springframework.boot.test.context.TestComponent
import pt.canja.api.platform.mcp.NoInput
import pt.canja.api.platform.mcp.ToolDefinition
import pt.canja.api.platform.mcp.ToolHints
import pt.canja.api.platform.testing.fixtures.CallSeen
import kotlin.reflect.typeOf

@TestComponent
class BreakWidgetTool :
    ToolDefinition<NoInput>(
        name = "account_break_widget",
        title = "Break a widget",
        description = "Always fails.",
        input = NoInput::class,
        output = typeOf<CallSeen>(),
        sends = TestCommand::class,
        hints = ToolHints(readOnly = false, destructive = true),
    ) {
    override fun run(input: NoInput): CallSeen = error("the tool broke")
}
