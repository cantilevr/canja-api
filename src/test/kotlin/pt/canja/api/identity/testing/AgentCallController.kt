package pt.canja.api.identity.testing

import org.springframework.boot.test.context.TestComponent
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.platform.testing.fixtures.CallSeen

@RestController
@TestComponent
class AgentCallController {
    @GetMapping(OAUTH, WELL_KNOWN)
    fun call(): CallSeen = CallSeen.of(CurrentCall.get())

    companion object {
        const val OAUTH = "/oauth/fixture/call"
        const val WELL_KNOWN = "/.well-known/fixture/call"
    }
}
