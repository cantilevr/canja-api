package pt.canja.api.cellar.internal.core.application.service

import pt.canja.api.platform.error.ErrorCode
import pt.canja.api.platform.error.FieldError
import pt.canja.api.platform.error.Invalid
import pt.canja.api.shared.InvalidValue

object FileRefusals {
    fun <T> onField(
        field: (code: String) -> String,
        intake: () -> T,
    ): T {
        val result = runCatching(intake)
        val refused = result.exceptionOrNull() as? InvalidValue ?: return result.getOrThrow()
        throw Invalid(
            listOf(FieldError(field(refused.code), ErrorCode(refused.code), refused.params)),
        )
    }
}
