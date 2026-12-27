package pt.canja.api.listing.testing

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Import
import pt.canja.api.platform.testing.fixtures.InCommand

@TestConfiguration(proxyBeanMethods = false)
@Import(ListingBuilder::class, ListingRows::class, InCommand::class)
class ListingFixtures
