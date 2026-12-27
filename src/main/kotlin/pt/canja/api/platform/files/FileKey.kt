package pt.canja.api.platform.files

@JvmInline
value class FileKey(
    val value: String,
) {
    override fun toString() = value
}
