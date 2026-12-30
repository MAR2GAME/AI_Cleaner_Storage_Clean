package com.aicleanerstorage.spaceclean.base.designsystem.component

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.WindowManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.aicleanerstorage.spaceclean.R
import com.aicleanerstorage.spaceclean.base.designsystem.component.CleanXBlue
import com.aicleanerstorage.spaceclean.base.designsystem.component.CleanXMutedText
import com.aicleanerstorage.spaceclean.base.designsystem.component.CleanXPrimaryButton
import com.aicleanerstorage.spaceclean.base.designsystem.component.CleanXText
import com.aicleanerstorage.spaceclean.base.designsystem.theme.CleanXCardColor
import com.aicleanerstorage.spaceclean.base.designsystem.theme.CleanXCardShape

@Composable
fun TemperatureUnitDialog(
    selected: String,
    onDismiss: () -> Unit,
    onSelected: (String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CleanXCardColor,
        shape = CleanXCardShape,
        title = {
            Text(
                text = stringResource(R.string.settings_temperature_unit),
                color = CleanXText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TemperatureOption(unit = "F", selected = selected == "F", onClick = { onSelected("F") })
                TemperatureOption(unit = "C", selected = selected == "C", onClick = { onSelected("C") })
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun TemperatureOption(
    unit: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = unit,
            color = CleanXText,
            fontSize = 18.sp,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = CleanXBlue,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
fun SettingsRateDialog(
    onDismiss: () -> Unit,
    onRate: () -> Unit,
    onResult: (ifOk: Boolean) -> Unit = {},
) {
    var rating by remember { mutableIntStateOf(0) }
    var showFeedback by remember { mutableStateOf(false) }
    var reported by remember { mutableStateOf(false) }

    fun report(ifOk: Boolean) {
        if (reported) return
        reported = true
        onResult(ifOk)
    }

    fun close(ifOk: Boolean) {
        report(ifOk)
        onDismiss()
    }

    Dialog(
        onDismissRequest = { close(false) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        LaunchedEffect(dialogWindow) {
            dialogWindow?.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
        }
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { close(false) },
                        ),
            )
            if (showFeedback) {
                Surface(
                    modifier =
                        Modifier
                            .align(Alignment.Center)
                            .offset(y = (-41).dp)
                            .width(343.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {},
                            ),
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        RateFeedbackContent(onDismiss = { close(false) })
                    }
                }
            } else {
                RateSelectionContent(
                    rating = rating,
                    onRatingChange = { rating = it },
                    onSubmit = {
                        if (rating >= 4) {
                            close(true)
                            onRate()
                        } else {
                            showFeedback = true
                        }
                    },
                    onClose = { close(false) },
                    modifier = Modifier.align(Alignment.Center).offset(y = (-41).dp),
                )
            }
        }
    }
}

@Composable
private fun RateSelectionContent(
    rating: Int,
    onRatingChange: (Int) -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .width(343.dp)
                .height(299.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
    ) {
        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(274.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0xFFDFFFDC),
                            0.264f to Color.White,
                            1f to Color.White,
                        ),
                    ),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, top = 104.dp, end = 16.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Text(
                    text = stringResource(R.string.rate_title),
                    color = Color(0xFF282927),
                    fontSize = 24.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    repeat(5) { index ->
                        val selected = index < rating
                        Image(
                            painter = painterResource(R.drawable.rate_star_unselected),
                            contentDescription = null,
                            colorFilter =
                                ColorFilter.tint(
                                    if (selected) Color(0xFFFFC900) else Color(0xFFCACDCF),
                                ),
                            modifier =
                                Modifier
                                    .size(32.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { onRatingChange(index + 1) },
                                    ),
                        )
                    }
                }
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFD0FD91), Color(0xFF5DD595)),
                                ),
                            ).clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = rating > 0,
                                onClick = onSubmit,
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.submit),
                        color = Color(0xFF282927),
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            RateCloseButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
            )
        }
        Image(
            painter = painterResource(R.drawable.rate_hand),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopCenter).size(width = 111.dp, height = 110.dp),
        )
    }
}

@Composable
private fun RateCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = stringResource(R.string.close),
            tint = Color(0xFF282927),
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun RateFeedbackContent(onDismiss: () -> Unit) {
    Text(
        text = stringResource(R.string.rate_feedback_title),
        color = CleanXText,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
        text = stringResource(R.string.rate_feedback_message),
        color = CleanXMutedText,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(20.dp))
    CleanXPrimaryButton(
        text = stringResource(R.string.ok),
        onClick = onDismiss,
    )
}

fun openGooglePlayRatePage(context: Context) {
    val packageName = context.packageName
    val marketIntent =
        Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
            setPackage("com.android.vending")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    val webIntent =
        Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    runCatching {
        context.startActivity(marketIntent)
    }.recoverCatching {
        context.startActivity(webIntent)
    }
}
