package pt.canja.api.platform.files

import org.springframework.boot.context.properties.ConfigurationProperties
import java.net.URI

@ConfigurationProperties("canja.files")
data class FilesSettings(
    val bucket: String,
    val endpoint: URI,
    val accessKeyId: String,
    val secretAccessKey: String,
    val publicBaseUrl: URI,
)
