package com.aicleanerstorage.spaceclean.app.view.junkclean.ui.part

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.aicleanerstorage.spaceclean.R
import com.aicleanerstorage.spaceclean.app.view.junkclean.interaction.CategoryCleanGroup
import com.aicleanerstorage.spaceclean.app.view.junkclean.interaction.CleanItem
import com.aicleanerstorage.spaceclean.app.view.junkclean.interaction.SelectionSummary
import com.aicleanerstorage.spaceclean.domain.model.junk.JunkCategory
import com.aicleanerstorage.spaceclean.domain.model.junk.JunkFileModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JunkScanResultContentTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun largeCacheGroupComposesOnlyVisibleRows() {
        val cacheTitle = stringRes(R.string.junk_group_system_cache)
        composeRule.setContent {
            MaterialTheme {
                JunkScanResultContent(
                    groups = listOf(CategoryCleanGroup(JunkCategory.CACHE, junkItems(1000))),
                    checkedEmptyCategories = emptySet(),
                    selectedSummary = SelectionSummary(checkedCount = 1000, checkedSize = 1000L * 1024L),
                    onToggleCategorySelection = {},
                    onToggleItem = {},
                )
            }
        }

        composeRule.onNodeWithText(cacheTitle).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(stressName(0)).assertExists()
        val visibleItems = composeRule.onAllNodesWithText("stress_", substring = true).fetchSemanticsNodes()
        assertTrue("expected only visible rows to be composed, got ${visibleItems.size}", visibleItems.size < 100)
        composeRule.onAllNodesWithText(stressName(999)).assertCountEquals(0)
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(stressName(999)))
        composeRule.onNodeWithText(stressName(999)).assertExists()
    }

    @Test
    fun itemSelectionStillDispatchesAfterExpansion() {
        val cacheTitle = stringRes(R.string.junk_group_system_cache)
        var toggledId: String? = null
        composeRule.setContent {
            MaterialTheme {
                JunkScanResultContent(
                    groups = listOf(CategoryCleanGroup(JunkCategory.CACHE, junkItems(3))),
                    checkedEmptyCategories = emptySet(),
                    selectedSummary = SelectionSummary(checkedCount = 3, checkedSize = 3L * 1024L),
                    onToggleCategorySelection = {},
                    onToggleItem = { toggledId = it.file.id },
                )
            }
        }

        composeRule.onNodeWithText(cacheTitle).performClick()
        composeRule.onNodeWithText(stressName(1)).performClick()
        composeRule.runOnIdle { assertEquals("id-1", toggledId) }
        composeRule.onNodeWithText(cacheTitle).performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText(stressName(1)).assertCountEquals(0)
    }

    private fun stringRes(id: Int): String = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private fun junkItems(count: Int): List<CleanItem> =
        (0 until count).map { index ->
            CleanItem(
                file =
                    JunkFileModel(
                        id = "id-$index",
                        path = "/storage/emulated/0/cache/${stressName(index)}",
                        name = stressName(index),
                        sizeBytes = 1024L,
                        category = JunkCategory.CACHE,
                        modifiedMillis = index.toLong(),
                    ),
            )
        }

    private fun stressName(index: Int): String = "stress_${index.toString().padStart(6, '0')}.tmp"
}
