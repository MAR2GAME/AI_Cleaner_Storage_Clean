package com.aicleanerstorage.spaceclean.app.view.junkclean.ui.part

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aicleanerstorage.spaceclean.R
import com.aicleanerstorage.spaceclean.app.view.junkclean.interaction.CategoryCleanGroup
import com.aicleanerstorage.spaceclean.app.view.junkclean.interaction.CleanItem
import com.aicleanerstorage.spaceclean.app.view.junkclean.interaction.SelectionSummary
import com.aicleanerstorage.spaceclean.base.designsystem.component.CleanXSelectionCircle
import com.aicleanerstorage.spaceclean.base.util.FormatUtil
import com.aicleanerstorage.spaceclean.domain.model.junk.JunkCategory

@Composable
internal fun JunkScanResultContent(
    groups: List<CategoryCleanGroup>,
    checkedEmptyCategories: Set<JunkCategory>,
    selectedSummary: SelectionSummary,
    onToggleCategorySelection: (List<JunkCategory>) -> Unit,
    onToggleItem: (CleanItem) -> Unit,
    interactionsEnabled: Boolean = true,
    stoppedSummary: String? = null,
) {
    val rows = displayGroups(groups)
    var expandedIndex by remember { mutableStateOf(-1) }
    val interactions =
        JunkResultInteractions(
            interactionsEnabled = interactionsEnabled,
            checkedEmptyCategories = checkedEmptyCategories,
            onToggleExpanded = { index ->
                expandedIndex = if (expandedIndex == index) -1 else index
            },
            onToggleCategorySelection = onToggleCategorySelection,
            onToggleItem = onToggleItem,
        )
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = junkResultColumns(maxWidth)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = ResultPageHorizontalPadding,
                    end = ResultPageHorizontalPadding,
                    bottom = 24.dp,
                ),
        ) {
            junkResultTopItems(groups, stoppedSummary, selectedSummary)
            junkResultCategoryItems(rows, expandedIndex, columns, interactions)
        }
    }
}

private data class JunkResultInteractions(
    val interactionsEnabled: Boolean,
    val checkedEmptyCategories: Set<JunkCategory>,
    val onToggleExpanded: (Int) -> Unit,
    val onToggleCategorySelection: (List<JunkCategory>) -> Unit,
    val onToggleItem: (CleanItem) -> Unit,
)

private data class JunkResultCategoryLayout(
    val rowIndex: Int,
    val lastIndex: Int,
    val expandedIndex: Int,
    val columns: Int,
)

private data class JunkCategoryActions(
    val onToggleExpanded: () -> Unit,
    val onToggleCategorySelection: () -> Unit,
)

private fun LazyListScope.junkResultTopItems(
    groups: List<CategoryCleanGroup>,
    stoppedSummary: String?,
    selectedSummary: SelectionSummary,
) {
    item(key = "junk-top-spacer") { Spacer(modifier = Modifier.height(121.dp)) }
    if (stoppedSummary != null) {
        item(key = "junk-stopped-summary") { Text(text = stoppedSummary) }
    }
    item(key = "junk-summary") { SummaryCard(totalSize = selectedSummary.checkedSize) }
    if (groups.any { it.category != JunkCategory.CACHE && it.items.isNotEmpty() }) {
        item(key = "junk-review-hint") { Text(text = stringResource(R.string.junk_review_hint)) }
    }
    item(key = "junk-bottom-space") { Spacer(modifier = Modifier.height(24.dp)) }
}

private fun LazyListScope.junkResultCategoryItems(
    rows: List<ResultDisplayRow>,
    expandedIndex: Int,
    columns: Int,
    interactions: JunkResultInteractions,
) {
    rows.forEachIndexed { rowIndex, row ->
        junkResultCategory(
            row = row,
            layout = JunkResultCategoryLayout(rowIndex, rows.lastIndex, expandedIndex, columns),
            interactions = interactions,
        )
    }
}

private fun LazyListScope.junkResultCategory(
    row: ResultDisplayRow,
    layout: JunkResultCategoryLayout,
    interactions: JunkResultInteractions,
) {
    val isExpanded = layout.expandedIndex == layout.rowIndex && row.group.items.isNotEmpty()
    junkResultCategoryHeader(row, layout, interactions, isExpanded)
    if (isExpanded) {
        junkResultExpandedRows(row, layout, interactions)
    }
    if (layout.rowIndex != layout.lastIndex) {
        item(key = "junk-divider-${row.group.category.name}") { JunkResultDivider() }
    }
}

