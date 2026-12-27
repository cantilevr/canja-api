package pt.canja.api.identity.internal.core.application.command

import org.springframework.stereotype.Component
import pt.canja.api.identity.internal.core.application.permission.IdentityPermissions
import pt.canja.api.identity.internal.core.application.service.PersonStore
import pt.canja.api.identity.internal.core.application.view.MeView
import pt.canja.api.platform.command.CommandUseCase
import pt.canja.api.platform.web.Change
import pt.canja.api.shared.Language
import pt.canja.api.shared.PersonId
import pt.canja.api.platform.command.Command as PlatformCommand

@Component
class ChangeMyLanguage(
    private val store: PersonStore,
) : CommandUseCase<ChangeMyLanguage.Command, MeView> {
    override val permission = IdentityPermissions.ME_CHANGE_LANGUAGE

    override fun execute(input: Command) =
        MeView.from(store.changeLanguage(input.person, input.language))

    data class Command(
        val person: PersonId,
        val language: Change<Language>,
    ) : PlatformCommand<MeView>
}
