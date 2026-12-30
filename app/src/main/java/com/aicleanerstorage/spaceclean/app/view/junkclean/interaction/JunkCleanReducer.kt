package com.aicleanerstorage.spaceclean.app.view.junkclean.interaction

import com.aicleanerstorage.spaceclean.R
import com.aicleanerstorage.spaceclean.base.mvi.UiText
import com.aicleanerstorage.spaceclean.base.util.FormatUtil
import com.aicleanerstorage.spaceclean.domain.error.JunkError
import com.aicleanerstorage.spaceclean.domain.model.junk.CleanupSummaryModel
import com.aicleanerstorage.spaceclean.domain.model.junk.JunkCategory
import com.aicleanerstorage.spaceclean.domain.model.junk.JunkFileModel
import com.aicleanerstorage.spaceclean.domain.model.junk.JunkScanResultModel

val DefaultResultDisplayCategories =
    listOf(
        JunkCategory.CACHE,
        JunkCategory.TEMP_FILE,
        JunkCategory.RESIDUAL,
        JunkCategory.APK,
        JunkCategory.LARGE_FILE,
    )

object JunkCleanReducer {
    fun reduce(
        state: JunkCleanUiState,
        action: JunkCleanAction,
    ): JunkCleanUiState =
        when (action) {
            is JunkCleanAction.ItemToggled -> toggleItem(state, action.itemId)
            is JunkCleanAction.CategoriesToggled -> toggleCategories(state, action.categories)
            else -> state
        }

    internal fun reduce(
        state: JunkCleanUiState,
        update: JunkCleanUpdate,
    ): JunkCleanUiState = reduceUpdate(state, update)

