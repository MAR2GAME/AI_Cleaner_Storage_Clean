package com.aicleanerstorage.spaceclean.app.view.common.files.ui.part

import android.view.LayoutInflater
import androidx.annotation.LayoutRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView

@Composable
fun FileMediaPlayer(
    player: Player,
    @LayoutRes layout: Int,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        factory = { context -> LayoutInflater.from(context).inflate(layout, null) as PlayerView },
        modifier = modifier,
        update = { it.player = player },
        onRelease = { it.player = null },
    )
}
