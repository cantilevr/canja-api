package pt.canja.api.platform.testing.fixtures.module

import org.springframework.boot.test.context.TestComponent
import pt.canja.api.platform.error.PlatformErrors
import pt.canja.api.platform.error.TryLater
import pt.canja.api.platform.mcp.NoInput
import pt.canja.api.platform.mcp.ToolDefinition
import pt.canja.api.platform.mcp.ToolHints
import pt.canja.api.platform.testing.fixtures.CallSeen
import java.time.Duration
import kotlin.reflect.typeOf

@TestComponent
class WaitWidgetTool :
    ToolDefinition<NoInput>(
        name = "account_wait_widget",
        title = "Wait for a widget",
        description = "Always asks to try later.",
        input = NoInput::class,
        output = typeOf<CallSeen>(),
        sends = TestCommand::class,
        hints = ToolHints(readOnly = false),
    ) {
    override fun run(input: NoInput): CallSeen =
        throw TryLater(PlatformErrors.REQUEST_TOO_MANY, Duration.ofMillis(1_500))
}
