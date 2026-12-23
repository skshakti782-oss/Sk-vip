package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppSettingsEntity
import com.example.data.MembershipPlanEntity
import com.example.data.MembershipStatus
import com.example.data.PaymentRequestEntity
import com.example.data.PaymentStatus
import com.example.data.UserEntity
import com.example.ui.components.DateTimeFmt
import com.example.ui.components.ExperimentalNoticeBanner
import com.example.ui.components.MonospacePeriodTag
import com.example.ui.components.NeonBlueGlowButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VipCard
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DeepSapphire
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.InkNavy
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftBlueSurface
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun MembershipScreen(
    currentUser: UserEntity?,
    settings: AppSettingsEntity,
    plans: List<MembershipPlanEntity>,
    myRequests: List<PaymentRequestEntity>,
    onSubmitVerification: (planId: Long, upiRef: String, onSuccess: () -> Unit) -> Unit,
    onGoToAccount: () -> Unit
) {
    val activePlans = plans.filter { it.isActive }
    var selectedPlanForRequest by remember { mutableStateOf<MembershipPlanEntity?>(null) }
    var copiedFeedback by remember { mutableStateOf(false) }

    val daysLeft = DateTimeFmt.daysRemaining(currentUser?.membershipExpiryMillis)
    val isExpiringSoon = currentUser?.membershipStatus == MembershipStatus.ACTIVE &&
        currentUser.membershipExpiryMillis != null && daysLeft in 1..3

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // VIP Header Card
        item {
            VipCard(borderColor = NeonCyan.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vip_emblem),
                        contentDescription = "VIP Membership Emblem",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, HairlineBlue, RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Membership Dashboard",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepSapphire
                        )
                        Text(
                            text = "Educational analytics tiers & manual access verification",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                }
            }
        }

        // Informational Policy Notice
        item {
            ExperimentalNoticeBanner(
                text = "Displayed plan prices are informational only. Access to authorized educational features is activated after manual admin verification — no real-money betting or automated payment processing."
            )
        }

        // Current User Membership Status Card
        item {
            VipCard(
                borderColor = when (currentUser?.membershipStatus) {
                    MembershipStatus.ACTIVE -> ElectricBlue.copy(alpha = 0.5f)
                    MembershipStatus.EXPIRED -> AmberWarning.copy(alpha = 0.5f)
                    else -> HairlineBlue
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Current Status",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                        Text(
                            text = when {
                                currentUser == null -> "Guest Mode (Not Signed In)"
                                currentUser.role == "ADMIN" -> "Administrator Full Access"
                                !currentUser.activePlanName.isNullOrBlank() -> currentUser.activePlanName
                                else -> "Free Explorer"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DeepSapphire
                        )
                    }
                    StatusPill(
                        label = currentUser?.membershipStatus ?: "GUEST",
                        tone = when (currentUser?.membershipStatus) {
                            MembershipStatus.ACTIVE -> "SUCCESS"
                            MembershipStatus.PENDING -> "INFO"
                            MembershipStatus.EXPIRED -> "ERROR"
                            else -> "WARNING"
                        }
                    )
                }

                if (currentUser?.membershipExpiryMillis != null && currentUser.role != "ADMIN") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (currentUser.membershipStatus == MembershipStatus.ACTIVE) {
                            "Expires ${DateTimeFmt.formatDate(currentUser.membershipExpiryMillis)} ($daysLeft days left)"
                        } else {
                            "Expired on ${DateTimeFmt.formatDate(currentUser.membershipExpiryMillis)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )
                }

                if (isExpiringSoon) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Expiring in $daysLeft day(s)! Submit a renewal request below to avoid interruption.",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = Color(0xFF78350F)
                            )
                        }
                    }
                }

                if (currentUser == null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    NeonBlueGlowButton(
                        text = "SIGN IN / REGISTER TO REQUEST ACCESS",
                        onClick = onGoToAccount,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "membership_go_login_button"
                    )
                }
            }
        }

        // Plans List Header
        item {
            SectionHeader(
                title = "Available Tiers",
                subtitle = "Admin-configurable plans for informational display"
            )
        }

        items(activePlans, key = { it.id }) { plan ->
            PlanCard(
                plan = plan,
                isCurrent = currentUser?.activePlanId == plan.id && currentUser.membershipStatus == MembershipStatus.ACTIVE,
                onRequestClick = {
                    if (currentUser == null) {
                        onGoToAccount()
                    } else {
                        copiedFeedback = false
                        selectedPlanForRequest = plan
                    }
                }
            )
        }

        // User's Verification Request History
        if (currentUser != null && myRequests.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Verification History",
                    subtitle = "Your submitted manual UPI / access reference logs"
                )
            }
            items(myRequests, key = { "req_${it.id}" }) { req ->
                VipCard(padding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${req.planName} (${req.currencySymbol}${req.displayAmount.toInt()})",
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepSapphire
                            )
                            MonospacePeriodTag(period = "Ref: ${req.upiReference}")
                            Text(
                                text = DateTimeFmt.formatDateTime(req.createdAtMillis),
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                        StatusPill(
                            label = req.status,
                            tone = when (req.status) {
                                PaymentStatus.APPROVED -> "SUCCESS"
                                PaymentStatus.REJECTED -> "ERROR"
                                else -> "WARNING"
                            }
                        )
                    }
                    if (req.adminNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Admin Note: ${req.adminNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricBlue
                        )
                    }
                }
            }
        }
    }

    // Manual UPI Verification Request Dialog
    selectedPlanForRequest?.let { plan ->
        VerificationRequestDialog(
            plan = plan,
            settings = settings,
            copied = copiedFeedback,
            onCopied = { copiedFeedback = true },
            onDismiss = { selectedPlanForRequest = null },
            onSubmit = { ref ->
                onSubmitVerification(plan.id, ref) {
                    selectedPlanForRequest = null
                }
            }
        )
    }
}

