package com.aicleanerstorage.spaceclean.app.view.splash.ui.effect

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState

/** 只有宿主 Activity、Splash entry 都 RESUMED 且窗口有焦点时，启动进度才允许推进。 */
@Composable
internal fun rememberSplashInteractive(): Boolean {
    val activity = LocalContext.current.findActivity()
    val lifecycleOwner = LocalLifecycleOwner.current
    val activityLifecycle = (activity as? LifecycleOwner)?.lifecycle ?: lifecycleOwner.lifecycle
    val activityState by activityLifecycle.currentStateAsState()
    val pageState by lifecycleOwner.lifecycle.currentStateAsState()
    return activityState.isAtLeast(Lifecycle.State.RESUMED) &&
        pageState.isAtLeast(Lifecycle.State.RESUMED) &&
        LocalWindowInfo.current.isWindowFocused
}

internal tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
