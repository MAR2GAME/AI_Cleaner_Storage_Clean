package com.aicleanerstorage.spaceclean.app.view.common.files.ui.part

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aicleanerstorage.spaceclean.R
import com.aicleanerstorage.spaceclean.app.view.common.files.interaction.FileImageDisplayItem
import com.aicleanerstorage.spaceclean.app.view.common.files.interaction.FileListDisplayItem
import com.aicleanerstorage.spaceclean.app.view.common.files.interaction.FileListDisplayStyle
import com.aicleanerstorage.spaceclean.app.view.common.files.interaction.FileListIconKind
import com.aicleanerstorage.spaceclean.app.view.common.files.interaction.filterMediaGridItems
import com.aicleanerstorage.spaceclean.app.view.common.files.ui.part.FileManagerPrimaryGreen
import com.aicleanerstorage.spaceclean.base.designsystem.component.CleanXPillTabs
import com.aicleanerstorage.spaceclean.base.designsystem.component.CleanXTabItem

@Composable
fun FileManagerTopAction(
    actionText: String?,
    actionEnabled: Boolean = true,
    keepActiveAppearance: Boolean = false,
    onAction: () -> Unit = {},
) {
    if (actionText == null) return

    Text(
        text = actionText,
        color = FileManagerPrimaryGreen.copy(alpha = if (actionEnabled || keepActiveAppearance) 1f else 0.45f),
        fontSize = 16.sp,
        modifier = Modifier.clickable(enabled = actionEnabled) { onAction() },
    )
}

@Composable
fun FileManagerMediaGridView(params: FileManagerMediaGridParams) {
    val visibleItems =
        remember(params.items, params.selectedTabIndex) {
            filterMediaGridItems(
                params.tabs
                    .getOrNull(params.selectedTabIndex)
                    ?.title
                    .orEmpty(),
                params.items,
            )
        }
    val visibleIds = remember(visibleItems) { visibleItems.map { it.id }.toSet() }
    val allSelected = visibleItems.isNotEmpty() && params.selectedIds.containsAll(visibleItems.map { it.id })
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(params.scrollState)
                .padding(bottom = FileManagerListBottomPadding),
    ) {
        CleanXPillTabs(
            items = params.tabs.map { tab -> CleanXTabItem(localizedFileManagerTabTitle(tab.title)) },
            selectedIndex = params.selectedTabIndex,
            onSelected = params.onTabSelected,
        )
        Spacer(modifier = Modifier.height(18.dp))
        MediaGridCard(params, visibleItems, visibleIds, allSelected)
    }
}

@Composable
private fun MediaGridCard(
    params: FileManagerMediaGridParams,
    visibleItems: List<FileImageDisplayItem>,
    visibleIds: Set<Int>,
    allSelected: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FileManagerCardColor,
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FileManagerListCardHeader(
                count = visibleItems.size,
                selected = allSelected,
                onToggleAll = { params.onToggleVisibleItems(visibleIds) },
                title = stringResource(R.string.file_items),
            )
            MediaGridRows(params, visibleItems)
        }
    }
}

@Composable
private fun MediaGridRows(
    params: FileManagerMediaGridParams,
    visibleItems: List<FileImageDisplayItem>,
) {
    visibleItems.chunked(3).forEach { rowItems ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            rowItems.forEach { item ->
                MediaGridTile(
                    item = item,
                    selected = item.id in params.selectedIds,
                    onOpen = { params.onOpenDetail(item) },
                    onToggleSelection = { params.onSelect(item.id) },
                    showPlayBadge = params.showPlayBadge,
                    modifier = Modifier.weight(1f),
                )
            }
            repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
        }
    }
}

