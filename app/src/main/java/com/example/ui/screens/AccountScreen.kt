package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AiAnalysisEntity
import com.example.data.AppSettingsEntity
import com.example.data.MembershipStatus
import com.example.data.NotificationEntity
import com.example.data.Roles
import com.example.data.UserEntity
import com.example.ui.components.BrandLogoAvatar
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
import com.example.ui.theme.InkNavy
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalCobalt
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftBlueSurface

@Composable
fun AccountScreen(
    settings: AppSettingsEntity,
    currentUser: UserEntity?,
    adminCount: Int,
    authBusy: Boolean,
    notifications: List<NotificationEntity>,
    analysisHistory: List<AiAnalysisEntity>,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit,
    onClaimFirstAdmin: (String, String, String) -> Unit,
    onLogout: () -> Unit,
    onUpdateName: (String) -> Unit,
    onOpenPlans: () -> Unit,
    onOpenApkCenter: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onMarkNotificationRead: (Long) -> Unit,
    onMarkAllRead: () -> Unit
) {
    if (currentUser == null) {
        AuthPortalView(
            settings = settings,
            adminCount = adminCount,
            authBusy = authBusy,
            onLogin = onLogin,
            onRegister = onRegister,
            onClaimFirstAdmin = onClaimFirstAdmin
        )
    } else {
        SignedInAccountView(
            user = currentUser,
            notifications = notifications,
            analysisHistory = analysisHistory,
            onLogout = onLogout,
            onUpdateName = onUpdateName,
            onOpenPlans = onOpenPlans,
            onOpenApkCenter = onOpenApkCenter,
            onOpenAdminPanel = onOpenAdminPanel,
            onMarkNotificationRead = onMarkNotificationRead,
            onMarkAllRead = onMarkAllRead
        )
    }
}

@Composable
private fun AuthPortalView(
    settings: AppSettingsEntity,
    adminCount: Int,
    authBusy: Boolean,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit,
    onClaimFirstAdmin: (String, String, String) -> Unit
) {
    val canClaimAdmin = adminCount == 0
    // 0 = Login, 1 = Register, 2 = First-Run Admin Setup
    var mode by remember(canClaimAdmin) { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BrandLogoAvatar(logoStyle = settings.logoStyle, size = 68.dp)
                Text(
                    text = settings.panelName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = DeepSapphire
                )
                Text(
                    text = "Sign in to manage memberships, alerts & history",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText
                )
            }
        }

        // Mode Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SoftBlueSurface)
                    .border(1.dp, HairlineBlue, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AuthTabChip("Sign In", mode == 0, { mode = 0 }, Modifier.weight(1f))
                AuthTabChip("Register", mode == 1, { mode = 1 }, Modifier.weight(1f))
                if (canClaimAdmin) {
                    AuthTabChip("Admin Setup", mode == 2, { mode = 2 }, Modifier.weight(1f))
                }
            }
        }

        item {
            VipCard(borderColor = if (mode == 2) NeonCyan else HairlineBlue) {
                if (mode == 2) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = ElectricBlue)
                        Text(
                            text = "First-Run Admin Claim",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DeepSapphire
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "No admin account exists yet. Create your owner credentials now — this setup tab locks automatically once claimed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (mode != 0) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(if (mode == 2) "Admin Name" else "Full Name") },
                        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = HairlineBlue
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_name_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = HairlineBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_email_input")
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = {
                        Text(if (mode == 2) "Admin Password (min 8 chars)" else "Password")
                    },
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = HairlineBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_password_input")
                )

                Spacer(modifier = Modifier.height(16.dp))
                NeonBlueGlowButton(
                    text = when (mode) {
                        0 -> "SIGN IN"
                        1 -> "CREATE ACCOUNT"
                        else -> "CLAIM ADMIN ACCESS"
                    },
                    loading = authBusy,
                    onClick = {
                        when (mode) {
                            0 -> onLogin(email, password)
                            1 -> onRegister(name, email, password)
                            else -> onClaimFirstAdmin(name, email, password)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "auth_submit_button"
                )
            }
        }
    }
}

@Composable
private fun AuthTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) Brush.horizontalGradient(listOf(NeonCyan, ElectricBlue))
                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) PureWhite else DeepSapphire,
            maxLines = 1
        )
    }
}

