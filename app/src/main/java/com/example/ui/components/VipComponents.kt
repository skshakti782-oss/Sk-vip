package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BigBadgeBlue
import com.example.ui.theme.BigBadgeSoft
import com.example.ui.theme.DeepSapphire
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.InkNavy
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.SlateText
import com.example.ui.theme.SmallBadgeSoft
import com.example.ui.theme.SmallBadgeTeal
import com.example.ui.theme.SoftBlueSurface
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.WingoGreen
import com.example.ui.theme.WingoGreenSoft
import com.example.ui.theme.WingoRed
import com.example.ui.theme.WingoRedSoft
import com.example.ui.theme.WingoViolet
import com.example.ui.theme.WingoVioletSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateTimeFmt {
    private val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private val dateTimeFmt = SimpleDateFormat("dd MMM, HH:mm:ss", Locale.getDefault())
    private val dateOnlyFmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    fun formatTime(millis: Long): String = timeFmt.format(Date(millis))
    fun formatDateTime(millis: Long): String = dateTimeFmt.format(Date(millis))
    fun formatDate(millis: Long): String = dateOnlyFmt.format(Date(millis))

    fun daysRemaining(expiryMillis: Long?): Long {
        if (expiryMillis == null) return 0L
        val diff = expiryMillis - System.currentTimeMillis()
        if (diff <= 0L) return 0L
        return TimeUnit.MILLISECONDS.toDays(diff) + 1L
    }
}

@Composable
fun NeonBlueGlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
    testTag: String = "neon_button"
) {
    val shape = RoundedCornerShape(16.dp)
    val gradient = if (enabled) {
        Brush.horizontalGradient(listOf(NeonCyan, ElectricBlue, RoyalCobalt))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFFB6C7E0), Color(0xFF9EB4D1)))
    }

    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .shadow(
                elevation = if (enabled) 14.dp else 0.dp,
                shape = shape,
                ambientColor = NeonCyan.copy(alpha = 0.55f),
                spotColor = ElectricBlue.copy(alpha = 0.65f)
            )
            .clip(shape)
            .background(gradient)
            .border(
                width = 1.dp,
                color = if (enabled) Color.White.copy(alpha = 0.45f) else Color.Transparent,
                shape = shape
            )
            .clickable(enabled = enabled && !loading, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = PureWhite,
                strokeWidth = 2.5.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = PureWhite,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun VipCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    borderColor: Color = HairlineBlue,
    containerColor: Color = PureWhite,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = ElectricBlue.copy(alpha = 0.08f),
                spotColor = ElectricBlue.copy(alpha = 0.12f)
            ),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

@Composable
fun WingoNumberBall(
    number: Int,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val brush = when (number) {
        0 -> Brush.linearGradient(listOf(WingoRed, WingoViolet))
        5 -> Brush.linearGradient(listOf(WingoGreen, WingoViolet))
        1, 3, 7, 9 -> Brush.linearGradient(listOf(Color(0xFF34D399), WingoGreen))
        else -> Brush.linearGradient(listOf(Color(0xFFF87171), WingoRed))
    }
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 4.dp,
                shape = CircleShape,
                spotColor = if (number % 2 == 1) WingoGreen.copy(alpha = 0.4f) else WingoRed.copy(alpha = 0.4f)
            )
            .clip(CircleShape)
            .background(brush)
            .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number.toString(),
            color = PureWhite,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.46f).sp
        )
    }
}

@Composable
fun BigSmallChip(sizeLabel: String, modifier: Modifier = Modifier) {
    val isBig = sizeLabel.equals("BIG", ignoreCase = true)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = if (isBig) BigBadgeSoft else SmallBadgeSoft,
        border = BorderStroke(1.dp, (if (isBig) BigBadgeBlue else SmallBadgeTeal).copy(alpha = 0.25f))
    ) {
        Text(
            text = if (isBig) "BIG" else "SMALL",
            color = if (isBig) BigBadgeBlue else SmallBadgeTeal,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ColorDotChip(primaryColor: String, hasViolet: Boolean, modifier: Modifier = Modifier) {
    val isGreen = primaryColor == "GREEN"
    val bg = when {
        hasViolet -> WingoVioletSoft
        isGreen -> WingoGreenSoft
        else -> WingoRedSoft
    }
    val fg = when {
        hasViolet -> WingoViolet
        isGreen -> WingoGreen
        else -> WingoRed
    }
    val label = when {
        hasViolet && isGreen -> "G + V"
        hasViolet && !isGreen -> "R + V"
        isGreen -> "GREEN"
        else -> "RED"
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isGreen) WingoGreen else WingoRed)
            )
            if (hasViolet) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(WingoViolet)
                )
            }
            Text(
                text = label,
                color = fg,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    tone: String, // SUCCESS, WARNING, ERROR, INFO
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (tone) {
        "SUCCESS" -> SuccessSoft to SuccessGreen
        "WARNING" -> AmberSoft to AmberWarning
        "ERROR" -> ErrorSoft to ErrorRed
        else -> SoftBlueSurface to ElectricBlue
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun BrandLogoAvatar(logoStyle: String, size: Dp = 44.dp) {
    when (logoStyle) {
        "BOT" -> Image(
            painter = painterResource(id = R.drawable.img_ai_bot),
            contentDescription = "AI Bot Logo",
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(14.dp))
                .border(1.5.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
            contentScale = ContentScale.Crop
        )
        "SHIELD" -> Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(NeonCyan, ElectricBlue, DeepSapphire))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = "Shield Logo",
                tint = PureWhite,
                modifier = Modifier.size(size * 0.56f)
            )
        }
        else -> Image(
            painter = painterResource(id = R.drawable.img_launcher_art),
            contentDescription = "SK VIP AI Panel Logo",
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(14.dp))
                .border(1.5.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun ExperimentalNoticeBanner(
    text: String = "Experimental statistical analysis of historical records only — not confirmed future results or guaranteed outcomes."
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SoftBlueSurface,
        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Disclaimer",
                tint = ElectricBlue,
                modifier = Modifier
                    .size(18.dp)
                    .padding(top = 1.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = DeepSapphire
            )
        }
    }
}

@Composable
fun FirebasePlaceholderNotice() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = AmberSoft,
        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = "Local sample AI notice",
                tint = AmberWarning,
                modifier = Modifier
                    .size(18.dp)
                    .padding(top = 1.dp)
            )
            Text(
                text = "Local Sample Mode: Cloud Gemini AI features require Firebase. AI Bot narrative summaries currently use on-device sample statistical analysis.",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = Color(0xFF78350F)
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = InkNavy
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun MonospacePeriodTag(period: String, modifier: Modifier = Modifier) {
    Text(
        text = period,
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = InkNavy,
        modifier = modifier
    )
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Rounded.AutoAwesome
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(SoftBlueSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricBlue,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = InkNavy)
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = SlateText)
    }
}

@Composable
fun FullScreenBg(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PureWhite, Color(0xFFF2F7FF), Color(0xFFEAF2FF))
                )
            )
    ) {
        content()
    }
}
