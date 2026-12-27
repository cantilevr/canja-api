package pt.canja.api.cellar.internal.core.domain

import pt.canja.api.cellar.internal.core.domain.error.CellarErrors
import pt.canja.api.shared.InvalidValue

@JvmInline
value class Alcohol private constructor(
    val tenths: Int,
) {
    companion object {
        const val MIN = 0
        const val MAX = 250

        fun of(raw: Int): Alcohol {
            if (raw !in MIN..MAX) {
                throw InvalidValue(CellarErrors.ALCOHOL_INVALID, mapOf("min" to MIN, "max" to MAX))
            }
            return Alcohol(raw)
        }
    }
}
