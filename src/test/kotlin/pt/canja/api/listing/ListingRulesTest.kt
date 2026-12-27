package pt.canja.api.listing

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import pt.canja.api.listing.internal.core.domain.Listing
import pt.canja.api.listing.internal.core.domain.error.ListingErrors
import java.lang.reflect.Modifier

class ListingRulesTest {
    @Test
    fun `the codes are every code listing refuses with`() {
        // when
        val codes = constants(ListingCodes)

        // then
        codes shouldBe constants(ListingErrors)
    }

    @Test
    fun `the rules are the domain's limits`() {
        // when, then
        ListingRules.NAME_MAX shouldBe Listing.NAME_MAX
        ListingRules.DESCRIPTION_MAX shouldBe Listing.DESCRIPTION_MAX
        ListingRules.OFFERS_MAX shouldBe Listing.OFFERS_MAX
    }

    private fun constants(holder: Any): Map<String, Any?> =
        holder.javaClass.declaredFields
            .filter {
                Modifier.isStatic(it.modifiers) &&
                    it.type == String::class.java
            }.associate { it.name to it.get(null) }
}
