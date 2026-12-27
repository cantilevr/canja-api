package pt.canja.api.platform.testing.fixtures.module

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Import
import pt.canja.api.platform.security.AgentActor
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.shared.AccountId

@TestConfiguration(proxyBeanMethods = false)
@Import(AddWidgetTool::class, AddTestWineTool::class, BreakWidgetTool::class, WaitWidgetTool::class)
class TestTools

internal fun agentsAccount(): AccountId = (CurrentCall.get().actor as AgentActor).account
