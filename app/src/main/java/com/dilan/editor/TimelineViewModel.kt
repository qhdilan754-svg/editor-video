package com.dilan.editor
import android.app.Application
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.lifecycle.*
import com.dilan.editor.engine.*
import java.io.File
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class UiState(val edit: Edit? = null, val duration: Long = 0, val progress: Int? = null,
    val output: File? = null, val error: String? = null)

class TimelineViewModel(app: Application) : AndroidViewModel(app) {
    private val engine: MediaEngine = Media3VideoEditorEngine(app)
    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()
    private var job: Job? = null

    fun load(uri: Uri) = viewModelScope.launch {
        val ms = withContext(Dispatchers.IO) {
            runCatching {
                val r = MediaMetadataRetriever()
                try {
                    r.setDataSource(getApplication<Application>(), uri)
                    r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong()
                } finally { r.release() }
            }.getOrNull()
        }
        _state.value = if (ms == null || ms <= 0) UiState(error = "No se pudo leer el video")
            else UiState(Edit(uri, 0, ms), ms)
    }
    fun change(f: (Edit) -> Edit) = _state.update { it.copy(edit = it.edit?.let(f), output = null) }
    fun export() {
        val edit = state.value.edit ?: return
        if (job?.isActive == true) return
        val out = File(getApplication<Application>().getExternalFilesDir(null), "video_${System.currentTimeMillis()}.mp4")
        job = viewModelScope.launch {
            _state.update { it.copy(progress = 0, error = null, output = null) }
            try {
                engine.export(edit, out) { p -> _state.update { it.copy(progress = p) } }
                _state.update { it.copy(output = out) }
            } catch (e: CancellationException) { out.delete(); throw e }
            catch (e: Exception) { out.delete(); _state.update { it.copy(error = e.message) } }
            finally { _state.update { it.copy(progress = null) } }
        }
    }
    fun cancel() { job?.cancel() }
}
