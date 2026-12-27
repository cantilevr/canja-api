package pt.canja.api.identity.testing

import org.springframework.boot.test.context.TestComponent
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import pt.canja.api.identity.internal.adapter.security.ApiKeyFilter
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.platform.testing.fixtures.CallSeen

object AdminKey {
    const val HEADER = ApiKeyFilter.HEADER
    const val VALUE = "canja-test-admin-key"
    const val HASH = "682e484a4b17a182e7cabab7e9d05cf19fcfedbb25780b3144dbd4ccb825e49f"
}

@RestController
@TestComponent
class AdminCallController {
    @GetMapping(PATH)
    fun call(): CallSeen = CallSeen.of(CurrentCall.get())

    companion object {
        const val PATH = "/admin/fixture/call"
    }
}
