package com.aicleanerstorage.spaceclean.app.view.splash.interaction

import com.aicleanerstorage.spaceclean.base.navigation.AppDestination

enum class SplashProgressStage {
    NotificationPermission,
    ConsentInfo,
    ConsentForm,
    Preparing,
    AdPending,
    Complete,
}

enum class SplashPauseReason {
    Permission,
    ExternalLink,
}

data class SplashUiState(
    val stage: SplashProgressStage = SplashProgressStage.NotificationPermission,
    val pauseReasons: Set<SplashPauseReason> = emptySet(),
) {
    val paused: Boolean get() = pauseReasons.isNotEmpty()
}

sealed interface SplashAction {
    data class ProgressStageChanged(
        val stage: SplashProgressStage,
    ) : SplashAction

    /** 进度条动画已到 Complete（100%）；只用于与启动完成共同决定导航。 */
    data object ProgressAnimationCompleted : SplashAction

    /** 启动流水线（通知权限、UMP、开屏广告）结束，可以决定并进入首个真实页面。 */
    data object StartupFinished : SplashAction

    data object TermsClicked : SplashAction

    data object PrivacyClicked : SplashAction

    data class PermissionPauseChanged(
        val active: Boolean,
    ) : SplashAction

    data class ExternalLinkStateChanged(
        val active: Boolean,
    ) : SplashAction
}

sealed interface SplashEvent {
    data class Navigate(
        val destination: AppDestination,
    ) : SplashEvent

    data object OpenTerms : SplashEvent

    data object OpenPrivacy : SplashEvent
}
