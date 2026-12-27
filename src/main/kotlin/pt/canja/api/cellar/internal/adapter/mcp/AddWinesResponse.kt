package pt.canja.api.cellar.internal.adapter.mcp

import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.http.ProblemDetail
import pt.canja.api.cellar.internal.adapter.web.WineResponse
import pt.canja.api.cellar.internal.core.application.command.AddWineResult
import pt.canja.api.cellar.internal.core.application.command.AddedWine
import pt.canja.api.cellar.internal.core.application.command.RefusedWine
import pt.canja.api.platform.error.Problems

data class AddWinesResponse(
    val results: List<AddWinesItemResponse>,
) {
    companion object {
        fun of(results: List<AddWineResult>) =
            AddWinesResponse(results.map(AddWinesItemResponse::of))
    }
}

data class AddWinesItemResponse(
    val index: Int,
    val wine: WineResponse?,
    @field:Schema(ref = "#/components/schemas/Problem")
    val problem: ProblemDetail?,
) {
    companion object {
        fun of(result: AddWineResult) =
            when (result) {
                is AddedWine -> {
                    AddWinesItemResponse(
                        result.index,
                        WineResponse.of(result.wine),
                        null,
                    )
                }

                is RefusedWine -> {
                    AddWinesItemResponse(
                        result.index,
                        null,
                        Problems.of(result.refusal).body,
                    )
                }
            }
    }
}
