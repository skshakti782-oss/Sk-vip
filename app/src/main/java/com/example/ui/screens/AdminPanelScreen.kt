package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountStatus
import com.example.data.ActivityLogEntity
import com.example.data.AiAnalysisEntity
import com.example.data.AnnouncementEntity
import com.example.data.ApkReleaseEntity
import com.example.data.AppSettingsEntity
import com.example.data.MembershipPlanEntity
import com.example.data.MembershipStatus
import com.example.data.PaymentRequestEntity
import com.example.data.PaymentStatus
import com.example.data.UserEntity
import com.example.data.WingoResultEntity
import com.example.ui.components.DateTimeFmt
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MonospacePeriodTag
import com.example.ui.components.NeonBlueGlowButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VipCard
import com.example.ui.theme.DeepSapphire
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftBlueSurface
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SuccessGreen

private enum class AdminSection(val title: String) {
    OVERVIEW("Overview"),
    PLANS("Plans"),
    USERS("Users"),
    PAYMENTS("Payments"),
    RESULTS("Results"),
    APK("APK"),
    SETTINGS("AI & Brand"),
    ALERTS("Alerts & Logs")
}

@Composable
fun AdminPanelScreen(
    settings: AppSettingsEntity,
    users: List<UserEntity>,
    plans: List<MembershipPlanEntity>,
    paymentRequests: List<PaymentRequestEntity>,
    results: List<WingoResultEntity>,
    analyses: List<AiAnalysisEntity>,
    announcements: List<AnnouncementEntity>,
    activityLogs: List<ActivityLogEntity>,
    apkReleases: List<ApkReleaseEntity>,
    onBack: () -> Unit,
    onSavePlan: (MembershipPlanEntity, () -> Unit) -> Unit,
    onDeletePlan: (MembershipPlanEntity) -> Unit,
    onToggleUserStatus: (Long) -> Unit,
    onAssignMembership: (Long, MembershipPlanEntity) -> Unit,
    onRevokeMembership: (Long) -> Unit,
    onProcessPayment: (Long, Boolean, String) -> Unit,
    onAddResult: (String, String, Int, () -> Unit) -> Unit,
    onUpdateResult: (WingoResultEntity, String, Int, () -> Unit) -> Unit,
    onDeleteResult: (WingoResultEntity) -> Unit,
    onUpdateSettings: (AppSettingsEntity) -> Unit,
    onSaveAnnouncement: (String, String, Boolean, () -> Unit) -> Unit,
    onToggleAnnouncement: (AnnouncementEntity) -> Unit,
    onDeleteAnnouncement: (AnnouncementEntity) -> Unit,
    onSaveApkRelease: (ApkReleaseEntity, () -> Unit) -> Unit,
    onDeleteApkRelease: (ApkReleaseEntity) -> Unit
) {
    BackHandler { onBack() }

    var section by remember { mutableStateOf(AdminSection.OVERVIEW) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header Bar
        Surface(
            color = PureWhite,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, HairlineBlue)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Account",
                            tint = DeepSapphire
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Control Panel",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepSapphire
                        )
                        Text(
                            text = "Role-verified management for ${settings.panelName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                    StatusPill("ADMIN", "INFO")
                    Spacer(modifier = Modifier.width(8.dp))
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AdminSection.entries) { item ->
                        FilterChip(
                            selected = section == item,
                            onClick = { section = item },
                            label = { Text(item.title, fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_tab_${item.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }
        }

        when (section) {
            AdminSection.OVERVIEW -> AdminOverviewTab(users, plans, paymentRequests, results, analyses)
            AdminSection.PLANS -> AdminPlansTab(plans, onSavePlan, onDeletePlan)
            AdminSection.USERS -> AdminUsersTab(users, plans, onToggleUserStatus, onAssignMembership, onRevokeMembership)
            AdminSection.PAYMENTS -> AdminPaymentsTab(paymentRequests, onProcessPayment)
            AdminSection.RESULTS -> AdminResultsTab(results, onAddResult, onUpdateResult, onDeleteResult)
            AdminSection.APK -> AdminApkTab(apkReleases, onSaveApkRelease, onDeleteApkRelease)
            AdminSection.SETTINGS -> AdminSettingsTab(settings, onUpdateSettings)
            AdminSection.ALERTS -> AdminAlertsAndLogsTab(announcements, activityLogs, onSaveAnnouncement, onToggleAnnouncement, onDeleteAnnouncement)
        }
    }
}

@Composable
private fun AdminOverviewTab(
    users: List<UserEntity>,
    plans: List<MembershipPlanEntity>,
    paymentRequests: List<PaymentRequestEntity>,
    results: List<WingoResultEntity>,
    analyses: List<AiAnalysisEntity>
) {
    val activeSubs = users.count { it.membershipStatus == MembershipStatus.ACTIVE && it.role != "ADMIN" }
    val pendingReqs = paymentRequests.count { it.status == PaymentStatus.PENDING }
    val approvedTotal = paymentRequests.filter { it.status == PaymentStatus.APPROVED }.sumOf { it.displayAmount }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Dashboard Statistics", "Real-time on-device database overview")
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminMetricCard("Users", users.size.toString(), "Registered", ElectricBlue, Modifier.weight(1f))
                AdminMetricCard("Active Plans", activeSubs.toString(), "Paid tiers", SuccessGreen, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminMetricCard("Pending Refs", pendingReqs.toString(), "Need review", Color(0xFFD97706), Modifier.weight(1f))
                AdminMetricCard("Info Total", "₹${approvedTotal.toInt()}", "Approved refs", DeepSapphire, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminMetricCard("Result Rows", results.size.toString(), "30s & 1m", ElectricBlue, Modifier.weight(1f))
                AdminMetricCard("AI Logs", analyses.size.toString(), "Sample stats", Color(0xFF8B5CF6), Modifier.weight(1f))
            }
        }
        item {
            VipCard {
                Text("AI Bot Statistical Performance", style = MaterialTheme.typography.titleMedium, color = DeepSapphire)
                Spacer(modifier = Modifier.height(6.dp))
                val avgSample = if (analyses.isNotEmpty()) analyses.map { it.sampleSize }.average().toInt() else 0
                val bigDominant = analyses.count { it.dominantSize == "BIG" }
                val smallDominant = analyses.size - bigDominant
                Text("• Total saved analyses: ${analyses.size}", style = MaterialTheme.typography.bodySmall, color = SlateText)
                Text("• Average historical window: $avgSample rounds", style = MaterialTheme.typography.bodySmall, color = SlateText)
                Text("• Dominant BIG vs SMALL snapshots: $bigDominant BIG / $smallDominant SMALL", style = MaterialTheme.typography.bodySmall, color = SlateText)
                Text("• Mode: Local experimental statistics (Firebase AI Logic disabled)", style = MaterialTheme.typography.bodySmall, color = ElectricBlue)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Note: ${plans.size} membership tiers configured.", style = MaterialTheme.typography.labelSmall, color = SlateText)
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    VipCard(modifier = modifier, borderColor = accent.copy(alpha = 0.3f)) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = accent)
        Text(value, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = DeepSapphire)
        Text(sub, style = MaterialTheme.typography.bodySmall, color = SlateText)
    }
}

@Composable
private fun AdminPlansTab(
    plans: List<MembershipPlanEntity>,
    onSavePlan: (MembershipPlanEntity, () -> Unit) -> Unit,
    onDeletePlan: (MembershipPlanEntity) -> Unit
) {
    var editingPlan by remember { mutableStateOf<MembershipPlanEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Manage Membership Plans",
                subtitle = "Add, edit, delete & configure displayed prices"
            )
        }
        item {
            NeonBlueGlowButton(
                text = "ADD NEW PLAN",
                icon = Icons.Rounded.Add,
                onClick = { showCreate = true },
                modifier = Modifier.fillMaxWidth(),
                testTag = "admin_add_plan_button"
            )
        }
        items(plans, key = { it.id }) { plan ->
            VipCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(plan.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepSapphire)
                        Text(
                            "${plan.currencySymbol}${plan.displayPrice.toInt()} • ${plan.durationDays} days • ${plan.tierCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricBlue
                        )
                        Text(plan.description, style = MaterialTheme.typography.bodySmall, color = SlateText)
                    }
                    Row {
                        IconButton(onClick = { editingPlan = plan }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit plan", tint = ElectricBlue)
                        }
                        IconButton(onClick = { onDeletePlan(plan) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete plan", tint = ErrorRed)
                        }
                    }
                }
            }
        }
    }

    if (showCreate || editingPlan != null) {
        PlanEditorDialog(
            initial = editingPlan,
            onDismiss = {
                showCreate = false
                editingPlan = null
            },
            onSave = { updated ->
                onSavePlan(updated) {
                    showCreate = false
                    editingPlan = null
                }
            }
        )
    }
}

