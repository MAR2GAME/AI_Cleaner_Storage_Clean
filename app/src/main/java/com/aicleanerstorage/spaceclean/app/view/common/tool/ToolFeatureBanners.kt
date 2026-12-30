package com.aicleanerstorage.spaceclean.app.view.common.tool

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aicleanerstorage.spaceclean.R
import com.aicleanerstorage.spaceclean.app.integration.Mar2Analytics
import com.aicleanerstorage.spaceclean.base.navigation.AppDestination
import kotlin.random.Random

private val CardBackground = Color(0xFFF6F7FB)
private val CardTitle = Color(0xFF1D2959)
private val CardSubtitle = Color(0xA61D2959)
private val CardAction = Color(0xFF4179FC)
private val CardRadius = 12.dp
private val CardHeight = 120.dp
private val CardIconSize = 44.dp
private val CardIconGap = 10.dp

val AllToolFeatures
    get() =
        listOf(
            ToolFeature(
                R.string.junk_removal,
                R.string.file_suggestion_junk_desc,
                AppDestination.JunkClean,
                R.drawable.ic_tool_feature_junk_clean,
                R.string.scan_now,
            ),
            ToolFeature(
                R.string.nav_device_info,
                R.string.common_tool_device_desc,
                AppDestination.DeviceInfo,
                R.drawable.ic_tool_feature_device_info,
                R.string.view_now,
            ),
            ToolFeature(
                R.string.nav_battery_info,
                R.string.common_tool_battery_desc,
                AppDestination.BatteryInfo,
                R.drawable.ic_tool_feature_battery_info,
                R.string.view_now,
            ),
            /*
            ToolFeature(
                R.string.nav_app_usage,
                R.string.common_tool_app_usage_desc,
                AppDestination.AppUsage,
                R.drawable.ic_toolbox_app_usage,
                R.string.view_now,
            ),
             */
            ToolFeature(
                R.string.nav_notification_cleaner,
                R.string.common_tool_notification_cleaner_desc,
                AppDestination.NotificationCleaner,
                R.drawable.ic_tool_feature_notification_cleaner,
                R.string.view_now,
            ),
            ToolFeature(
                R.string.nav_whatsapp_cleaner,
                R.string.common_tool_whatsapp_desc,
                AppDestination.WhatsAppCleaner,
                R.drawable.ic_tool_feature_whatsapp_cleaner,
                R.string.view_now,
            ),
            ToolFeature(
                R.string.nav_network_usage,
                R.string.common_tool_network_usage_desc,
                AppDestination.NetworkUsage,
                R.drawable.ic_tool_feature_network_usage,
                R.string.view_now,
            ),
            ToolFeature(
                R.string.nav_network_scan,
                R.string.common_tool_network_scan_desc,
                AppDestination.NetworkScan,
                R.drawable.ic_tool_feature_network_scan,
                R.string.scan_now,
            ),
            /*
            ToolFeature(
                R.string.nav_network_speed,
                R.string.common_tool_network_speed_desc,
                AppDestination.NetworkSpeed,
                R.drawable.ic_toolbox_network_speed,
                R.string.test_now,
            ),
             */
        )

@Composable
fun ToolFeatureBanners(
    onNavigateTool: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
    excludedDestinations: Set<AppDestination> = emptySet(),
    seed: Long? = null,
) {
    val generatedSeed = remember { Random.nextLong() }
    val effectiveSeed = seed ?: generatedSeed
    val features =
        remember(excludedDestinations, effectiveSeed) {
            selectRecommendedToolFeatures(
                features = AllToolFeatures,
                excludedDestinations = excludedDestinations,
                seed = effectiveSeed,
            )
        }

    Column(modifier = modifier.fillMaxWidth()) {
        features.forEachIndexed { index, feature ->
            ToolFeatureBanner(
                feature = feature,
                onClick = { handleToolFeatureBannerClick(feature.destination, onNavigateTool) },
            )
            if (index < features.lastIndex) Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun ToolFeatureBanners(
    features: List<ToolFeature>,
    onNavigateTool: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        features.forEachIndexed { index, feature ->
            ToolFeatureBanner(
                feature = feature,
                onClick = { handleToolFeatureBannerClick(feature.destination, onNavigateTool) },
            )
            if (index < features.lastIndex) Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

fun handleToolFeatureBannerClick(
    destination: AppDestination,
    onNavigateTool: (AppDestination) -> Unit,
) {
    Mar2Analytics.trackCoreFeatureClicked(destination)
    onNavigateTool(destination)
}

@Composable
private fun ToolFeatureBanner(
    feature: ToolFeature,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(CardHeight)
                .clip(RoundedCornerShape(CardRadius))
                .background(CardBackground)
                .clickable(onClick = onClick),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 20.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(feature.iconRes),
                contentDescription = null,
                modifier = Modifier.size(CardIconSize),
                contentScale = ContentScale.Fit,
            )
            Spacer(modifier = Modifier.width(CardIconGap))
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(feature.titleRes),
                    color = CardTitle,
                    fontSize = 20.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(feature.subtitleRes),
                    color = CardSubtitle,
                    fontSize = 16.sp,
                    lineHeight = 19.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = stringResource(feature.actionLabelRes),
            modifier =
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 76.dp, end = 16.dp),
            color = CardAction,
            fontSize = 20.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

fun selectRecommendedToolFeatures(
    features: List<ToolFeature>,
    excludedDestinations: Set<AppDestination> = emptySet(),
    seed: Long,
    limit: Int = 2,
): List<ToolFeature> =
    features
        .distinctBy { it.destination }
        .filterNot { it.destination in excludedDestinations }
        .shuffled(Random(seed))
        .take(limit.coerceAtLeast(0))
