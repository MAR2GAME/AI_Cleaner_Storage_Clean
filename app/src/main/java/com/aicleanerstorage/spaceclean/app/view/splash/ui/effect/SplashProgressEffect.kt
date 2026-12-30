package com.aicleanerstorage.spaceclean.app.view.splash.ui.effect

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.aicleanerstorage.spaceclean.app.view.splash.interaction.SplashAction
import com.aicleanerstorage.spaceclean.app.view.splash.interaction.SplashProgressStage
import com.aicleanerstorage.spaceclean.app.view.splash.interaction.SplashUiState
import kotlin.math.roundToInt

@Composable
internal fun rememberSplashProgressEffect(
    state: SplashUiState,
    onAction: (SplashAction) -> Unit,
): Animatable<Float, AnimationVector1D> {
    val progress = remember { Animatable(0f) }
    var completionReported by remember { mutableStateOf(false) }
    val latestOnAction by rememberUpdatedState(onAction)
    val interactive = rememberSplashInteractive()
    LaunchedEffect(state.stage, state.paused, interactive) {
        if (!interactive || state.paused) return@LaunchedEffect
        val stage = state.stage
        if (stage != SplashProgressStage.Complete && progress.value < INITIAL_PROGRESS) {
            val remainingMillis =
                (INITIAL_PROGRESS_MILLIS * (1f - progress.value / INITIAL_PROGRESS)).roundToInt()
            progress.animateTo(
                targetValue = INITIAL_PROGRESS,
                animationSpec = tween(remainingMillis.coerceAtLeast(1), easing = LinearEasing),
            )
        }
        if (progress.value < stage.limit) {
            progress.animateTo(
                targetValue = stage.limit,
                animationSpec = tween(stage.durationMillis, easing = LinearOutSlowInEasing),
            )
        }
        if (stage == SplashProgressStage.Complete &&
            progress.value >= stage.limit &&
            !completionReported
        ) {
            completionReported = true
            latestOnAction(SplashAction.ProgressAnimationCompleted)
        }
    }
    return progress
}

private const val INITIAL_PROGRESS = 0.12f

private const val INITIAL_PROGRESS_MILLIS = 400

private val SplashProgressStage.limit: Float
    get() =
        when (this) {
            SplashProgressStage.NotificationPermission -> 0.15f
            SplashProgressStage.ConsentInfo -> 0.60f
            SplashProgressStage.ConsentForm -> 0.70f
            SplashProgressStage.Preparing -> 0.90f
            SplashProgressStage.AdPending -> 0.95f
            SplashProgressStage.Complete -> 1f
        }

private val SplashProgressStage.durationMillis: Int
    get() =
        when (this) {
            SplashProgressStage.NotificationPermission -> 1_800
            SplashProgressStage.ConsentInfo -> 4_800
            SplashProgressStage.ConsentForm -> 4_000
            SplashProgressStage.Preparing -> 2_500
            SplashProgressStage.AdPending -> 3_500
            SplashProgressStage.Complete -> 200
        }
