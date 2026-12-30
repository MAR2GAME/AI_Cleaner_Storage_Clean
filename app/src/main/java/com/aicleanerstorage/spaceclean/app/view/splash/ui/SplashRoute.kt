package com.aicleanerstorage.spaceclean.app.view.splash.ui

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aicleanerstorage.spaceclean.BuildConfig
import com.aicleanerstorage.spaceclean.app.integration.Mar2Analytics
import com.aicleanerstorage.spaceclean.app.view.splash.interaction.SplashAction
import com.aicleanerstorage.spaceclean.app.view.splash.interaction.SplashEvent
import com.aicleanerstorage.spaceclean.app.view.splash.interaction.SplashViewModel
import com.aicleanerstorage.spaceclean.app.view.splash.ui.effect.SplashStartupEffect
import com.aicleanerstorage.spaceclean.base.mvi.CollectEffects
import com.aicleanerstorage.spaceclean.base.navigation.AppNavigator
import com.aicleanerstorage.spaceclean.base.util.ExternalLinkUtil
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun SplashRoute(
    navigator: AppNavigator,
    splashPaused: Boolean,
    notificationPermissionReleased: Boolean = true,
    viewModel: SplashViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val startupStartedAt = remember { SystemClock.elapsedRealtime() }
    var startupFinished by remember { mutableStateOf(false) }
    var progressCompleted by remember { mutableStateOf(false) }
    var navigationRequested by remember { mutableStateOf(false) }

    SplashPauseEffect(splashPaused, viewModel)
    SplashStartupEffect(
        startedAt = startupStartedAt,
        permissionReleased = notificationPermissionReleased,
        paused = state.paused,
        onStageChanged = { stage -> viewModel.dispatch(SplashAction.ProgressStageChanged(stage)) },
        onFinished = { startupFinished = true },
    )
    CollectEffects(viewModel) { effect ->
        when (effect) {
            is SplashEvent.Navigate -> navigator.replace(effect.destination)
            SplashEvent.OpenTerms -> {
                Mar2Analytics.trackTermsOpened(Mar2Analytics.LAUNCH_PAGE)
                ExternalLinkUtil.open(context, BuildConfig.TERMS_OF_SERVICE_URL)
            }
            SplashEvent.OpenPrivacy -> {
                Mar2Analytics.trackPrivacyOpened(Mar2Analytics.LAUNCH_PAGE)
                ExternalLinkUtil.open(context, BuildConfig.PRIVACY_POLICY_URL)
            }
        }
    }
    SplashExternalLinkEffect(viewModel)

    SplashScreen(
        state = state,
        onAction = { action ->
            if (action == SplashAction.ProgressAnimationCompleted) progressCompleted = true
            viewModel.dispatch(action)
        },
    )
    LaunchedEffect(startupFinished, progressCompleted, navigationRequested) {
        if (!startupFinished || !progressCompleted || navigationRequested) return@LaunchedEffect
        navigationRequested = true
        Mar2Analytics.trackSplashDisplayed(SystemClock.elapsedRealtime() - startupStartedAt)
        viewModel.dispatch(SplashAction.StartupFinished)
    }
}

@Composable
private fun SplashPauseEffect(
    splashPaused: Boolean,
    viewModel: SplashViewModel,
) {
    LaunchedEffect(splashPaused) { viewModel.dispatch(SplashAction.PermissionPauseChanged(splashPaused)) }
}

@Composable
private fun SplashExternalLinkEffect(viewModel: SplashViewModel) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    viewModel.dispatch(SplashAction.ExternalLinkStateChanged(active = false))
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}
