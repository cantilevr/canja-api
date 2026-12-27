package pt.canja.api.platform.testing.fixtures

import org.springframework.boot.test.context.TestComponent
import pt.canja.api.platform.testing.fixtures.module.Hearings
import pt.canja.api.platform.testing.fixtures.module.WidgetListener
import pt.canja.api.platform.testing.fixtures.module.WidgetPublisher

@TestComponent
class EventBench(
    val hearings: Hearings,
    val rows: EventRows,
    val publisher: WidgetPublisher,
    val listener: WidgetListener,
)
