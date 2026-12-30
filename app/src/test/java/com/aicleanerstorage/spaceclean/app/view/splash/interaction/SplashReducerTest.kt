package com.aicleanerstorage.spaceclean.app.view.splash.interaction

import com.aicleanerstorage.spaceclean.base.navigation.AppDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SplashReducerTest {
    private val destination = AppDestination.Main()

    @Test
    fun `progress stage follows startup steps`() {
        val stage = SplashProgressStage.ConsentForm

        val transition =
            SplashReducer.reduce(
                SplashUiState(),
                SplashAction.ProgressStageChanged(stage),
                destination,
            )

        assertEquals(stage, transition.state.stage)
        assertTrue(transition.events.isEmpty())
    }

    @Test
    fun `startup finish emits navigate once the progress is complete`() {
        val completed = SplashUiState(stage = SplashProgressStage.Complete)

        val transition = SplashReducer.reduce(completed, SplashAction.StartupFinished, destination)

        assertEquals(completed, transition.state)
        assertEquals(listOf(SplashEvent.Navigate(destination)), transition.events)
    }

    @Test
    fun `progress animation completion does not navigate by itself`() {
        val completed = SplashUiState(stage = SplashProgressStage.Complete)

        val transition =
            SplashReducer.reduce(completed, SplashAction.ProgressAnimationCompleted, destination)

        assertEquals(completed, transition.state)
        assertTrue(transition.events.isEmpty())
    }

    @Test
    fun `permission pause toggles without changing the stage`() {
        val paused =
            SplashReducer.reduce(SplashUiState(), SplashAction.PermissionPauseChanged(true), destination)

        assertTrue(paused.state.paused)
        assertEquals(SplashProgressStage.NotificationPermission, paused.state.stage)

        val resumed =
            SplashReducer.reduce(paused.state, SplashAction.PermissionPauseChanged(false), destination)

        assertFalse(resumed.state.paused)
    }

    @Test
    fun `legal clicks pause and emit open events`() {
        val terms = SplashReducer.reduce(SplashUiState(), SplashAction.TermsClicked, destination)

        assertEquals(setOf(SplashPauseReason.ExternalLink), terms.state.pauseReasons)
        assertEquals(listOf(SplashEvent.OpenTerms), terms.events)

        val privacy = SplashReducer.reduce(SplashUiState(), SplashAction.PrivacyClicked, destination)

        assertEquals(setOf(SplashPauseReason.ExternalLink), privacy.state.pauseReasons)
        assertEquals(listOf(SplashEvent.OpenPrivacy), privacy.events)
    }

    @Test
    fun `external link state clears the pause`() {
        val paused = SplashUiState(pauseReasons = setOf(SplashPauseReason.ExternalLink))

        val cleared =
            SplashReducer.reduce(paused, SplashAction.ExternalLinkStateChanged(false), destination)

        assertFalse(cleared.state.paused)
    }
}
