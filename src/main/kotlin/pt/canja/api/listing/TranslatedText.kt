package pt.canja.api.listing

import pt.canja.api.shared.InvalidValue
import pt.canja.api.shared.Language
import pt.canja.api.shared.Languages

@ConsistentCopyVisibility
data class TranslatedText private constructor(
    val values: Map<Language, String>,
) {
    fun shownIn(
        language: Language,
        languages: Languages,
    ): String? =
        (listOf(language) + languages.values)
            .filter { languages.has(it) }
            .firstNotNullOfOrNull { values[it] }

    companion object {
        fun of(
            values: Map<Language, String?>?,
            max: Int,
            tooLong: String,
        ): TranslatedText? {
            val texts = trimmed(values.orEmpty())
            texts.entries.firstOrNull { it.value.length > max }?.let { (language, _) ->
                throw InvalidValue(tooLong, mapOf("max" to max), at = language.key)
            }
            return texts.takeIf { it.isNotEmpty() }?.let(::TranslatedText)
        }

        private fun trimmed(values: Map<Language, String?>): Map<Language, String> =
            values
                .mapValues { (_, text) -> text.orEmpty().trim() }
                .filterValues { it.isNotEmpty() }
    }
}
