package pt.canja.api.platform.persistence

import org.springframework.core.io.ClassPathResource
import pt.canja.api.shared.Module

data class Schema(
    val name: String,
    val location: String,
) {
    val exists: Boolean get() = ClassPathResource(location).exists()

    companion object {
        val platform = Schema("platform", "pt/canja/api/platform/persistence/migration")

        fun of(module: Module): Schema {
            val pkg = module.name.lowercase().replace("_", "")
            return Schema(
                module.name.lowercase(),
                "pt/canja/api/$pkg/internal/adapter/persistence/migration",
            )
        }

        fun ofModules(): List<Schema> = Module.entries.map(::of).filter { it.exists }
    }
}
