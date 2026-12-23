package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.StatisticalSnapshot
import com.example.data.AiAnalysisEntity
import com.example.data.GameMode
import com.example.ui.components.DateTimeFmt
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ExperimentalNoticeBanner
import com.example.ui.components.FirebasePlaceholderNotice
import com.example.ui.components.MonospacePeriodTag
import com.example.ui.components.NeonBlueGlowButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VipCard
import com.example.ui.components.WingoNumberBall
import com.example.ui.theme.BigBadgeBlue
import com.example.ui.theme.DeepSapphire
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.InkNavy
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateText
import com.example.ui.theme.SmallBadgeTeal
import com.example.ui.theme.SoftBlueSurface
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.WingoGreen
import com.example.ui.theme.WingoRed
import com.example.ui.theme.WingoViolet
import kotlin.math.roundToInt

@Composable
fun AiBotScreen(
    selectedMode: String,
    aiBotEnabled: Boolean,
    aiAutoRefresh: Boolean,
    refreshCountdown: Int,
    isAnalyzing: Boolean,
    snapshot: StatisticalSnapshot?,
    analysisHistory: List<AiAnalysisEntity>,
    onSelectMode: (String) -> Unit,
    onToggleBot: (Boolean) -> Unit,
    onToggleAutoRefresh: (Boolean) -> Unit,
    onRefreshNow: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "AI Bot Analysis",
                subtitle = "Experimental historical statistics & frequency charts"
            )
        }

        // Clear placeholder/Firebase notice & experimental disclaimer
        item { FirebasePlaceholderNotice() }
        item { ExperimentalNoticeBanner() }

        // Mode switcher pills
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedMode == GameMode.WINGO_30S,
                    onClick = { onSelectMode(GameMode.WINGO_30S) },
                    label = { Text("WINGO 30 SECONDS", fontWeight = FontWeight.Bold) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ai_mode_30s"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue,
                        selectedLabelColor = PureWhite
                    )
                )
                FilterChip(
                    selected = selectedMode == GameMode.WINGO_1M,
                    onClick = { onSelectMode(GameMode.WINGO_1M) },
                    label = { Text("WINGO 1 MINUTE", fontWeight = FontWeight.Bold) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ai_mode_1m"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue,
                        selectedLabelColor = PureWhite
                    )
                )
            }
        }

        // AI Bot ON/OFF + Auto Refresh Control Card
        item {
            VipCard(borderColor = if (aiBotEnabled) NeonCyan.copy(alpha = 0.6f) else HairlineBlue) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_bot),
                        contentDescription = "AI Bot Core",
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.dp, if (aiBotEnabled) NeonCyan else HairlineBlue, RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (aiBotEnabled) "AI BOT: ACTIVE" else "AI BOT: OFF",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (aiBotEnabled) ElectricBlue else SlateText
                        )
                        Text(
                            text = if (aiBotEnabled && aiAutoRefresh) {
                                "Next auto-refresh in ${refreshCountdown}s"
                            } else if (aiBotEnabled) {
                                "Manual refresh mode"
                            } else {
                                "Paused — toggle ON to compute summaries"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                    Switch(
                        checked = aiBotEnabled,
                        onCheckedChange = onToggleBot,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = ElectricBlue
                        ),
                        modifier = Modifier.testTag("ai_bot_master_switch")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoftBlueSurface)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Automatic Analysis Refresh",
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepSapphire
                    )
                    Switch(
                        checked = aiAutoRefresh,
                        onCheckedChange = onToggleAutoRefresh,
                        enabled = aiBotEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = ElectricBlue
                        ),
                        modifier = Modifier.testTag("ai_auto_refresh_switch")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                NeonBlueGlowButton(
                    text = "REFRESH & LOG ANALYSIS",
                    icon = Icons.Rounded.Refresh,
                    loading = isAnalyzing,
                    enabled = aiBotEnabled,
                    onClick = onRefreshNow,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ai_refresh_button"
                )
            }
        }

        if (snapshot != null && snapshot.sampleSize > 0) {
            // Statistical Summary Card
            item {
                VipCard(borderColor = ElectricBlue.copy(alpha = 0.28f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Period Summary",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepSapphire
                            )
                            MonospacePeriodTag(period = snapshot.periodNumber)
                        }
                        StatusPill(label = "EXPERIMENTAL", tone = "WARNING")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = snapshot.narrativeSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkNavy
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SoftBlueSurface)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Most Frequent (Sample)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ElectricBlue
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                snapshot.hotNumbers.forEach { n ->
                                    WingoNumberBall(number = n, size = 32.dp)
                                }
                            }
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SoftBlueSurface)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Least Frequent (Sample)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                snapshot.coldNumbers.forEach { n ->
                                    WingoNumberBall(number = n, size = 32.dp)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Sample Size: ${snapshot.sampleSize} records",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                        Text(
                            text = "Latest Run: ${snapshot.latestStreakLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricBlue
                        )
                    }
                }
            }

            // Number Frequency Bar Chart (0–9)
            item {
                VipCard {
                    Text(
                        text = "Number Frequency Analysis (0–9)",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepSapphire
                    )
                    Text(
                        text = "Exact historical count over the latest ${snapshot.sampleSize} rounds",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    NumberFrequencyChart(counts = snapshot.numberCounts)
                }
            }

            // Big / Small Statistics
            item {
                val bigRatio = snapshot.bigCount.toFloat() / snapshot.sampleSize.toFloat()
                val bigPct = (bigRatio * 100f).roundToInt()
                val smallPct = 100 - bigPct
                VipCard {
                    Text(
                        text = "Big / Small Distribution",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepSapphire
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(RoundedCornerShape(11.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(maxOf(bigRatio, 0.05f))
                                .fillMaxSize()
                                .background(BigBadgeBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "BIG $bigPct%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(maxOf(1f - bigRatio, 0.05f))
                                .fillMaxSize()
                                .background(SmallBadgeTeal),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "SMALL $smallPct%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("BIG (5–9): ${snapshot.bigCount} times", style = MaterialTheme.typography.bodySmall, color = BigBadgeBlue)
                        Text("SMALL (0–4): ${snapshot.smallCount} times", style = MaterialTheme.typography.bodySmall, color = SmallBadgeTeal)
                    }
                }
            }

            // Color Frequency Analysis
            item {
                val total = snapshot.sampleSize.toFloat()
                VipCard {
                    Text(
                        text = "Colour Frequency Analysis",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepSapphire
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ColorFreqRow("GREEN (Odd: 1,3,5,7,9)", snapshot.greenCount, snapshot.greenCount / total, WingoGreen)
                    Spacer(modifier = Modifier.height(10.dp))
                    ColorFreqRow("RED (Even: 0,2,4,6,8)", snapshot.redCount, snapshot.redCount / total, WingoRed)
                    Spacer(modifier = Modifier.height(10.dp))
                    ColorFreqRow("VIOLET (Dual: 0,5)", snapshot.violetCount, snapshot.violetCount / total, WingoViolet)
                }
            }
        }

        // Analysis History List
        item {
            SectionHeader(
                title = "AI Analysis History",
                subtitle = "Saved experimental period summaries (${analysisHistory.size})"
            )
        }

        if (analysisHistory.isEmpty()) {
            item {
                VipCard {
                    EmptyStateView(
                        title = "No saved analyses yet",
                        subtitle = "Tap Refresh & Log Analysis above to store a statistical snapshot.",
                        icon = Icons.Rounded.AutoAwesome
                    )
                }
            }
        } else {
            items(analysisHistory.take(15), key = { it.id }) { log ->
                VipCard(padding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                label = if (log.gameMode == GameMode.WINGO_30S) "30S" else "1M",
                                tone = "INFO"
                            )
                            MonospacePeriodTag(period = log.periodNumber)
                        }
                        Text(
                            text = DateTimeFmt.formatTime(log.createdAtMillis),
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${log.dominantSize} ${log.dominantSizePct}%  •  ${log.dominantColor} ${log.dominantColorPct}%  •  Top: ${log.hotNumbersCsv}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = DeepSapphire
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = log.summaryText,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberFrequencyChart(counts: List<Int>) {
    val maxCount = (counts.maxOrNull() ?: 1).coerceAtLeast(1)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val barCount = 10
                val slotWidth = size.width / barCount
                val barWidth = slotWidth * 0.58f
                val maxBarHeight = size.height - 20.dp.toPx()

                for (i in 0 until barCount) {
                    val value = counts.getOrElse(i) { 0 }
                    val ratio = value.toFloat() / maxCount.toFloat()
                    val barHeight = (ratio * maxBarHeight).coerceAtLeast(6.dp.toPx())
                    val left = i * slotWidth + (slotWidth - barWidth) / 2f
                    val top = size.height - barHeight
                    val color = when (i) {
                        0, 5 -> WingoViolet
                        1, 3, 7, 9 -> WingoGreen
                        else -> WingoRed
                    }
                    drawRoundRect(
                        color = SoftBlueSurface,
                        topLeft = Offset(left, 16.dp.toPx()),
                        size = Size(barWidth, size.height - 16.dp.toPx()),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            for (i in 0..9) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = counts.getOrElse(i) { 0 }.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SlateText
                    )
                    Text(
                        text = i.toString(),
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = DeepSapphire
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorFreqRow(label: String, count: Int, ratio: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Text(label, style = MaterialTheme.typography.labelMedium, color = InkNavy)
            }
            Text(
                text = "$count (${(ratio * 100f).roundToInt()}%)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { ratio.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = SoftBlueSurface
        )
    }
}
