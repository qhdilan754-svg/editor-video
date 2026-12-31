package com.dilan.editor.engine
import android.net.Uri
import java.io.File

data class Edit(
    val uri: Uri, val startMs: Long, val endMs: Long,
    val speed: Float = 1f, val brightness: Float = 0f,
    val gray: Boolean = false, val rotation: Float = 0f
)
interface MediaEngine {
    suspend fun export(edit: Edit, out: File, onProgress: (Int) -> Unit)
}
