package pt.canja.api.account.internal.adapter.web

import io.swagger.v3.oas.annotations.media.Schema
import pt.canja.api.platform.web.Change

data class ChangeAccountDetailsRequest(
    val version: Long,
    @field:Schema(ref = "#/components/schemas/account.name")
    val name: Change<String>,
    @field:Schema(ref = "#/components/schemas/account.whatsapp")
    val whatsapp: Change<String?>,
)
