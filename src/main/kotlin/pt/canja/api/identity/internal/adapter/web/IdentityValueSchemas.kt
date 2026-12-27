package pt.canja.api.identity.internal.adapter.web

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import pt.canja.api.identity.PersonName
import pt.canja.api.platform.web.ValueSchema

@Configuration
class IdentityValueSchemas {
    @Bean
    fun personNameSchema(): ValueSchema.Text =
        ValueSchema.Text("identity.person.name", minLength = 1, maxLength = PersonName.MAX)
}
