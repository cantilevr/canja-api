package pt.canja.api.account.internal.adapter.web

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import pt.canja.api.account.internal.core.application.service.LogoFiles
import pt.canja.api.account.internal.core.domain.AccountName
import pt.canja.api.account.internal.core.domain.PhoneNumber
import pt.canja.api.account.internal.core.domain.Products
import pt.canja.api.account.internal.core.domain.PublicAddress
import pt.canja.api.account.internal.core.domain.error.AccountErrors
import pt.canja.api.platform.web.ValueRules
import pt.canja.api.platform.web.ValueSchema

@Configuration
class AccountValueSchemas {
    @Bean
    fun accountNameSchema(): ValueSchema.Text =
        ValueSchema.Text("account.name", minLength = 1, maxLength = AccountName.MAX)

    @Bean
    fun whatsappSchema(): ValueSchema.Text =
        ValueSchema.Text("account.whatsapp", pattern = PhoneNumber.SPEC_PATTERN)

    @Bean
    fun addressSchema(): ValueSchema.Text =
        ValueSchema.Text(
            "account.address",
            pattern = PublicAddress.SPEC_PATTERN,
            codes =
                listOf(ValueRules.REQUIRED, ValueRules.INVALID)
                    .associateWith { AccountErrors.ADDRESS_INVALID },
        )

    @Bean
    fun productSchema(): ValueSchema.Text =
        ValueSchema.Text("account.product", values = Products.keys)

    @Bean
    fun logoContentTypeSchema(): ValueSchema.Text =
        ValueSchema.Text(
            "account.logo.content_type",
            values = LogoFiles.TYPES.map { it.mediaType },
            codes =
                mapOf(
                    ValueRules.REQUIRED to AccountErrors.LOGO_WRONG_TYPE,
                    ValueRules.INVALID to AccountErrors.LOGO_WRONG_TYPE,
                ),
        )

    @Bean
    fun logoSizeSchema(): ValueSchema.Number =
        ValueSchema.Number(
            "account.logo.size",
            maximum = LogoFiles.MAX_SIZE,
            codes = mapOf(ValueRules.TOO_LARGE to AccountErrors.LOGO_TOO_LARGE),
        )
}
