package pt.canja.api.identity.internal.adapter.web

import org.junit.jupiter.api.Test
import pt.canja.api.identity.PersonName
import pt.canja.api.platform.testing.TextValueType

class IdentityValueSchemasTest {
    @Test
    fun `a person's name refuses with the codes its schema's rules name`() {
        // given
        val name = TextValueType(IdentityValueSchemas().personNameSchema(), PersonName::of)

        // when, then
        name.refusesWithItsSchemasCodes()
    }
}
