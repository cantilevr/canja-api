package pt.canja.api.cellar.internal.core.application.permission

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import pt.canja.api.platform.security.DeclaredPermissions

@Configuration(proxyBeanMethods = false)
class CellarPermissionsConfig {
    @Bean
    fun cellarPermissions(): DeclaredPermissions = CellarPermissions
}