private fun LazyListScope.junkResultCategoryHeader(
    row: ResultDisplayRow,
    layout: JunkResultCategoryLayout,
    interactions: JunkResultInteractions,
    isExpanded: Boolean,
) {
    val isLastCategory = layout.rowIndex == layout.lastIndex
    val actions =
        JunkCategoryActions(
            onToggleExpanded = { interactions.onToggleExpanded(layout.rowIndex) },
            onToggleCategorySelection = { interactions.onToggleCategorySelection(row.categories) },
        )
    item(key = "junk-category-${row.group.category.name}") {
        val files = row.group.items
        val checked =
            files
                .takeIf { it.isNotEmpty() }
                ?.all { it.isChecked }
                ?: (row.group.category in interactions.checkedEmptyCategories)
        Box(
            modifier =
                Modifier.junkResultCardSegment(
                    topRounded = layout.rowIndex == 0,
                    bottomRounded = isLastCategory && !isExpanded,
                    topPadding = if (layout.rowIndex == 0) 16.dp else 0.dp,
                    bottomPadding = if (isLastCategory && !isExpanded) 16.dp else 0.dp,
                ),
        ) {
            JunkCategoryHeader(
                row = row,
                checked = checked,
                expanded = isExpanded,
                interactionsEnabled = interactions.interactionsEnabled,
                actions = actions,
            )
        }
    }
}

private fun LazyListScope.junkResultExpandedRows(
    row: ResultDisplayRow,
    layout: JunkResultCategoryLayout,
    interactions: JunkResultInteractions,
) {
    val files = row.group.items
    val rowCount = (files.size + layout.columns - 1) / layout.columns
    val isLastCategory = layout.rowIndex == layout.lastIndex
    items(
        count = rowCount,
        key = { chunkIndex ->
            val first = files[chunkIndex * layout.columns]
            "junk-row-${row.group.category.name}-${first.file.id}"
        },
        contentType = { "junk-row" },
    ) { chunkIndex ->
        val start = chunkIndex * layout.columns
        val end = minOf(start + layout.columns, files.size)
        val isLastRow = chunkIndex == rowCount - 1
        Box(
            modifier =
                Modifier.junkResultCardSegment(
                    topRounded = false,
                    bottomRounded = isLastCategory && isLastRow,
                    topPadding = if (chunkIndex == 0) 12.dp else 10.dp,
                    bottomPadding = if (isLastCategory && isLastRow) 16.dp else 0.dp,
                ),
        ) {
            JunkCategoryItemsRow(
                items = files.subList(start, end),
                enabled = interactions.interactionsEnabled,
                onToggleItem = interactions.onToggleItem,
            )
        }
    }
}

private fun Modifier.junkResultCardSegment(
    topRounded: Boolean,
    bottomRounded: Boolean,
    topPadding: Dp,
    bottomPadding: Dp,
): Modifier =
    fillMaxWidth()
        .clip(
            RoundedCornerShape(
                topStart = if (topRounded) ResultCardCorner else 0.dp,
                topEnd = if (topRounded) ResultCardCorner else 0.dp,
                bottomStart = if (bottomRounded) ResultCardCorner else 0.dp,
                bottomEnd = if (bottomRounded) ResultCardCorner else 0.dp,
            ),
        ).background(ResultCardBg)
        .padding(
            start = ResultCardHorizontalPadding,
            end = ResultCardHorizontalPadding,
            top = topPadding,
            bottom = bottomPadding,
        )

private fun junkResultColumns(maxWidth: Dp): Int {
    val cardArea = maxWidth - ResultPageHorizontalPadding * 2 - ResultCardHorizontalPadding * 2
    return ((cardArea + ResultItemSpacing) / (ResultItemWidth + ResultItemSpacing))
        .toInt()
        .coerceAtLeast(1)
}

@Composable
private fun JunkCategoryHeader(
    row: ResultDisplayRow,
    checked: Boolean,
    expanded: Boolean,
    interactionsEnabled: Boolean,
    actions: JunkCategoryActions,
) {
    val group = row.group
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier =
                Modifier
                    .weight(1f)
                    .clickable(enabled = interactionsEnabled && group.items.isNotEmpty()) {
                        actions.onToggleExpanded()
                    },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(row.titleRes),
                color = ResultNavy,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = ResultNavy,
                modifier = Modifier.size(24.dp),
            )
        }
        JunkCategorySelection(
            group = group,
            checked = checked,
            enabled = interactionsEnabled,
            onClick = actions.onToggleCategorySelection,
        )
    }
}

@Composable
private fun JunkCategorySelection(
    group: CategoryCleanGroup,
    checked: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.width(156.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = group.formattedTotalSize,
            color = ResultNavy,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.width(8.dp))
        CleanXSelectionCircle(
            selected = checked,
            modifier =
                Modifier
                    .size(24.dp)
                    .clickable(enabled = enabled, onClick = onClick),
        )
    }
}

