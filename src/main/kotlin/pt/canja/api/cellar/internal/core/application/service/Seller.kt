package pt.canja.api.cellar.internal.core.application.service

import pt.canja.api.account.AccountSummary
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Language

data class Seller(
    val account: AccountId,
    val details: AccountSummary,
) {
    fun languageFor(accepted: List<Language>): Language {
        val languages = details.languages
        return accepted.firstOrNull { languages.has(it) } ?: languages.main
    }
}
