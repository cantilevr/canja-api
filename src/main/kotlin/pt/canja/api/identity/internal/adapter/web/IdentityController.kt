package pt.canja.api.identity.internal.adapter.web

import io.swagger.v3.oas.annotations.Parameter
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import pt.canja.api.identity.internal.adapter.security.SessionCookie
import pt.canja.api.identity.internal.core.application.command.ChangeMyLanguage
import pt.canja.api.identity.internal.core.application.command.RequestSignInLink
import pt.canja.api.identity.internal.core.application.command.SignIn
import pt.canja.api.identity.internal.core.application.command.SignOut
import pt.canja.api.identity.internal.core.application.query.GetMe
import pt.canja.api.identity.internal.core.domain.AuthorizationId
import pt.canja.api.identity.internal.core.domain.Token
import pt.canja.api.identity.internal.core.domain.error.IdentityErrors
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.error.Fields
import pt.canja.api.platform.error.PlatformErrors
import pt.canja.api.platform.error.Unauthenticated
import pt.canja.api.platform.security.CurrentCall
import pt.canja.api.platform.security.PersonActor
import pt.canja.api.platform.web.Refuses
import pt.canja.api.platform.web.Sends
import pt.canja.api.shared.Email
import pt.canja.api.shared.Language
import pt.canja.api.shared.PersonId
import pt.canja.api.shared.SharedErrors

@RestController
class IdentityController(
    private val dispatcher: Dispatcher,
    private val cookie: SessionCookie,
) {
    @PostMapping("/identity/sign-in-links")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Sends(RequestSignInLink.Command::class)
    @Refuses(
        SharedErrors.EMAIL_REQUIRED,
        SharedErrors.EMAIL_TOO_LONG,
        SharedErrors.EMAIL_INVALID,
        IdentityErrors.EMAIL_UNKNOWN,
        IdentityErrors.LINK_TOO_SOON,
    )
    fun requestSignInLink(
        @RequestBody request: RequestSignInLinkRequest,
    ) {
        val fields = Fields()
        val email = fields.field("email") { Email.of(request.email) }
        fields.orThrow()
        dispatcher.send(
            RequestSignInLink.Command(
                checkNotNull(email),
                request.authorization?.let(::AuthorizationId),
            ),
        )
    }

    @PostMapping("/identity/sessions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Sends(SignIn.Command::class)
    @Refuses(IdentityErrors.LINK_INVALID)
    fun signIn(
        @RequestBody request: SignInRequest,
        @Parameter(hidden = true)
        @RequestHeader(HttpHeaders.USER_AGENT, required = false)
        userAgent: String?,
        response: HttpServletResponse,
    ) {
        val token = Token.parse(request.token) ?: throw Unauthenticated(IdentityErrors.LINK_INVALID)
        val replacing = (CurrentCall.get().actor as? PersonActor)?.session
        val opened = dispatcher.send(SignIn.Command(token, userAgent.orEmpty(), replacing))
        response.setHeader(HttpHeaders.SET_COOKIE, cookie.opened(opened.token))
    }

    @DeleteMapping("/identity/sessions/current")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Sends(SignOut.Command::class)
    fun signOut(response: HttpServletResponse) {
        val actor = CurrentCall.get().actor as? PersonActor
        val session = actor?.session ?: throw Unauthenticated(PlatformErrors.AUTH_REQUIRED)
        dispatcher.send(SignOut.Command(session))
        response.setHeader(HttpHeaders.SET_COOKIE, cookie.cleared())
    }

    @GetMapping("/identity/me", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Sends(GetMe.Query::class)
    fun getMe(): MeResponse = MeResponse.of(dispatcher.ask(GetMe.Query(signedInPerson())))

    @PatchMapping("/identity/me", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Sends(ChangeMyLanguage.Command::class)
    @Refuses(SharedErrors.LANGUAGE_REQUIRED, SharedErrors.LANGUAGE_INVALID)
    fun changeMe(
        @RequestBody request: ChangeMeRequest,
    ): MeResponse {
        val person = signedInPerson()
        val fields = Fields()
        val language = fields.change("language", request.language) { Language.of(it) }
        fields.orThrow()
        return MeResponse.of(
            dispatcher.send(ChangeMyLanguage.Command(person, checkNotNull(language))),
        )
    }

    private fun signedInPerson(): PersonId =
        (CurrentCall.get().actor as? PersonActor)?.person
            ?: throw Unauthenticated(PlatformErrors.AUTH_REQUIRED)
}
