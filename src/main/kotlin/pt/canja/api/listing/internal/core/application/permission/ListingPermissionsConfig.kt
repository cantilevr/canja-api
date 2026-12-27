package pt.canja.api.listing.internal.core.application.permission

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import pt.canja.api.platform.security.DeclaredPermissions

@Configuration(proxyBeanMethods = false)
class ListingPermissionsConfig {
    @Bean
    fun listingPermissions(): DeclaredPermissions = ListingPermissions
}