@Composable
private fun JunkCategoryItemsRow(
    items: List<CleanItem>,
    enabled: Boolean,
    onToggleItem: (CleanItem) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ResultItemSpacing),
    ) {
        items.forEach { item ->
            JunkItemCard(
                item = item,
                enabled = enabled,
                modifier = Modifier.width(ResultItemWidth),
                onClick = { onToggleItem(item) },
            )
        }
    }
}

@Composable
private fun JunkResultDivider() {
    Box(
        modifier =
            Modifier.junkResultCardSegment(
                topRounded = false,
                bottomRounded = false,
                topPadding = 20.dp,
                bottomPadding = 20.dp,
            ),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(ResultDivider),
        )
    }
}

private val ResultCardCorner = 12.dp

private val ResultCardHorizontalPadding = 10.dp

private val ResultPageHorizontalPadding = 16.dp

private val ResultItemWidth = 55.dp

private val ResultItemSpacing = 16.dp

private val ResultCardBg = Color.White

private val ResultNavy = Color(0xFF282927)

private val ResultOrange = Color(0xFFFC7941)

private val ResultDivider = Color(0xFFD9D9D9)

private val ResultIconBg = Color(0xA6EFFFF2)

@Composable
private fun SummaryCard(totalSize: Long) {
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(96.dp),
        color = ResultCardBg,
        shape = RoundedCornerShape(12.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val illustrationSize = if (maxWidth < 320.dp) 72.dp else 88.dp
            SummaryIllustration(illustrationSize)
            SummaryTextRow(totalSize = totalSize, illustrationSize = illustrationSize)
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.SummaryIllustration(illustrationSize: Dp) {
    Image(
        painter = painterResource(id = R.drawable.junk_result_bucket_figma),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier =
            Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
                .size(illustrationSize),
    )
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.SummaryTextRow(
    totalSize: Long,
    illustrationSize: Dp,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .align(Alignment.CenterStart)
                .padding(start = 16.dp, end = illustrationSize + 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.occupying).let { if (it.endsWith(":")) it else "$it:" },
            color = ResultNavy,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = displayMainSize(totalSize),
            color = ResultOrange,
            fontSize = 33.85.sp,
            lineHeight = 39.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Right,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = displayUnit(totalSize),
            color = ResultNavy,
            fontSize = 18.46.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun JunkItemCard(
    item: CleanItem,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier =
            modifier.clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ResultIconBg),
                contentAlignment = Alignment.Center,
            ) {
                JunkItemIcon()
            }
            CleanXSelectionCircle(
                selected = item.isChecked,
                modifier = Modifier.align(Alignment.TopEnd),
                size = 21.dp,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text =
                if (item.file.duplicate?.let { it.hash == null } == true) {
                    stringResource(R.string.duplicates_pending_verification, item.name)
                } else {
                    item.name.ifBlank { stringResource(R.string.unnamed_file) }
                },
            color = Color(0xA62D3748),
            fontSize = 14.sp,
            lineHeight = 16.sp,
            maxLines = 1,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.formattedSize,
            color = Color(0xA62D3748),
            fontSize = 12.sp,
            lineHeight = 14.sp,
            maxLines = 1,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun JunkItemIcon() {
    Image(
        painter = painterResource(id = R.drawable.ic_junk_result_file),
        contentDescription = null,
        modifier = Modifier.size(24.dp),
    )
}

internal fun displayMainSize(size: Long): String {
    val formatted = FormatUtil.formatSize(size)
    return formatted.takeWhile { it.isDigit() || it == '.' }.ifBlank { "0" }
}

internal fun displayUnit(size: Long): String {
    val formatted = FormatUtil.formatSize(size)
    return formatted.dropWhile { it.isDigit() || it == '.' }.trim().ifBlank { "B" }
}

private data class ResultDisplayRow(
    @StringRes val titleRes: Int,
    val group: CategoryCleanGroup,
    val categories: List<JunkCategory>,
)

private fun displayGroups(groups: List<CategoryCleanGroup>): List<ResultDisplayRow> {
    fun row(
        @StringRes titleRes: Int,
        category: JunkCategory,
    ): ResultDisplayRow {
        val index = groups.indexOfFirst { it.category == category }
        val group = groups.getOrNull(index) ?: CategoryCleanGroup(category, emptyList())
        return ResultDisplayRow(titleRes = titleRes, group = group, categories = listOf(category))
    }

    return listOf(
        row(R.string.junk_group_system_cache, JunkCategory.CACHE),
        row(R.string.category_temp, JunkCategory.TEMP_FILE),
        row(R.string.junk_group_residual_junks, JunkCategory.RESIDUAL),
        row(R.string.junk_group_obsolete_apks, JunkCategory.APK),
        row(R.string.junk_group_other_junk_files, JunkCategory.LARGE_FILE),
    )
}
