package pt.canja.api.platform.testing.fixtures.module

import org.springframework.boot.test.context.TestComponent
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.mcp.NoInput
import pt.canja.api.platform.mcp.ToolDefinition
import pt.canja.api.platform.mcp.ToolHints
import pt.canja.api.platform.testing.fixtures.CallSeen
import kotlin.reflect.typeOf

@TestComponent
class AddTestWineTool(
    private val dispatcher: Dispatcher,
) : ToolDefinition<NoInput>(
        name = "cellar_add_test_wine",
        title = "Add a test wine",
        description = "Adds a test wine.",
        input = NoInput::class,
        output = typeOf<CallSeen>(),
        sends = TestProductCommand::class,
        hints = ToolHints(readOnly = false),
    ) {
    override fun run(input: NoInput): CallSeen =
        CallSeen.of(dispatcher.send(TestProductCommand(agentsAccount())))
}
