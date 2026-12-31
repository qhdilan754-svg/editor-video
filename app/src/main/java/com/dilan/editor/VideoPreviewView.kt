@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
package com.dilan.editor
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.dilan.editor.engine.*

@Composable
fun VideoPreviewView(edit: Edit, modifier: Modifier) {
    val context = LocalContext.current
    val player = remember { ExoPlayer.Builder(context).build() }
    DisposableEffect(Unit) { onDispose { player.release() } }
    LaunchedEffect(edit.uri, edit.startMs, edit.endMs, edit.brightness, edit.gray, edit.rotation) {
        player.stop()
        player.setVideoEffects(edit.videoEffects())
        player.setMediaItem(edit.mediaItem())
        player.prepare()
    }
    LaunchedEffect(edit.speed) { player.setPlaybackSpeed(edit.speed) }
    AndroidView({ PlayerView(it).apply { this.player = player } }, modifier)
}
