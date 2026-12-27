package pt.canja.api.cellar.testing

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Import
import pt.canja.api.platform.testing.fixtures.InCommand

@TestConfiguration(proxyBeanMethods = false)
@Import(WineBuilder::class, WineRows::class, InCommand::class)
class CellarFixtures
