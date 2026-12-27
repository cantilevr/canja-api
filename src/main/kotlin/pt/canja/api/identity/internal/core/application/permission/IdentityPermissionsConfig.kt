package pt.canja.api.identity.internal.core.application.permission

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import pt.canja.api.platform.security.DeclaredPermissions

@Configuration(proxyBeanMethods = false)
class IdentityPermissionsConfig {
    @Bean
    fun identityPermissions(): DeclaredPermissions = IdentityPermissions
}
