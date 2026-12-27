package pt.canja.api.platform.testing

import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.client.RestTestClient
import pt.canja.api.platform.testing.fixtures.FakeFileStore
import pt.canja.api.platform.testing.fixtures.TestClock
import pt.canja.api.platform.testing.fixtures.TestDatabase

@IntegrationTest
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(TestDatabase::class, TestClock::class, FakeFileStore::class)
open class WebTest(
    protected val client: RestTestClient,
)
