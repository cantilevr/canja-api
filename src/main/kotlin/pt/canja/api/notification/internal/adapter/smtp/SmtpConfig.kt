package pt.canja.api.notification.internal.adapter.smtp

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.mail.javamail.JavaMailSender
import pt.canja.api.notification.internal.adapter.EmailSettings
import pt.canja.api.platform.observability.OutsideCalls

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "canja.email", name = ["sender"], havingValue = "smtp")
class SmtpConfig {
    @Bean
    fun smtpEmailSender(
        mail: JavaMailSender,
        settings: EmailSettings,
        outsideCalls: OutsideCalls,
    ): SmtpEmailSender = SmtpEmailSender(mail, settings.from, outsideCalls)
}
