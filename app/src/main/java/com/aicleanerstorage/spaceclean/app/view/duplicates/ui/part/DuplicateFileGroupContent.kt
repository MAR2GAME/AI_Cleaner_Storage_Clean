package com.aicleanerstorage.spaceclean.app.view.duplicates.ui.part

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aicleanerstorage.spaceclean.R
import com.aicleanerstorage.spaceclean.app.view.common.files.ui.part.FileManagerDivider
import com.aicleanerstorage.spaceclean.app.view.common.files.ui.part.FileManagerListBottomPadding
import com.aicleanerstorage.spaceclean.app.view.common.files.ui.part.FileManagerPrimaryGreen
import com.aicleanerstorage.spaceclean.app.view.common.files.ui.part.FileManagerTextColor
import com.aicleanerstorage.spaceclean.app.view.common.files.ui.part.SelectionCircle
import com.aicleanerstorage.spaceclean.app.view.duplicates.interaction.DuplicateFileEntry
import com.aicleanerstorage.spaceclean.app.view.duplicates.interaction.DuplicateGroupItem
import com.aicleanerstorage.spaceclean.app.view.duplicates.interaction.duplicateFileKey
import com.aicleanerstorage.spaceclean.base.util.FormatUtil

@Composable
internal fun DuplicateFileGroupContent(
    group: DuplicateGroupItem,
    selectedFileKeys: Set<String>,
    listState: LazyListState,
    onToggleFile: (DuplicateFileEntry) -> Unit,
    onAutoSelect: () -> Unit,
    onToggleGroupSelection: () -> Unit,
) {
    val groupKeys = remember(group.files) { group.files.map(::duplicateFileKey).toSet() }
    val recommendedKeys =
        remember(group.files) {
            group.files
                .drop(1)
                .map(::duplicateFileKey)
                .toSet()
        }
    val selectedGroupKeys = selectedFileKeys.intersect(groupKeys)
    val autoSelectedExactly = recommendedKeys.isNotEmpty() && selectedGroupKeys == recommendedKeys

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = FileManagerListBottomPadding),
    ) {
        item(key = "duplicate-group-hero-top") { Spacer(modifier = Modifier.height(26.dp)) }
        item(key = "duplicate-group-hero") { DuplicateDetailHero() }
        item(key = "duplicate-group-title-gap") { Spacer(modifier = Modifier.height(6.dp)) }
        item(key = "duplicate-group-title") {
            DuplicateGroupTitle(
                group = group,
                onAutoSelect = onAutoSelect,
            )
        }
        item(key = "duplicate-group-title-bottom-gap") { Spacer(modifier = Modifier.height(34.dp)) }
        item(key = "duplicate-group-header") {
            DuplicateFileListHeader(
                group = group,
                autoSelectedExactly = autoSelectedExactly,
                onToggleGroupSelection = onToggleGroupSelection,
                hasFiles = group.files.isNotEmpty(),
            )
        }
        itemsIndexed(
            items = group.files,
            key = { index, file -> "duplicate-group-${group.id}-$index-${duplicateFileKey(file)}" },
        ) { index, file ->
            DuplicateFileListRowItem(
                file = file,
                selected = duplicateFileKey(file) in selectedFileKeys,
                onToggleSelection = if (group.group.hash == null && index == 0) null else ({ onToggleFile(file) }),
                isLast = index == group.files.lastIndex,
            )
        }
    }
}

@Composable
private fun DuplicateGroupTitle(
    group: DuplicateGroupItem,
    onAutoSelect: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text =
                if (group.group.hash == null) {
                    stringResource(R.string.duplicates_pending_verification, group.name)
                } else {
                    group.name
                },
            color = FileManagerTextColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (group.group.hash != null) {
            Spacer(modifier = Modifier.width(8.dp))
            DuplicateOutlineButton(
                text = stringResource(R.string.file_auto_select),
                onClick = onAutoSelect,
            )
        }
    }
}

