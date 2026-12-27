package pt.canja.api.notification.internal.core.application.permission

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import pt.canja.api.platform.security.DeclaredPermissions

@Configuration(proxyBeanMethods = false)
class NotificationPermissionsConfig {
    @Bean
    fun notificationPermissions(): DeclaredPermissions = NotificationPermissions
}
