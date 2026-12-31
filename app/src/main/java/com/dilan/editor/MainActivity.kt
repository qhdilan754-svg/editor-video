package com.dilan.editor
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(darkColorScheme()) { Surface(Modifier.fillMaxSize()) { Editor() } } }
    }
}

@Composable
fun Editor(vm: TimelineViewModel = viewModel()) {
    val s by vm.state.collectAsState()
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { it?.let(vm::load) }
    Column(Modifier.safeDrawingPadding().padding(16.dp).verticalScroll(rememberScrollState())) {
        Button({ picker.launch(PickVisualMediaRequest(PickVisualMedia.VideoOnly)) },
            enabled = s.progress == null) { Text("Importar video") }
        s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        val e = s.edit ?: return@Column
        VideoPreviewView(e, Modifier.fillMaxWidth().height(280.dp))
        TimelineView(e, s.duration) { a, b -> vm.change { it.copy(startMs = a, endMs = b) } }
        Text("Velocidad ${"%.2f".format(e.speed)}x")
        Slider(e.speed, { v -> vm.change { it.copy(speed = v) } }, valueRange = 0.25f..4f)
        Text("Brillo")
        Slider(e.brightness, { v -> vm.change { it.copy(brightness = v) } }, valueRange = -0.5f..0.5f)
        Row {
            FilterChip(e.gray, { vm.change { it.copy(gray = !it.gray) } }, { Text("B/N") })
            TextButton({ vm.change { it.copy(rotation = (it.rotation + 90f) % 360f) } }) { Text("Rotar 90°") }
        }
        val p = s.progress
        if (p == null) Button(vm::export) { Text("Exportar") }
        else { Text("Exportando $p%"); TextButton(vm::cancel) { Text("Cancelar") } }
        s.output?.let { file ->
            Button({
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
                val send = Intent(Intent.ACTION_SEND).setType("video/mp4")
                    .putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                context.startActivity(Intent.createChooser(send, "Compartir"))
            }) { Text("Compartir") }
        }
    }
}
