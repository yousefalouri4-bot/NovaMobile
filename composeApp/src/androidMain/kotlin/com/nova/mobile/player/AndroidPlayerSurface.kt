package com.nova.mobile.player

import android.content.Context
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView

@UnstableApi
@Composable
fun AndroidPlayerSurface(
    controller: PlayerController,
    modifier: Modifier = Modifier
) {
    val context: Context = LocalContext.current
    val exoController = remember(controller) {
        (controller as? AndroidPlayerController)?.exo
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PlayerView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                useController = false
                exoController?.let { player = it }
            }
        },
        update = { view ->
            exoController?.let { view.player = it }
        }
    )
}