    private fun reduceUpdate(
        state: JunkCleanUiState,
        update: JunkCleanUpdate,
    ): JunkCleanUiState =
        when (update) {
            is JunkPermissionCheckStarted ->
                state.copy(
                    phase = JunkCleanPhase.CheckingPermission(update.request),
                    progress = if (update.request == JunkOperation.Scan) 0f else state.progress,
                    currentCategory = if (update.request == JunkOperation.Scan) null else state.currentCategory,
                    foundItemCount = if (update.request == JunkOperation.Scan) 0 else state.foundItemCount,
                    foundTotalSize = if (update.request == JunkOperation.Scan) 0L else state.foundTotalSize,
                    formattedFoundSize = if (update.request == JunkOperation.Scan) "0 B" else state.formattedFoundSize,
                    error = null,
                )

            is JunkPermissionDenied ->
                state.copy(
                    phase = if (update.request == JunkOperation.Scan) JunkCleanPhase.Idle else JunkCleanPhase.Preview,
                    progress = if (update.request == JunkOperation.Scan) 0f else state.progress,
                    currentCategory = if (update.request == JunkOperation.Scan) null else state.currentCategory,
                    foundItemCount = if (update.request == JunkOperation.Scan) 0 else state.foundItemCount,
                    foundTotalSize = if (update.request == JunkOperation.Scan) 0L else state.foundTotalSize,
                    formattedFoundSize = if (update.request == JunkOperation.Scan) "0 B" else state.formattedFoundSize,
                    error = null,
                    showStopDialog = false,
                    stopDialogPhase = null,
                )

            is JunkPermissionCheckRestored ->
                if (state.phase == JunkCleanPhase.CheckingPermission(update.request)) {
                    update.previous
                } else {
                    state
                }

            is JunkPermissionCheckDeferred -> state

            JunkScanStarted ->
                JunkCleanUiState(
                    phase = JunkCleanPhase.Scanning,
                )

            is JunkScanProgressUpdated ->
                state.takeIf { it.phase == JunkCleanPhase.Scanning }?.copy(
                    progress = update.progress,
                    currentCategory = update.currentCategory,
                    foundItemCount = update.foundItemCount,
                    foundTotalSize = update.foundTotalSize,
                    formattedFoundSize = FormatUtil.formatSize(update.foundTotalSize),
                    error = null,
                ) ?: state

            is JunkScanCompleted ->
                state.copy(
                    progress = 100f,
                    currentCategory = null,
                    foundItemCount = update.result.totalCount,
                    foundTotalSize = update.result.totalSize,
                    formattedFoundSize = FormatUtil.formatSize(update.result.totalSize),
                    session = state.session.copy(lastScan = update.result),
                    error = null,
                )

            is JunkPreviewLoaded -> publishPreparedPreview(state, update.preview)

            JunkPreviewLoadFailed ->
                state.copy(
                    phase = JunkCleanPhase.Failed(JunkOperation.Scan),
                    error = JunkError.NoData.toUiText(),
                )

            JunkCleaningRequested -> requestCleaning(state)

            is JunkCleanFilesSelected ->
                state.copy(session = state.session.copy(pendingCleanFiles = update.files))

            is JunkExecutionUpdated ->
                state.copy(session = state.session.copy(execution = update.execution))

            is JunkCleaningCompleted ->
                state.copy(
                    phase = JunkCleanPhase.CompleteAnimation,
                    cleanResult = update.summary,
                    showStopDialog = false,
                    stopDialogPhase = null,
                    session =
                        state.session.copy(
                            lastScan = update.remaining,
                            pendingCleanFiles = emptyList(),
                            execution = JunkCleanExecution(),
                        ),
                    error = null,
                )

            is JunkFailed ->
                state.copy(
                    phase = JunkCleanPhase.Failed(if (update.duringScan) JunkOperation.Scan else JunkOperation.Clean),
                    error = update.error.toUiText(),
                )

            JunkResultCleared ->
                state.copy(
                    phase = JunkCleanPhase.Idle,
                    cleanResult = CleanupSummaryModel(),
                    session = JunkCleanSession(),
                )

            JunkResultAnimationCompleted ->
                if (state.phase == JunkCleanPhase.CompleteAnimation) {
                    state.copy(phase = JunkCleanPhase.Complete)
                } else {
                    state
                }

            JunkActiveOperationCancelled ->
                state.copy(
                    phase = JunkCleanPhase.Idle,
                    session =
                        state.session.copy(
                            pendingCleanFiles = emptyList(),
                            execution = JunkCleanExecution(),
                        ),
                )

            is JunkCleaningStopped ->
                publishPreparedPreview(state, update.preview).copy(
                    stoppedSummary = update.summary,
                    showStopDialog = false,
                    stopDialogPhase = null,
                    session =
                        state.session.copy(
                            lastScan = update.preview.result,
                            pendingCleanFiles = emptyList(),
                            execution = JunkCleanExecution(),
                        ),
                )
            is JunkStopDialogShown ->
                state.copy(showStopDialog = true, stopDialogPhase = update.phase)

            JunkStopDialogDismissed ->
                state.copy(showStopDialog = false, stopDialogPhase = null)
        }

    private fun toggleItem(
        state: JunkCleanUiState,
        itemId: String,
    ): JunkCleanUiState {
        if (state.phase != JunkCleanPhase.Preview) return state
        val categoryIndex = state.groups.indexOfFirst { group -> group.items.any { it.file.id == itemId } }
        val group = state.groups.getOrNull(categoryIndex) ?: return state
        val groups = state.groups.toMutableList()
        groups[categoryIndex] =
            group.copy(
                items =
                    group.items.map { item ->
                        if (item.file.id == itemId) item.copy(isChecked = !item.isChecked) else item
                    },
            )
        return publishPreview(state, groups, state.checkedEmptyCategories - group.category)
    }

    private fun toggleCategories(
        state: JunkCleanUiState,
        categories: List<JunkCategory>,
    ): JunkCleanUiState {
        if (state.phase != JunkCleanPhase.Preview) return state
        val targetCategories = categories.distinct()
        val targetIndices =
            state.groups.mapIndexedNotNull { index, group ->
                index.takeIf { group.category in targetCategories && group.items.isNotEmpty() }
            }
        if (targetIndices.isEmpty()) {
            val category = targetCategories.firstOrNull() ?: return state
            val checkedEmptyCategories =
                if (category in state.checkedEmptyCategories) {
                    state.checkedEmptyCategories - category
                } else {
                    state.checkedEmptyCategories + category
                }
            return publishPreview(state, state.groups, checkedEmptyCategories)
        }

        val allChecked = targetIndices.flatMap { state.groups[it].items }.all { it.isChecked }
        val groups = state.groups.toMutableList()
        targetIndices.forEach { index ->
            val group = groups[index]
            groups[index] = group.copy(items = group.items.map { it.copy(isChecked = !allChecked) })
        }
        return publishPreview(state, groups, state.checkedEmptyCategories - targetCategories.toSet())
    }

