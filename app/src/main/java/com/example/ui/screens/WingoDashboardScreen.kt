package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.StatisticalSnapshot
import com.example.data.AnnouncementEntity
import com.example.data.ApkReleaseEntity
import com.example.data.AppSettingsEntity
import com.example.data.GameMode
import com.example.data.UserEntity
import com.example.data.WingoResultEntity
import com.example.ui.components.BigSmallChip
import com.example.ui.components.BrandLogoAvatar
import com.example.ui.components.ColorDotChip
import com.example.ui.components.DateTimeFmt
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ExperimentalNoticeBanner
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
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.SlateText
import com.example.ui.theme.SmallBadgeTeal
import com.example.ui.theme.SoftBlueSurface
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.WingoGreen
import com.example.ui.theme.WingoRed
import com.example.viewmodel.LivePeriodState
import kotlin.math.roundToInt

@Composable
fun WingoDashboardScreen(
    settings: AppSettingsEntity,
    currentUser: UserEntity?,
    selectedMode: String,
    livePeriod: LivePeriodState,
    results: List<WingoResultEntity>,
    snapshot: StatisticalSnapshot?,
    announcements: List<AnnouncementEntity>,
    aiBotEnabled: Boolean,
    latestApk: ApkReleaseEntity?,
    onSelectMode: (String) -> Unit,
    onToggleAiBot: (Boolean) -> Unit,
    onOpenAiBot: () -> Unit,
    onOpenResults: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenApkCenter: () -> Unit
) {
    val modeResults = results.filter { it.gameMode == selectedMode }
    val activePeriod = if (selectedMode == GameMode.WINGO_30S) livePeriod.period30s else livePeriod.period1m
    val activeRemaining = if (selectedMode == GameMode.WINGO_30S) livePeriod.remaining30s else livePeriod.remaining1m
    val maxSeconds = if (selectedMode == GameMode.WINGO_30S) 30 else 60
    val activeAnnouncement = announcements.firstOrNull { it.isActive }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Branded Hero Banner Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = ElectricBlue.copy(alpha = 0.14f),
                        spotColor = ElectricBlue.copy(alpha = 0.22f)
                    ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, HairlineBlue),
                color = PureWhite
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_panel),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp),
                        contentScale = ContentScale.Crop,
                        alpha = 0.55f
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        PureWhite.copy(alpha = 0.94f),
                                        PureWhite.copy(alpha = 0.72f),
                                        SoftBlueSurface.copy(alpha = 0.50f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BrandLogoAvatar(logoStyle = settings.logoStyle, size = 48.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = settings.panelName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = DeepSapphire,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = settings.panelTagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            StatusPill(
                                label = when {
                                    currentUser?.role == "ADMIN" -> "ADMIN"
                                    currentUser?.membershipStatus == "ACTIVE" -> currentUser.activePlanName?.substringBefore(" ")?.uppercase() ?: "VIP"
                                    else -> "FREE"
                                },
                                tone = when {
                                    currentUser?.role == "ADMIN" -> "INFO"
                                    currentUser?.membershipStatus == "ACTIVE" -> "SUCCESS"
                                    else -> "WARNING"
                                }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = PureWhite.copy(alpha = 0.9f),
                                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (aiBotEnabled) NeonCyan else SlateText)
                                    )
                                    Text(
                                        text = if (aiBotEnabled) "AI Bot Ready" else "AI Bot Paused",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DeepSapphire
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "Upgrade Plan",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ElectricBlue,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenPlans)
                                    .padding(horizontal = 10.dp, vertical = 14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Announcement Banner
        if (activeAnnouncement != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SoftBlueSurface,
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ElectricBlue.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Campaign,
                                contentDescription = "Announcement",
                                tint = ElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeAnnouncement.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepSapphire
                            )
                            Text(
                                text = activeAnnouncement.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Wingo 30s / 1m Mode Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SoftBlueSurface)
                    .border(1.dp, HairlineBlue, RoundedCornerShape(18.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                GameModePill(
                    title = "WINGO 30 SECONDS",
                    subtitle = "Period ${livePeriod.remaining30s}s left",
                    selected = selectedMode == GameMode.WINGO_30S,
                    onClick = { onSelectMode(GameMode.WINGO_30S) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_wingo_30s")
                )
                GameModePill(
                    title = "WINGO 1 MINUTE",
                    subtitle = "Period ${livePeriod.remaining1m}s left",
                    selected = selectedMode == GameMode.WINGO_1M,
                    onClick = { onSelectMode(GameMode.WINGO_1M) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_wingo_1m")
                )
            }
        }

        // Live Period & Countdown Card
        item {
            VipCard(
                containerColor = PureWhite,
                borderColor = NeonCyan.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = ElectricBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (selectedMode == GameMode.WINGO_30S) "WINGO 30 SECONDS" else "WINGO 1 MINUTE",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ElectricBlue
                            )
                        }
                        Text(
                            text = "LIVE PERIOD",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                        Text(
                            text = activePeriod,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = DeepSapphire,
                            maxLines = 1
                        )
                        StatusPill(
                            label = "LOCAL PRACTICE FEED",
                            tone = "INFO"
                        )
                    }
                    CountdownRing(
                        remainingSeconds = activeRemaining,
                        totalSeconds = maxSeconds
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(HairlineBlue)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "HISTORICAL NUMBERS (0–9)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (modeResults.isEmpty()) {
                    Text(
                        text = "No results recorded yet for this mode.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(modeResults.take(12), key = { it.id }) { entry ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                WingoNumberBall(number = entry.number, size = 38.dp)
                                Text(
                                    text = if (entry.sizeLabel == "BIG") "B" else "S",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (entry.sizeLabel == "BIG") BigBadgeBlue else SmallBadgeTeal
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Statistical Distribution Row
        if (snapshot != null && snapshot.sampleSize > 0) {
            item {
                val bigPct = ((snapshot.bigCount * 100f) / snapshot.sampleSize).roundToInt()
                val smallPct = 100 - bigPct
                val greenPct = ((snapshot.greenCount * 100f) / snapshot.sampleSize).roundToInt()
                val redPct = 100 - greenPct
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniStatTile("BIG", "$bigPct%", "${snapshot.bigCount} draws", BigBadgeBlue, Modifier.weight(1f))
                    MiniStatTile("SMALL", "$smallPct%", "${snapshot.smallCount} draws", SmallBadgeTeal, Modifier.weight(1f))
                    MiniStatTile("GREEN", "$greenPct%", "${snapshot.greenCount} draws", WingoGreen, Modifier.weight(1f))
                    MiniStatTile("RED", "$redPct%", "${snapshot.redCount} draws", WingoRed, Modifier.weight(1f))
                }
            }
        }

        // AI Bot Quick Card
        item {
            VipCard(
                borderColor = ElectricBlue.copy(alpha = 0.30f),
                containerColor = PureWhite
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_bot),
                        contentDescription = "AI Bot",
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.5.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Bot Statistical Panel",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepSapphire
                        )
                        Text(
                            text = if (aiBotEnabled) "Experimental analysis active" else "Tap switch to enable",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                    Switch(
                        checked = aiBotEnabled,
                        onCheckedChange = onToggleAiBot,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = ElectricBlue
                        ),
                        modifier = Modifier.testTag("home_ai_bot_switch")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = snapshot?.narrativeSummary
                        ?: "Collecting historical distribution metrics for the current period.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                NeonBlueGlowButton(
                    text = "OPEN FULL AI BOT ANALYSIS",
                    icon = Icons.Rounded.AutoAwesome,
                    onClick = onOpenAiBot,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "open_ai_bot_button"
                )
            }
        }

        // Android APK Download Card
        item {
            VipCard(borderColor = ElectricBlue.copy(alpha = 0.25f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SoftBlueSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Android,
                            contentDescription = "Android APK",
                            tint = ElectricBlue,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Android APK Center",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DeepSapphire
                        )
                        Text(
                            text = if (latestApk != null) {
                                "Latest v${latestApk.versionName} • ${latestApk.fileSizeLabel}"
                            } else {
                                "View releases & verified APK links"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                    StatusPill(
                        label = if (latestApk?.downloadUrl?.startsWith("https://", true) == true) "READY" else "APK",
                        tone = if (latestApk?.downloadUrl?.startsWith("https://", true) == true) "SUCCESS" else "INFO"
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                NeonBlueGlowButton(
                    text = "OPEN APK DOWNLOAD CENTER",
                    icon = Icons.Rounded.Download,
                    onClick = onOpenApkCenter,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "home_open_apk_button"
                )
            }
        }

        // Disclaimer
        item {
            ExperimentalNoticeBanner()
        }

        // Recent Result History Header
        item {
            SectionHeader(
                title = "Recent Results",
                subtitle = "Last ${minOf(modeResults.size, 8)} ${if (selectedMode == GameMode.WINGO_30S) "30s" else "1m"} records",
                trailing = {
                    TextButton(
                        onClick = onOpenResults,
                        modifier = Modifier.testTag("view_all_results_button")
                    ) {
                        Text("View All", color = ElectricBlue, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (modeResults.isEmpty()) {
            item {
                VipCard {
                    EmptyStateView(
                        title = "No history yet",
                        subtitle = "Results appear here automatically as practice rounds complete or admin adds entries.",
                        icon = Icons.Rounded.History
                    )
                }
            }
        } else {
            items(modeResults.take(8), key = { "dash_${it.id}" }) { item ->
                VipCard(padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WingoNumberBall(number = item.number, size = 36.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            MonospacePeriodTag(period = item.periodNumber)
                            Text(
                                text = "${DateTimeFmt.formatTime(item.recordedAtMillis)} • ${if (item.source == "ADMIN_ENTRY") "Admin Entry" else "Practice"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                        BigSmallChip(item.sizeLabel)
                        ColorDotChip(item.primaryColor, item.hasViolet)
                    }
                }
            }
        }
    }
}

@Composable
private fun GameModePill(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) ElectricBlue else Color.Transparent,
        animationSpec = tween(220),
        label = "mode_pill_bg"
    )
    val contentColor = if (selected) PureWhite else DeepSapphire

    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .shadow(
                elevation = if (selected) 8.dp else 0.dp,
                shape = RoundedCornerShape(14.dp),
                spotColor = NeonCyan.copy(alpha = 0.5f)
            )
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) {
                    Brush.horizontalGradient(listOf(NeonCyan, ElectricBlue, RoyalCobalt))
                } else {
                    Brush.horizontalGradient(listOf(bg, bg))
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) PureWhite.copy(alpha = 0.88f) else SlateText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CountdownRing(remainingSeconds: Int, totalSeconds: Int) {
    val progress by animateFloatAsState(
        targetValue = (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(350),
        label = "countdown_ring"
    )
    val isFinalFive = remainingSeconds <= 5

    Box(
        modifier = Modifier.size(92.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            drawArc(
                color = SoftBlueSurface,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    if (isFinalFive) listOf(WingoRed, Color(0xFFF97316), WingoRed)
                    else listOf(NeonCyan, ElectricBlue, RoyalCobalt, NeonCyan)
                ),
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = remainingSeconds.toString().padStart(2, '0'),
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = if (isFinalFive) WingoRed else DeepSapphire
            )
            Text(
                text = "SEC",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = SlateText
            )
        }
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1
            )
            Text(
                text = value,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InkNavy,
                maxLines = 1
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = SlateText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
