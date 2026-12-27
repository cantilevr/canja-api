package pt.canja.api.identity.internal.core.application.command

import io.micrometer.core.instrument.MeterRegistry
import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.OAuthClientStore
import pt.canja.api.identity.internal.core.domain.ClientName
import pt.canja.api.identity.internal.core.domain.OAuthClient
import pt.canja.api.identity.internal.core.domain.RedirectUri
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.error.PlatformErrors
import pt.canja.api.platform.error.TryLater
import pt.canja.api.platform.limits.LimitRule
import pt.canja.api.platform.limits.RateLimits
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class RegisterClient(
    private val store: OAuthClientStore,
    private val limits: RateLimits,
    private val meters: MeterRegistry,
) : CommandUseCase<RegisterClient.Command, OAuthClient> {
    override val permission = IdentityPermissions.OAUTH_CLIENTS_REGISTER

    override fun execute(input: Command): OAuthClient {
        input.caller?.let(::take)
        return store.register(input.name, input.redirectUris)
    }

    private fun take(caller: String) {
        val wait = limits.take(LimitRule.CLIENT_REGISTRATIONS, caller) ?: return
        meters
            .counter(LimitRule.REFUSED, LimitRule.RULE_TAG, LimitRule.CLIENT_REGISTRATIONS.tag)
            .increment()
        throw TryLater(PlatformErrors.REQUEST_TOO_MANY, wait)
    }

    data class Command(
        val name: ClientName?,
        val redirectUris: List<RedirectUri>,
        val caller: String?,
    ) : PlatformCommand<OAuthClient>
}
