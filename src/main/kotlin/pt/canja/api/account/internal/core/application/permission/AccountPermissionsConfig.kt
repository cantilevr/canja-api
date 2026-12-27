package pt.canja.api.account.internal.core.application.permission

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import pt.canja.api.platform.security.DeclaredPermissions

@Configuration(proxyBeanMethods = false)
class AccountPermissionsConfig {
    @Bean
    fun accountPermissions(): DeclaredPermissions = AccountPermissions
}
