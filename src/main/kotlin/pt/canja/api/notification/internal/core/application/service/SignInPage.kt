package pt.canja.api.notification.internal.core.application.service

import org.springframework.boot.context.properties.ConfigurationProperties
import java.net.URI

@ConfigurationProperties("canja.web")
data class SignInPage(
    val signInUrl: URI,
)
