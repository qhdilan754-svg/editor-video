package com.dilan.editor
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.dilan.editor.engine.Edit

@Composable
fun TimelineView(edit: Edit, duration: Long, onChange: (Long, Long) -> Unit) {
    var range by remember(edit.uri) { mutableStateOf(edit.startMs.toFloat()..edit.endMs.toFloat()) }
    Text("Recorte: ${range.start.toLong()} ms a ${range.endInclusive.toLong()} ms")
    RangeSlider(value = range, onValueChange = { range = it }, valueRange = 0f..duration.toFloat(),
        onValueChangeFinished = {
            val a = range.start.toLong()
            onChange(a, maxOf(range.endInclusive.toLong(), a + 100).coerceAtMost(duration))
        })
}
