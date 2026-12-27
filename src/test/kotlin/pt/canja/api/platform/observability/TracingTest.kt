package pt.canja.api.platform.observability

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.micrometer.tracing.Tracer
import io.opentelemetry.sdk.trace.data.SpanData
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import pt.canja.api.platform.testing.IntegrationTest
import pt.canja.api.platform.testing.fixtures.Spans
import pt.canja.api.platform.testing.fixtures.WebFixtures
import pt.canja.api.platform.web.Http
import java.util.UUID

@IntegrationTest
@SpringBootTest(webEnvironment = RANDOM_PORT)
@Import(WebFixtures::class)
class TracingTest(
    @LocalServerPort port: Int,
    private val spans: Spans,
    private val tracer: Tracer,
    private val jdbc: JdbcTemplate,
) {
    private val http = Http(port)

    @Test
    fun `a health check makes no spans`() {
        // given
        val before = spans.count()

        // when
        http.get("/health")

        // then
        spans.since(before).filter { it.isFor("/health") }.shouldBeEmpty()
    }

    @Test
    fun `a request is one trace, with no security spans in it`() {
        // when
        val response = http.get("/fixture/things/${UUID.randomUUID()}")

        // then
        val traceId = response.headers().firstValue(TraceIdFilter.HEADER).orElseThrow()
        val names = spans.inTrace(traceId).map { it.name }
        names shouldHaveSize 1
        names.single().startsWith("http get") shouldBe true
    }

    @Test
    fun `each SQL statement is a span in the trace that ran it`() {
        // given
        val span = tracer.nextSpan().name("test").start()

        // when
        tracer.withSpan(span).use { jdbc.queryForObject("select 1", Int::class.java) }
        span.end()

        // then
        val names = spans.inTrace(span.context().traceId()).map { it.name }
        names shouldContain "query"
    }
}

private fun SpanData.isFor(path: String) =
    name.contains(path) || attributes.asMap().values.any { it.toString() == path }