    private fun requestCleaning(state: JunkCleanUiState): JunkCleanUiState {
        if (state.phase != JunkCleanPhase.Preview) return state
        if (state.groups.flatMap { it.items }.any { it.isChecked }) {
            return state.copy(
                phase = JunkCleanPhase.Cleaning,
                error = null,
            )
        }
        return state.copy(
            phase = JunkCleanPhase.Failed(JunkOperation.Clean),
            error =
                UiText.Res(
                    if (state.checkedEmptyCategories.isNotEmpty()) {
                        R.string.result_zero_byte_selection_hint
                    } else {
                        R.string.result_select_at_least_one
                    },
                ),
        )
    }

    internal fun buildPreview(
        result: JunkScanResultModel,
        selectedFiles: Set<JunkFileModel>? = null,
    ): JunkPreviewState {
        val groups =
            buildPreviewGroups(result).let { built ->
                if (selectedFiles == null) {
                    built
                } else {
                    built.map { group ->
                        group.copy(items = group.items.map { it.copy(isChecked = it.file in selectedFiles) })
                    }
                }
            }
        val checkedEmptyCategories =
            defaultEmptyCheckedCategories(groups)
                .filter { category ->
                    groups.firstOrNull { it.category == category }?.items?.isEmpty() ?: true
                }.toSet()
        return JunkPreviewState(
            result = result,
            groups = groups,
            checkedEmptyCategories = checkedEmptyCategories,
            selectedSummary =
                SelectionSummary(
                    checkedCount = groups.sumOf { it.checkedCount },
                    checkedSize = groups.sumOf { it.checkedSize },
                    checkedEmptyCategoryCount = checkedEmptyCategories.size,
                ),
        )
    }

    private fun publishPreparedPreview(
        state: JunkCleanUiState,
        preview: JunkPreviewState,
    ): JunkCleanUiState =
        state.copy(
            phase = JunkCleanPhase.Preview,
            stoppedSummary = null,
            groups = preview.groups,
            checkedEmptyCategories = preview.checkedEmptyCategories,
            selectedSummary = preview.selectedSummary,
            session = state.session.copy(lastScan = preview.result),
            error = null,
        )

    private fun publishPreview(
        state: JunkCleanUiState,
        groups: List<CategoryCleanGroup>,
        selectedEmptyCategories: Set<JunkCategory> = defaultEmptyCheckedCategories(groups),
    ): JunkCleanUiState {
        val checkedEmptyCategories =
            selectedEmptyCategories
                .filter { category ->
                    groups.firstOrNull { it.category == category }?.items?.isEmpty() ?: true
                }.toSet()
        return state.copy(
            phase = JunkCleanPhase.Preview,
            stoppedSummary = null,
            groups = groups,
            checkedEmptyCategories = checkedEmptyCategories,
            selectedSummary =
                SelectionSummary(
                    checkedCount = groups.sumOf { it.checkedCount },
                    checkedSize = groups.sumOf { it.checkedSize },
                    checkedEmptyCategoryCount = checkedEmptyCategories.size,
                ),
            error = null,
        )
    }

    private fun buildPreviewGroups(result: JunkScanResultModel) =
        result.categoryBreakdown.map { (category, files) ->
            CategoryCleanGroup(category, files.map { CleanItem(file = it) })
        }

    private fun defaultEmptyCheckedCategories(groups: List<CategoryCleanGroup>): Set<JunkCategory> {
        val groupsByCategory = groups.associateBy { it.category }
        val residualHasFiles =
            groupsByCategory[JunkCategory.RESIDUAL]?.items?.isNotEmpty() == true
        return DefaultResultDisplayCategories
            .filter { category ->
                when (category) {
                    JunkCategory.RESIDUAL -> !residualHasFiles
                    else -> groupsByCategory[category]?.items?.isEmpty() ?: true
                }
            }.toSet()
    }
}
