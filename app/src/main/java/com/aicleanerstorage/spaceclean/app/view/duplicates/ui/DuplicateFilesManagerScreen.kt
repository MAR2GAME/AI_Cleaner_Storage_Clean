package com.aicleanerstorage.spaceclean.app.view.duplicates.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.aicleanerstorage.spaceclean.R
import com.aicleanerstorage.spaceclean.app.view.common.files.interaction.FileOperationPhase
import com.aicleanerstorage.spaceclean.app.view.common.files.ui.part.FileManagerScaffold
import com.aicleanerstorage.spaceclean.app.view.common.files.ui.part.FileManagerSelectAllAction
import com.aicleanerstorage.spaceclean.app.view.duplicates.interaction.DuplicateFilesAction
import com.aicleanerstorage.spaceclean.app.view.duplicates.interaction.DuplicateFilesManagerUiState
import com.aicleanerstorage.spaceclean.app.view.duplicates.ui.part.DuplicateFilesDeleteBottomBar
import com.aicleanerstorage.spaceclean.app.view.duplicates.ui.part.DuplicateFilesManagerContent

@Composable
fun DuplicateFilesManagerScreen(
    state: DuplicateFilesManagerUiState,
    onAction: (DuplicateFilesAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groupListState = rememberLazyListState()
    val groupDetailListStates = remember { mutableMapOf<Int, LazyListState>() }

    fun listStateForGroup(groupId: Int): LazyListState = groupDetailListStates.getOrPut(groupId) { LazyListState() }

    BackHandler { onAction(DuplicateFilesAction.BackClicked) }
    FileManagerScaffold(
        title = stringResource(R.string.nav_duplicate_files),
        onBack = { onAction(DuplicateFilesAction.BackClicked) },
        actions = {
            if (state.permissionGranted &&
                state.phase == FileOperationPhase.Browsing &&
                state.selectedGroupId == null
            ) {
                FileManagerSelectAllAction(
                    selected = state.allSelected,
                    onClick = { onAction(DuplicateFilesAction.SelectAllClicked) },
                )
            }
        },
        bottomBar = {
            if (state.permissionGranted &&
                (
                    state.phase == FileOperationPhase.Browsing ||
                        state.phase == FileOperationPhase.ConfirmDelete ||
                        state.phase == FileOperationPhase.NoResults
                )
            ) {
                DuplicateFilesDeleteBottomBar(state, onAction)
            }
        },
    ) {
        DuplicateFilesManagerContent(
            uiState = state,
            groupListState = groupListState,
            listStateForGroup = ::listStateForGroup,
            onOpenGroup = { onAction(DuplicateFilesAction.GroupClicked(it)) },
            onToggleFile = { onAction(DuplicateFilesAction.FileToggled(it)) },
            onAutoSelect = { onAction(DuplicateFilesAction.AutoSelectClicked) },
            onToggleGroupSelection = { onAction(DuplicateFilesAction.GroupSelectionToggled(it)) },
            onAcceptWarning = { onAction(DuplicateFilesAction.WarningConfirmed) },
            onNavigateTool = { destination -> onAction(DuplicateFilesAction.NavigationRequested(destination)) },
            onContinue = { onAction(DuplicateFilesAction.ContinueManagingClicked) },
        )
    }
}
