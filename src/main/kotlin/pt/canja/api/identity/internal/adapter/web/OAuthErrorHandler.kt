package pt.canja.api.identity.internal.adapter.web

import jakarta.servlet.http.HttpServletRequest
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import pt.canja.api.platform.error.Invalid
import pt.canja.api.platform.error.PlatformErrors
import pt.canja.api.platform.error.ProblemHandler
import pt.canja.api.platform.error.Refused
import pt.canja.api.platform.error.TryLater
import pt.canja.api.platform.observability.CallAttributes
import pt.canja.api.shared.InvalidValue

@RestControllerAdvice(assignableTypes = [OAuthController::class])
@Order(Ordered.HIGHEST_PRECEDENCE)
class OAuthErrorHandler(
    private val problems: ProblemHandler,
) {
    @ExceptionHandler(Refused::class)
    fun refused(
        refused: Refused,
        request: HttpServletRequest,
    ): ResponseEntity<*> {
        val error = OAuthErrors.ofRefused(refused) ?: return problems.refusal(refused)
        return answer(request, refused.code.key, error)
    }

    @ExceptionHandler(InvalidValue::class)
    fun invalidValue(
        value: InvalidValue,
        request: HttpServletRequest,
    ): ResponseEntity<*> = refused(Refused(value.code, value.params), request)

    @ExceptionHandler(Invalid::class)
    fun invalid(
        invalid: Invalid,
        request: HttpServletRequest,
    ): ResponseEntity<OAuthError> =
        answer(request, invalid.code.key, OAuthErrors.ofRegistration(invalid))

    @ExceptionHandler(
        HttpMessageNotReadableException::class,
        HttpMediaTypeNotSupportedException::class,
    )
    fun unreadable(request: HttpServletRequest): ResponseEntity<OAuthError> =
        answer(request, PlatformErrors.REQUEST_MALFORMED, OAuthErrors.MALFORMED_REGISTRATION)

    @ExceptionHandler(TryLater::class)
    fun tryLater(
        tryLater: TryLater,
        request: HttpServletRequest,
    ): ResponseEntity<OAuthError> {
        request.setAttribute(CallAttributes.REFUSAL_CODE, tryLater.code.key)
        return ResponseEntity
            .status(OAuthErrors.TOO_MANY.status)
            .header(HttpHeaders.RETRY_AFTER, TryLater.wholeSeconds(tryLater.retryAfter).toString())
            .body(OAuthErrors.TOO_MANY)
    }

    private fun answer(
        request: HttpServletRequest,
        code: String,
        error: OAuthError,
    ): ResponseEntity<OAuthError> {
        request.setAttribute(CallAttributes.REFUSAL_CODE, code)
        return ResponseEntity.status(error.status).body(error)
    }
}