@Composable
fun FileManagerListView(params: FileManagerListParams) {
    LazyColumn(
        state = params.listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = FileManagerListBottomPadding),
    ) {
        item(key = "tabs") {
            CleanXPillTabs(
                items =
                    params.tabs.map { tab ->
                        CleanXTabItem(title = localizedFileManagerTabTitle(tab.title))
                    },
                selectedIndex = params.selectedTabIndex,
                onSelected = params.onTabSelected,
            )
        }
        item(key = "tabsGap") { Spacer(modifier = Modifier.height(18.dp)) }
        item(key = "listHeader") { FileListHeaderItem(params) }
        itemsIndexed(params.items, key = { _, item -> item.id }) { index, item ->
            FileListRowItem(params, item, isLast = index == params.items.lastIndex)
        }
    }
}

@Composable
private fun FileListHeaderItem(params: FileManagerListParams) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(
                    color = FileManagerCardColor,
                    shape =
                        if (params.items.isEmpty()) {
                            RoundedCornerShape(12.dp)
                        } else {
                            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        },
                ).padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 14.dp),
    ) {
        FileManagerListCardHeader(
            count = params.items.size,
            selected = params.allSelected,
            onToggleAll = params.onToggleAll,
            title = stringResource(R.string.file_items),
        )
    }
}

@Composable
private fun FileListRowItem(
    params: FileManagerListParams,
    item: FileListDisplayItem,
    isLast: Boolean,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(
                    color = FileManagerCardColor,
                    shape =
                        if (isLast) {
                            RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
                        } else {
                            RectangleShape
                        },
                ).padding(horizontal = 16.dp),
    ) {
        FileManagerListRow(
            item = item,
            selected = item.id in params.selectedIds,
            style = params.style,
            leadingIconRes = params.leadingIconRes,
            onOpen = { params.onOpenDetail(item) },
            onToggleSelection = { params.onSelect(item.id) },
        )
        if (!isLast) FileManagerDivider()
    }
}

@Composable
fun FileManagerAudioListView(params: FileManagerAudioListParams) {
    val visibleItems =
        remember(params.items, params.selectedTabIndex) {
            filterMediaGridItems(
                params.tabs
                    .getOrNull(params.selectedTabIndex)
                    ?.title
                    .orEmpty(),
                params.items,
            )
        }
    val visibleIds = remember(visibleItems) { visibleItems.map { it.id }.toSet() }
    val allSelected = visibleItems.isNotEmpty() && params.selectedIds.containsAll(visibleIds)
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(params.scrollState)
                .padding(bottom = FileManagerListBottomPadding),
    ) {
        CleanXPillTabs(
            items = params.tabs.map { tab -> CleanXTabItem(localizedFileManagerTabTitle(tab.title)) },
            selectedIndex = params.selectedTabIndex,
            onSelected = params.onTabSelected,
        )
        Spacer(modifier = Modifier.height(18.dp))
        AudioListCard(params, visibleItems, visibleIds, allSelected)
    }
}

@Composable
private fun AudioListCard(
    params: FileManagerAudioListParams,
    visibleItems: List<FileImageDisplayItem>,
    visibleIds: Set<Int>,
    allSelected: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FileManagerCardColor,
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            FileManagerListCardHeader(
                count = visibleItems.size,
                selected = allSelected,
                onToggleAll = { params.onToggleVisibleItems(visibleIds) },
                title = stringResource(R.string.file_items),
            )
            Spacer(modifier = Modifier.height(14.dp))
            visibleItems.forEachIndexed { index, item ->
                FileManagerMediaFileRow(
                    item = item,
                    selected = item.id in params.selectedIds,
                    iconResId = R.drawable.ic_file_manager_audios,
                    onOpen = { params.onOpenDetail(item) },
                    onToggleSelection = { params.onSelect(item.id) },
                )
                if (index != visibleItems.lastIndex) FileManagerDivider()
            }
        }
    }
}

