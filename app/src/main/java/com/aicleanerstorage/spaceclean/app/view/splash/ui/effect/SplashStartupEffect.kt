package com.aicleanerstorage.spaceclean.app.view.splash.ui.effect

import android.app.Activity
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.aicleanerstorage.spaceclean.app.integration.Mar2AdGateway
import com.aicleanerstorage.spaceclean.app.integration.Mar2AdPlacementRegistry
import com.aicleanerstorage.spaceclean.app.view.splash.interaction.SplashProgressStage
import com.mar2sdk.core.Core
import com.mar2sdk.core.ad.ConsentFlow
import com.mar2sdk.core.ad.policy.ScreenAdTrigger
import com.mar2sdk.core.ad.status.AdFormat
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.delay

private const val MINIMUM_SPLASH_MILLIS = 3_000L

/**
 * 启动流水线：通知权限释放后立即初始化 UMP；UMP 与最短 3 秒展示并行，二者都完成后展示开屏广告。
 * 同时把实际启动阶段上报给页面，进度条只展示阶段上限，不反向驱动启动流程。
 */
@Composable
internal fun SplashStartupEffect(
    startedAt: Long,
    permissionReleased: Boolean,
    paused: Boolean,
    onStageChanged: (SplashProgressStage) -> Unit,
    onFinished: () -> Unit,
) {
    val activity = LocalContext.current.findActivity()
    val interactive = rememberSplashInteractive() && !paused
    val state = remember { SplashStartupState() }
    val latestOnFinished by rememberUpdatedState(onFinished)
    val latestOnStageChanged by rememberUpdatedState(onStageChanged)
    val stage = state.progressStage(permissionReleased)
    LaunchedEffect(stage) { latestOnStageChanged(stage) }

    SplashMinimumDurationEffect(startedAt, state)
    SplashConsentEffect(activity, permissionReleased, interactive, state)
    SplashOpenAdEffect(activity, permissionReleased, interactive, state) {
        if (state.finished.compareAndSet(false, true)) latestOnFinished()
    }
}

@Composable
private fun SplashMinimumDurationEffect(
    startedAt: Long,
    state: SplashStartupState,
) {
    LaunchedEffect(startedAt) {
        val elapsed = SystemClock.elapsedRealtime() - startedAt
        delay((MINIMUM_SPLASH_MILLIS - elapsed).coerceAtLeast(0L))
        state.minimumElapsed = true
    }
}

@Composable
private fun SplashConsentEffect(
    activity: Activity?,
    released: Boolean,
    interactive: Boolean,
    state: SplashStartupState,
) {
    LaunchedEffect(released, interactive) {
        if (!released || !interactive || state.consentStarted) return@LaunchedEffect
        state.consentStarted = true
        if (activity == null) {
            state.consentInfoDone = true
            state.consentFinished = true
            return@LaunchedEffect
        }
        val flow = runCatching { Core.beginConsentFlow("startup") }.getOrNull()
        if (flow == null) {
            state.consentInfoDone = true
            state.consentFinished = true
            Mar2AdGateway.preloadAds()
            return@LaunchedEffect
        }
        startConsent(
            activity = activity,
            flow = flow,
            onInfoDone = { state.consentInfoDone = true },
            onFinished = {
                state.consentFinished = true
                Mar2AdGateway.preloadAds()
            },
        )
    }
}

@Composable
private fun SplashOpenAdEffect(
    activity: Activity?,
    released: Boolean,
    interactive: Boolean,
    state: SplashStartupState,
    onFinished: () -> Unit,
) {
    val latestOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(released, interactive, state.minimumElapsed, state.consentFinished) {
        if (!released || !interactive || !state.minimumElapsed ||
            !state.consentFinished || state.adStarted
        ) return@LaunchedEffect
        state.adStarted = true
        if (activity == null) {
            latestOnFinished()
            return@LaunchedEffect
        }
        Mar2AdGateway.show(
            activity = activity,
            areaKey = Mar2AdPlacementRegistry.OPEN_PAGE,
            format = AdFormat.OPEN,
            trigger = ScreenAdTrigger.ENTER,
            fromRoute = "splash",
            toRoute = "",
            onContinue = { latestOnFinished() },
        )
    }
}

private fun startConsent(
    activity: Activity,
    flow: ConsentFlow,
    onInfoDone: () -> Unit,
    onFinished: () -> Unit,
) {
    var finished = false

    fun finish(cancelled: Boolean) {
        if (finished) return
        finished = true
        runCatching { Core.endConsentFlow(flow, cancelled) }
        onFinished()
    }

    fun showForm() {
        runCatching {
            Core.showSplashConsent(activity, flow) { finish(cancelled = false) }
        }.onFailure { finish(cancelled = true) }
    }
    val cached =
        runCatching {
            Core.initConsent(activity, flow) { success ->
                onInfoDone()
                if (success) showForm() else finish(cancelled = true)
            }
        }.getOrElse {
            onInfoDone()
            finish(cancelled = true)
            return
        }
    if (cached) {
        onInfoDone()
        showForm()
    }
}

private class SplashStartupState {
    var minimumElapsed by mutableStateOf(false)
    var consentStarted by mutableStateOf(false)
    var consentInfoDone by mutableStateOf(false)
    var consentFinished by mutableStateOf(false)
    var adStarted by mutableStateOf(false)
    val finished = AtomicBoolean(false)

    fun progressStage(permissionReleased: Boolean): SplashProgressStage =
        when {
            adStarted -> SplashProgressStage.Complete
            !permissionReleased -> SplashProgressStage.NotificationPermission
            !consentInfoDone -> SplashProgressStage.ConsentInfo
            !consentFinished -> SplashProgressStage.ConsentForm
            !minimumElapsed -> SplashProgressStage.Preparing
            else -> SplashProgressStage.AdPending
        }
}
