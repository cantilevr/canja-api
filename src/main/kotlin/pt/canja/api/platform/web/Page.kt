package pt.canja.api.platform.web

data class Page<T>(
    val items: List<T>,
    val next: Cursor?,
    val total: Long?,
)
