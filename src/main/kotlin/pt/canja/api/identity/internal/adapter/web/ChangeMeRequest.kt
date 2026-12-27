package pt.canja.api.identity.internal.adapter.web

import io.swagger.v3.oas.annotations.media.Schema
import pt.canja.api.platform.web.Change

data class ChangeMeRequest(
    @field:Schema(ref = "#/components/schemas/language")
    val language: Change<String>,
)
