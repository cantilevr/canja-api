package pt.canja.api.notification.internal.adapter

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration
import pt.canja.api.notification.internal.core.application.service.SignInPage

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(EmailSettings::class, SignInPage::class)
class EmailConfig
