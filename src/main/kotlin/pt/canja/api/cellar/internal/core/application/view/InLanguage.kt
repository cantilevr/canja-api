package pt.canja.api.cellar.internal.core.application.view

import pt.canja.api.shared.Language

data class InLanguage<T>(
    val language: Language,
    val value: T,
)