@Composable
fun FileManagerListRow(
    item: FileListDisplayItem,
    selected: Boolean,
    style: FileListDisplayStyle,
    @DrawableRes leadingIconRes: Int? = null,
    onOpen: () -> Unit,
    onToggleSelection: () -> Unit,
) {
    val isDocumentsStyle = style == FileListDisplayStyle.Documents
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clickable { onOpen() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIconRes != null) {
            Image(
                painter = painterResource(id = leadingIconRes),
                contentDescription = null,
                modifier = Modifier.size(34.dp),
            )
        } else if (isDocumentsStyle) {
            Image(
                painter = painterResource(id = R.drawable.ic_file_manager_documents),
                contentDescription = null,
                modifier = Modifier.size(34.dp),
            )
        } else {
            FileManagerItemTypeIcon(kind = item.iconKind, modifier = Modifier.size(34.dp))
        }
        Spacer(modifier = Modifier.width(if (isDocumentsStyle) 14.dp else 12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = item.name,
                color = FileManagerNavy,
                fontSize = if (isDocumentsStyle) 17.sp else 18.sp,
                lineHeight = if (isDocumentsStyle) 21.sp else 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.meta,
                color = if (isDocumentsStyle) Color(0xFF7F91AA) else FileManagerMutedNavy,
                fontSize = 14.sp,
                lineHeight = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        SelectionCircle(
            selected = selected,
            modifier = Modifier.clickable { onToggleSelection() },
        )
    }
}

@Composable
fun FileManagerItemTypeIcon(
    kind: FileListIconKind,
    modifier: Modifier = Modifier,
) {
    val colors =
        when (kind) {
            FileListIconKind.LargeVideo -> listOf(Color(0xFFD92BFF), Color(0xFF921CF0))
            FileListIconKind.Document -> listOf(Color(0xFFFF943F), Color(0xFFFF7A21))
        }
    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(5.dp))
                .background(Brush.verticalGradient(colors)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector =
                when (kind) {
                    FileListIconKind.LargeVideo -> Icons.Default.PlayArrow
                    FileListIconKind.Document -> Icons.AutoMirrored.Filled.InsertDriveFile
                },
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun FileManagerListCardHeader(
    count: Int,
    selected: Boolean,
    onToggleAll: () -> Unit,
    title: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = count.toString(),
            color = FileManagerNavy,
            fontSize = 18.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = title,
            color = FileManagerMutedNavy,
            fontSize = 16.sp,
            lineHeight = 20.sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(if (selected) R.string.file_unselect_all else R.string.file_select_all),
            color = FileManagerPrimaryGreen,
            fontSize = 16.sp,
            lineHeight = 20.sp,
        )
        Spacer(modifier = Modifier.width(8.dp))
        SelectionCircle(selected = selected, modifier = Modifier.clickable { onToggleAll() })
    }
}

@Composable
fun FileManagerDivider(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(FileManagerDividerColor),
    )
}

@Composable
private fun MediaGridTile(
    item: FileImageDisplayItem,
    selected: Boolean,
    onOpen: () -> Unit,
    onToggleSelection: () -> Unit,
    showPlayBadge: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(96.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(item.colors))
                .clickable { onOpen() },
    ) {
        FileManagerRealImage(item = item)
        if (showPlayBadge) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .size(31.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        SelectionCircle(
            selected = selected,
            modifier =
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .clickable { onToggleSelection() },
        )
    }
}

@Composable
private fun FileManagerMediaFileRow(
    item: FileImageDisplayItem,
    selected: Boolean,
    iconResId: Int,
    onOpen: () -> Unit,
    onToggleSelection: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clickable { onOpen() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = iconResId),
            contentDescription = null,
            modifier = Modifier.size(44.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = item.name.ifBlank { item.sizeLabel },
                color = FileManagerNavy,
                fontSize = 18.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.meta.ifBlank { item.sizeLabel },
                color = FileManagerMutedNavy,
                fontSize = 14.sp,
                lineHeight = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        SelectionCircle(
            selected = selected,
            modifier = Modifier.clickable { onToggleSelection() },
        )
    }
}
