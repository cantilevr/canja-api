package pt.canja.api.platform.web

import pt.canja.api.platform.files.Upload
import java.time.Instant

data class UploadResponse(
    val url: String,
    val key: String,
    val expiresAt: Instant,
) {
    companion object {
        fun of(upload: Upload) =
            UploadResponse(upload.url.toString(), upload.key.value, upload.expiresAt)
    }
}