@Composable
private fun PlanCard(
    plan: MembershipPlanEntity,
    isCurrent: Boolean,
    onRequestClick: () -> Unit
) {
    val accent = when (plan.tierCode.uppercase()) {
        "VIP" -> ElectricBlue
        "GOLD" -> GoldAccent
        "SILVER" -> Color(0xFF64748B)
        else -> Color(0xFF0EA5E9)
    }
    val features = plan.featuresCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    VipCard(
        borderColor = when {
            isCurrent -> ElectricBlue
            plan.isPopular -> NeonCyan
            else -> HairlineBlue
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (plan.tierCode == "VIP") Icons.Rounded.Star else Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = plan.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DeepSapphire
                )
            }
            when {
                isCurrent -> StatusPill("ACTIVE", "SUCCESS")
                plan.isPopular -> StatusPill("POPULAR", "INFO")
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${plan.currencySymbol}${plan.displayPrice.toInt()}",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = DeepSapphire
            )
            Text(
                text = "/ ${plan.durationDays} days • informational",
                style = MaterialTheme.typography.bodySmall,
                color = SlateText,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = plan.description, style = MaterialTheme.typography.bodySmall, color = SlateText)
        Spacer(modifier = Modifier.height(12.dp))
        features.forEach { feature ->
            Row(
                modifier = Modifier.padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(16.dp)
                )
                Text(text = feature, style = MaterialTheme.typography.bodySmall, color = InkNavy)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        NeonBlueGlowButton(
            text = if (isCurrent) "RENEW / EXTEND ${plan.tierCode}" else "REQUEST ACCESS",
            onClick = onRequestClick,
            modifier = Modifier.fillMaxWidth(),
            testTag = "plan_request_${plan.tierCode.lowercase()}"
        )
    }
}

@Composable
private fun VerificationRequestDialog(
    plan: MembershipPlanEntity,
    settings: AppSettingsEntity,
    copied: Boolean,
    onCopied: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var refText by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.QrCode2, contentDescription = null, tint = ElectricBlue)
                Text("Access Verification", style = MaterialTheme.typography.titleLarge, color = DeepSapphire)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${plan.name} • ${plan.currencySymbol}${plan.displayPrice.toInt()} (${plan.durationDays} days)",
                    style = MaterialTheme.typography.titleSmall,
                    color = ElectricBlue
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftBlueSurface,
                    border = BorderStroke(1.dp, HairlineBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = settings.upiAccountLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateText
                            )
                            Text(
                                text = settings.upiDisplayId,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = DeepSapphire
                            )
                        }
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(settings.upiDisplayId))
                                onCopied()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy UPI ID",
                                tint = ElectricBlue
                            )
                        }
                    }
                }
                if (copied) {
                    Text(
                        text = "UPI ID copied to clipboard.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue
                    )
                }
                OutlinedTextField(
                    value = refText,
                    onValueChange = {
                        refText = it
                        localError = null
                    },
                    label = { Text("UPI Reference / UTR ID") },
                    placeholder = { Text("e.g., 435612987012") },
                    singleLine = true,
                    isError = localError != null,
                    supportingText = {
                        Text(
                            localError ?: "Manual educational verification only — no automated gateway charge.",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = HairlineBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upi_reference_input")
                )
            }
        },
        confirmButton = {
            NeonBlueGlowButton(
                text = "SUBMIT REQUEST",
                onClick = {
                    if (refText.trim().length < 6) {
                        localError = "Enter at least 6 characters for the reference ID."
                    } else {
                        onSubmit(refText.trim())
                    }
                },
                testTag = "submit_verification_button"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SlateText)
            }
        }
    )
}
