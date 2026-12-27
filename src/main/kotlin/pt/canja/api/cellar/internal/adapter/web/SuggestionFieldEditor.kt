package pt.canja.api.cellar.internal.adapter.web

import pt.canja.api.cellar.internal.core.application.port.SuggestionField
import java.beans.PropertyEditorSupport

class SuggestionFieldEditor : PropertyEditorSupport() {
    override fun setAsText(text: String) {
        value = requireNotNull(SuggestionField.of(text)) { "not a suggestion field" }
    }
}
