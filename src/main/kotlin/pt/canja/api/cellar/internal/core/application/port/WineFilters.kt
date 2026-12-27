package pt.canja.api.cellar.internal.core.application.port

data class WineFilters(
    val producers: List<String>,
    val regions: List<String>,
    val grapes: List<String>,
)