@Composable
private fun SignedInAccountView(
    user: UserEntity,
    notifications: List<NotificationEntity>,
    analysisHistory: List<AiAnalysisEntity>,
    onLogout: () -> Unit,
    onUpdateName: (String) -> Unit,
    onOpenPlans: () -> Unit,
    onOpenApkCenter: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onMarkNotificationRead: (Long) -> Unit,
    onMarkAllRead: () -> Unit
) {
    var showEditName by remember { mutableStateOf(false) }
    val unreadCount = notifications.count { !it.isRead }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Card
        item {
            VipCard(borderColor = NeonCyan.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(NeonCyan, ElectricBlue, RoyalCobalt))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepSapphire
                        )
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                label = user.role,
                                tone = if (user.role == Roles.ADMIN) "INFO" else "SUCCESS"
                            )
                            StatusPill(
                                label = user.accountStatus,
                                tone = if (user.accountStatus == "ACTIVE") "SUCCESS" else "ERROR"
                            )
                        }
                    }
                    IconButton(onClick = { showEditName = true }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit display name", tint = ElectricBlue)
                    }
                }
            }
        }

        // Admin Control Panel Entry (ADMIN role only!)
        if (user.role == Roles.ADMIN) {
            item {
                VipCard(
                    borderColor = ElectricBlue,
                    containerColor = SoftBlueSurface
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Admin Control Panel",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DeepSapphire
                            )
                            Text(
                                text = "Manage users, plans, verifications, results, AI settings & logs",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    NeonBlueGlowButton(
                        text = "OPEN ADMIN PANEL",
                        icon = Icons.Rounded.AdminPanelSettings,
                        onClick = onOpenAdminPanel,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "open_admin_panel_button"
                    )
                }
            }
        }

        // Membership Summary
        item {
            VipCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Membership Status", style = MaterialTheme.typography.labelSmall, color = SlateText)
                        Text(
                            text = user.activePlanName ?: "Free Explorer",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DeepSapphire
                        )
                        user.membershipExpiryMillis?.let { exp ->
                            Text(
                                text = "Expires ${DateTimeFmt.formatDate(exp)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                    }
                    StatusPill(
                        label = user.membershipStatus,
                        tone = when (user.membershipStatus) {
                            MembershipStatus.ACTIVE -> "SUCCESS"
                            MembershipStatus.PENDING -> "INFO"
                            MembershipStatus.EXPIRED -> "ERROR"
                            else -> "WARNING"
                        }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenPlans,
                    border = BorderStroke(1.dp, ElectricBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("View Membership Plans", color = ElectricBlue, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenApkCenter,
                    border = BorderStroke(1.dp, HairlineBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("account_open_apk_button")
                ) {
                    Icon(Icons.Outlined.Android, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("APK Download Center", color = DeepSapphire, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Notifications Inbox
        item {
            SectionHeader(
                title = "Notifications" + if (unreadCount > 0) " ($unreadCount)" else "",
                subtitle = "Expiry alerts, access verifications & system notices",
                trailing = {
                    if (unreadCount > 0) {
                        TextButton(onClick = onMarkAllRead) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Read All")
                        }
                    }
                }
            )
        }

        if (notifications.isEmpty()) {
            item {
                VipCard {
                    EmptyStateView(
                        title = "All caught up",
                        subtitle = "No notifications yet.",
                        icon = Icons.Outlined.Notifications
                    )
                }
            }
        } else {
            items(notifications.take(10), key = { "notif_${it.id}" }) { n ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onMarkNotificationRead(n.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (n.isRead) PureWhite else SoftBlueSurface,
                    border = BorderStroke(1.dp, if (n.isRead) HairlineBlue else ElectricBlue.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (!n.isRead) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(NeonCyan)
                                    )
                                }
                                Text(n.title, style = MaterialTheme.typography.titleSmall, color = DeepSapphire)
                            }
                            Text(DateTimeFmt.formatTime(n.createdAtMillis), style = MaterialTheme.typography.labelSmall, color = SlateText)
                        }
                        Text(n.message, style = MaterialTheme.typography.bodySmall, color = SlateText)
                    }
                }
            }
        }

        // Analysis History Preview
        item {
            SectionHeader(
                title = "Recent Analysis History",
                subtitle = "Latest ${minOf(analysisHistory.size, 5)} saved snapshots"
            )
        }
        items(analysisHistory.take(5), key = { "acc_ai_${it.id}" }) { log ->
            VipCard(padding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(log.gameMode, "INFO")
                        MonospacePeriodTag(log.periodNumber)
                    }
                    Text("${log.dominantSize} ${log.dominantSizePct}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ElectricBlue)
                }
            }
        }

        // Logout Button
        item {
            OutlinedButton(
                onClick = onLogout,
                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("logout_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", color = ErrorRed, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showEditName) {
        var newName by remember { mutableStateOf(user.name) }
        AlertDialog(
            onDismissRequest = { showEditName = false },
            containerColor = PureWhite,
            title = { Text("Update Display Name", style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                NeonBlueGlowButton(
                    text = "SAVE",
                    onClick = {
                        onUpdateName(newName)
                        showEditName = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showEditName = false }) { Text("Cancel") }
            }
        )
    }
}
