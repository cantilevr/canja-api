package pt.canja.api.cellar.internal.core.domain

import pt.canja.api.cellar.internal.core.domain.error.CellarErrors
import pt.canja.api.shared.InvalidValue
import pt.canja.api.shared.folded

@JvmInline
value class Grapes private constructor(
    val values: List<Grape>,
) {
    companion object {
        const val MAX = 10

        val NONE = Grapes(emptyList())

        fun of(values: List<Grape>): Grapes =
            when {
                values.size > MAX -> {
                    throw InvalidValue(CellarErrors.GRAPES_TOO_MANY, mapOf("max" to MAX))
                }

                hasDuplicate(values) -> {
                    throw InvalidValue(CellarErrors.GRAPES_DUPLICATE)
                }

                else -> {
                    Grapes(values.toList())
                }
            }

        private fun hasDuplicate(values: List<Grape>): Boolean =
            values.map { it.value.folded() }.toSet().size < values.size
    }
}