@Composable
private fun DuplicateFileListHeader(
    group: DuplicateGroupItem,
    autoSelectedExactly: Boolean,
    onToggleGroupSelection: () -> Unit,
    hasFiles: Boolean,
) {
    val groupSize = remember(group.files) { group.files.sumOf { it.realFile?.sizeBytes ?: 0L } }
    val groupSizeLabel = remember(groupSize) { FormatUtil.formatSize(groupSize) }
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(
                    color = Color.White,
                    shape =
                        if (hasFiles) {
                            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        } else {
                            RoundedCornerShape(12.dp)
                        },
                ).padding(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 16.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(group.files.size.toString(), color = FileManagerTextColor, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${stringResource(R.string.nav_duplicate_files)}($groupSizeLabel)",
                    color = Color(0xFF999999),
                    fontSize = 16.sp,
                )
                Spacer(modifier = Modifier.weight(1f))
                DuplicateOutlineButton(
                    text = stringResource(if (autoSelectedExactly) R.string.file_unselect else R.string.file_select),
                    onClick = onToggleGroupSelection,
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            FileManagerDivider()
        }
    }
}

@Composable
private fun DuplicateFileListRowItem(
    file: DuplicateFileEntry,
    selected: Boolean,
    onToggleSelection: (() -> Unit)?,
    isLast: Boolean,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(
                    color = Color.White,
                    shape =
                        if (isLast) {
                            RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
                        } else {
                            RectangleShape
                        },
                ).padding(start = 16.dp, end = 16.dp, bottom = if (isLast) 20.dp else 0.dp),
    ) {
        DuplicateFileRow(
            file = file,
            selected = selected,
            onToggleSelection = onToggleSelection,
        )
        if (!isLast) {
            Spacer(modifier = Modifier.height(16.dp))
            FileManagerDivider()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DuplicateDetailHero() {
    Box(
        modifier = Modifier.size(167.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(119.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White),
        )
        DuplicateFileIconContainer()
    }
}

@Composable
internal fun DuplicateFileRow(
    file: DuplicateFileEntry,
    selected: Boolean,
    onToggleSelection: (() -> Unit)?,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DuplicateFileIcon(modifier = Modifier.size(44.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            val pathPrefix = duplicateFilePathPrefix(file)
            val fileName = duplicateFileName(file)
            Text(
                text = stringResource(R.string.file_path_label, pathPrefix),
                color = FileManagerTextColor,
                fontSize = 18.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = fileName,
                color = FileManagerTextColor,
                fontSize = 18.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(file.date, color = FileManagerTextColor, fontSize = 16.sp, lineHeight = 19.sp)
            if (file.note != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    localizedDuplicateFileNote(file.note),
                    color = FileManagerPrimaryGreen,
                    fontSize = 14.sp,
                    lineHeight = 17.sp,
                )
            }
        }
        if (onToggleSelection != null) {
            SelectionCircle(
                selected = selected,
                modifier = Modifier.clickable(onClick = onToggleSelection),
            )
        }
    }
}

@Composable
private fun DuplicateOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(26.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, FileManagerPrimaryGreen),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
    ) {
        Text(text, color = FileManagerPrimaryGreen, fontSize = 12.sp)
    }
}

@Composable
private fun localizedDuplicateFileNote(note: String): String =
    when (note) {
        "Removal not recommended" -> stringResource(R.string.file_removal_not_recommended)
        else -> note
    }

private fun duplicateFileName(file: DuplicateFileEntry): String =
    file.realFile?.name ?: file.path.substringAfterLast('/').ifBlank { file.path }

private fun duplicateFilePathPrefix(file: DuplicateFileEntry): String {
    val fullPath = file.path
    val fileName = duplicateFileName(file)
    val parent =
        if (fullPath.endsWith(fileName)) {
            fullPath.removeSuffix(fileName).trimEnd('/')
        } else {
            fullPath.substringBeforeLast('/', missingDelimiterValue = fullPath).trimEnd('/')
        }
    return if (parent.isBlank()) "/" else "$parent/"
}