@Composable
private fun PlanEditorDialog(
    initial: MembershipPlanEntity?,
    onDismiss: () -> Unit,
    onSave: (MembershipPlanEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var price by remember { mutableStateOf(initial?.displayPrice?.toInt()?.toString() ?: "499") }
    var days by remember { mutableStateOf(initial?.durationDays?.toString() ?: "30") }
    var tierCode by remember { mutableStateOf(initial?.tierCode ?: "VIP") }
    var desc by remember { mutableStateOf(initial?.description ?: "") }
    var features by remember { mutableStateOf(initial?.featuresCsv ?: "Historical Stats|AI Bot Access") }
    var isPopular by remember { mutableStateOf(initial?.isPopular ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (initial == null) "Create Plan" else "Edit Plan") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Plan Name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = price, onValueChange = { price = it.filter { ch -> ch.isDigit() } }, label = { Text("Price (₹)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = days, onValueChange = { days = it.filter { ch -> ch.isDigit() } }, label = { Text("Days") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = tierCode, onValueChange = { tierCode = it.uppercase() }, label = { Text("Tier Code (BASIC/SILVER/GOLD/VIP)") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Short Description") }, maxLines = 2)
                OutlinedTextField(value = features, onValueChange = { features = it }, label = { Text("Features (pipe | separated)") }, maxLines = 2)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Mark as Popular", style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = isPopular,
                        onCheckedChange = { isPopular = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = ElectricBlue)
                    )
                }
            }
        },
        confirmButton = {
            NeonBlueGlowButton(
                text = "SAVE PLAN",
                onClick = {
                    onSave(
                        MembershipPlanEntity(
                            id = initial?.id ?: 0L,
                            name = name.trim(),
                            displayPrice = price.toDoubleOrNull() ?: 0.0,
                            currencySymbol = initial?.currencySymbol ?: "₹",
                            durationDays = days.toIntOrNull() ?: 30,
                            description = desc.trim(),
                            featuresCsv = features.trim(),
                            tierCode = tierCode.ifBlank { "BASIC" },
                            isPopular = isPopular,
                            isActive = true
                        )
                    )
                }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AdminUsersTab(
    users: List<UserEntity>,
    plans: List<MembershipPlanEntity>,
    onToggleUserStatus: (Long) -> Unit,
    onAssignMembership: (Long, MembershipPlanEntity) -> Unit,
    onRevokeMembership: (Long) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var assignTarget by remember { mutableStateOf<UserEntity?>(null) }

    val filtered = users.filter {
        search.isBlank() || it.name.contains(search, true) || it.email.contains(search, true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Manage Users", "Activate, deactivate & assign memberships")
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search user name or email") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, unfocusedBorderColor = HairlineBlue),
                modifier = Modifier.fillMaxWidth()
            )
        }
        items(filtered, key = { it.id }) { u ->
            VipCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(u.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepSapphire)
                        Text(u.email, style = MaterialTheme.typography.bodySmall, color = SlateText)
                        Text(
                            text = "Plan: ${u.activePlanName ?: "None"} (${u.membershipStatus})",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricBlue
                        )
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusPill(u.role, if (u.role == "ADMIN") "INFO" else "SUCCESS")
                        StatusPill(u.accountStatus, if (u.accountStatus == AccountStatus.ACTIVE) "SUCCESS" else "ERROR")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { assignTarget = u },
                        border = BorderStroke(1.dp, ElectricBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Assign Plan", color = ElectricBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    if (u.role != "ADMIN") {
                        OutlinedButton(
                            onClick = { onToggleUserStatus(u.id) },
                            border = BorderStroke(1.dp, if (u.accountStatus == AccountStatus.ACTIVE) ErrorRed else SuccessGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = if (u.accountStatus == AccountStatus.ACTIVE) Icons.Rounded.Block else Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = if (u.accountStatus == AccountStatus.ACTIVE) ErrorRed else SuccessGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (u.accountStatus == AccountStatus.ACTIVE) "Deactivate" else "Activate",
                                color = if (u.accountStatus == AccountStatus.ACTIVE) ErrorRed else SuccessGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    assignTarget?.let { user ->
        AlertDialog(
            onDismissRequest = { assignTarget = null },
            containerColor = PureWhite,
            title = { Text("Manage ${user.name}'s Plan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    plans.forEach { plan ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp)),
                            color = SoftBlueSurface,
                            border = BorderStroke(1.dp, HairlineBlue),
                            onClick = {
                                onAssignMembership(user.id, plan)
                                assignTarget = null
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(plan.name, fontWeight = FontWeight.Bold, color = DeepSapphire)
                                Text("${plan.durationDays}d", color = ElectricBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    TextButton(
                        onClick = {
                            onRevokeMembership(user.id)
                            assignTarget = null
                        }
                    ) {
                        Text("Revoke Active Membership", color = ErrorRed)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { assignTarget = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun AdminPaymentsTab(
    requests: List<PaymentRequestEntity>,
    onProcessPayment: (Long, Boolean, String) -> Unit
) {
    var reviewTarget by remember { mutableStateOf<Pair<PaymentRequestEntity, Boolean>?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Payment Verification History",
                subtitle = "Review manual UPI access references & activate subscriptions"
            )
        }
        if (requests.isEmpty()) {
            item {
                VipCard {
                    EmptyStateView(
                        title = "No verification requests",
                        subtitle = "Submitted user UPI references will appear here for manual review."
                    )
                }
            }
        } else {
            items(requests, key = { it.id }) { req ->
                VipCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${req.planName} • ${req.currencySymbol}${req.displayAmount.toInt()}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepSapphire)
                            Text("${req.userName} (${req.userEmail})", style = MaterialTheme.typography.bodySmall, color = SlateText)
                            MonospacePeriodTag("UTR/Ref: ${req.upiReference}")
                            Text(DateTimeFmt.formatDateTime(req.createdAtMillis), style = MaterialTheme.typography.bodySmall, color = SlateText)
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
                    if (req.status == PaymentStatus.PENDING) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            NeonBlueGlowButton(
                                text = "APPROVE",
                                icon = Icons.Rounded.CheckCircle,
                                onClick = { reviewTarget = req to true },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { reviewTarget = req to false },
                                border = BorderStroke(1.dp, ErrorRed),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("REJECT", color = ErrorRed, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else if (req.adminNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Note: ${req.adminNote}", style = MaterialTheme.typography.bodySmall, color = ElectricBlue)
                    }
                }
            }
        }
    }

    reviewTarget?.let { (req, approve) ->
        var note by remember { mutableStateOf(if (approve) "Verified manually" else "Reference could not be matched") }
        AlertDialog(
            onDismissRequest = { reviewTarget = null },
            containerColor = PureWhite,
            title = { Text(if (approve) "Approve & Activate" else "Reject Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${req.userName} • ${req.planName} (${req.durationDays} days)", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Admin Note") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                NeonBlueGlowButton(
                    text = if (approve) "CONFIRM APPROVE" else "CONFIRM REJECT",
                    onClick = {
                        onProcessPayment(req.id, approve, note)
                        reviewTarget = null
                    }
                )
            },
            dismissButton = { TextButton(onClick = { reviewTarget = null }) { Text("Cancel") } }
        )
    }
}
