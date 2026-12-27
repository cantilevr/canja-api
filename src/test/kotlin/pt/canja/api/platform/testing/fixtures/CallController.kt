package pt.canja.api.platform.testing.fixtures

import org.springframework.boot.test.context.TestComponent
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import pt.canja.api.platform.security.CurrentCall

@RestController
@TestComponent
class CallController {
    @GetMapping("/fixture/call")
    fun call(): CallSeen = CallSeen.of(CurrentCall.get())
}

data class CallSeen(
    val actor: String,
    val commandId: String?,
    val occurredAt: String,
) {
    companion object {
        fun of(call: CurrentCall) =
            CallSeen(
                call.actor.toString(),
                call.commandId?.value?.toString(),
                call.occurredAt.toString(),
            )
    }
}
