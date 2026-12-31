@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
package com.dilan.editor.engine
import android.content.Context
import androidx.media3.common.*
import androidx.media3.common.audio.SonicAudioProcessor
import androidx.media3.effect.*
import androidx.media3.transformer.*
import java.io.File
import kotlin.coroutines.*
import kotlinx.coroutines.*

fun Edit.mediaItem() = MediaItem.Builder().setUri(uri).setClippingConfiguration(
    MediaItem.ClippingConfiguration.Builder().setStartPositionMs(startMs).setEndPositionMs(endMs).build()
).build()

fun Edit.videoEffects(): List<Effect> = buildList {
    if (brightness != 0f) add(Brightness(brightness))
    if (gray) add(RgbFilter.createGrayscaleFilter())
    if (rotation != 0f) add(ScaleAndRotateTransformation.Builder().setRotationDegrees(rotation).build())
}

class Media3VideoEditorEngine(private val context: Context) : MediaEngine {
    override suspend fun export(edit: Edit, out: File, onProgress: (Int) -> Unit) =
        withContext(Dispatchers.Main) {
            val audio = SonicAudioProcessor().apply { setSpeed(edit.speed) }
            val video = edit.videoEffects() + SpeedChangeEffect(edit.speed)
            val item = EditedMediaItem.Builder(edit.mediaItem())
                .setEffects(Effects(listOf(audio), video)).build()
            var transformer: Transformer? = null
            val poll = launch {
                val holder = ProgressHolder()
                while (isActive) {
                    delay(300)
                    if (transformer?.getProgress(holder) == Transformer.PROGRESS_STATE_AVAILABLE)
                        onProgress(holder.progress)
                }
            }
            try {
                suspendCancellableCoroutine<Unit> { cont ->
                    val t = Transformer.Builder(context)
                        .setVideoMimeType(MimeTypes.VIDEO_H264)
                        .addListener(object : Transformer.Listener {
                            override fun onCompleted(composition: Composition, exportResult: ExportResult) =
                                cont.resume(Unit)
                            override fun onError(composition: Composition, exportResult: ExportResult,
                                exportException: ExportException) = cont.resumeWithException(exportException)
                        }).build()
                    transformer = t
                    cont.invokeOnCancellation { t.cancel() }
                    t.start(item, out.absolutePath)
                }
            } finally { poll.cancel() }
        }
}
