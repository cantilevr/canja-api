package pt.canja.api.platform.security

object AdminCalls {
    const val PREFIX = "/admin"
    const val PATHS = "$PREFIX/**"
    const val KEY_HEADER = "Canja-Api-Key"

    fun isAdmin(path: String): Boolean = path == PREFIX || path.startsWith("$PREFIX/")
}
