package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ActivityLogEntity
import com.example.data.AnnouncementEntity
import com.example.data.AppSettingsEntity
import com.example.data.GameMode
import com.example.data.WingoResultEntity
import com.example.ui.components.BigSmallChip
import com.example.ui.components.BrandLogoAvatar
import com.example.ui.components.ColorDotChip
import com.example.ui.components.DateTimeFmt
import com.example.ui.components.MonospacePeriodTag
import com.example.ui.components.NeonBlueGlowButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VipCard
import com.example.ui.components.WingoNumberBall
import com.example.ui.theme.DeepSapphire
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateText

@Composable
fun AdminResultsTab(
    results: List<WingoResultEntity>,
    onAddResult: (String, String, Int, () -> Unit) -> Unit,
    onUpdateResult: (WingoResultEntity, String, Int, () -> Unit) -> Unit,
    onDeleteResult: (WingoResultEntity) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<WingoResultEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Manage Result History", "Add, edit or delete Wingo 30s & 1m records")
        }
        item {
            NeonBlueGlowButton(
                text = "ADD RESULT ENTRY",
                icon = Icons.Rounded.Add,
                onClick = { showAdd = true },
                modifier = Modifier.fillMaxWidth()
            )
        }
        items(results.take(60), key = { it.id }) { entry ->
            VipCard(padding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WingoNumberBall(entry.number, size = 36.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusPill(entry.gameMode, "INFO")
                            MonospacePeriodTag(entry.periodNumber)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BigSmallChip(entry.sizeLabel)
                            ColorDotChip(entry.primaryColor, entry.hasViolet)
                        }
                    }
                    IconButton(onClick = { editing = entry }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit result", tint = ElectricBlue)
                    }
                    IconButton(onClick = { onDeleteResult(entry) }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete result", tint = ErrorRed)
                    }
                }
            }
        }
    }

    if (showAdd || editing != null) {
        var mode by remember(editing) { mutableStateOf(editing?.gameMode ?: GameMode.WINGO_30S) }
        var period by remember(editing) { mutableStateOf(editing?.periodNumber ?: "") }
        var numberText by remember(editing) { mutableStateOf(editing?.number?.toString() ?: "5") }

        AlertDialog(
            onDismissRequest = {
                showAdd = false
                editing = null
            },
            containerColor = PureWhite,
            title = { Text(if (editing == null) "Add Result Entry" else "Edit Result Entry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = mode == GameMode.WINGO_30S,
                            onClick = { mode = GameMode.WINGO_30S },
                            label = { Text("Wingo 30s") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricBlue, selectedLabelColor = PureWhite)
                        )
                        FilterChip(
                            selected = mode == GameMode.WINGO_1M,
                            onClick = { mode = GameMode.WINGO_1M },
                            label = { Text("Wingo 1m") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricBlue, selectedLabelColor = PureWhite)
                        )
                    }
                    OutlinedTextField(value = period, onValueChange = { period = it }, label = { Text("Period Number") }, singleLine = true)
                    OutlinedTextField(
                        value = numberText,
                        onValueChange = { numberText = it.filter { ch -> ch.isDigit() }.take(1) },
                        label = { Text("Result Digit (0–9)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                NeonBlueGlowButton(
                    text = "SAVE",
                    onClick = {
                        val num = numberText.toIntOrNull() ?: 0
                        val target = editing
                        if (target == null) {
                            onAddResult(mode, period, num) { showAdd = false }
                        } else {
                            onUpdateResult(target, period, num) { editing = null }
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false; editing = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AdminSettingsTab(
    settings: AppSettingsEntity,
    onUpdateSettings: (AppSettingsEntity) -> Unit
) {
    var panelName by remember(settings.panelName) { mutableStateOf(settings.panelName) }
    var tagline by remember(settings.panelTagline) { mutableStateOf(settings.panelTagline) }
    var logoStyle by remember(settings.logoStyle) { mutableStateOf(settings.logoStyle) }
    var upiId by remember(settings.upiDisplayId) { mutableStateOf(settings.upiDisplayId) }
    var upiLabel by remember(settings.upiAccountLabel) { mutableStateOf(settings.upiAccountLabel) }
    var refreshSec by remember(settings.aiRefreshSeconds) { mutableStateOf(settings.aiRefreshSeconds.toString()) }
    var aiDefaultOn by remember(settings.aiBotDefaultOn) { mutableStateOf(settings.aiBotDefaultOn) }
    var autoRefresh by remember(settings.aiAutoRefreshEnabled) { mutableStateOf(settings.aiAutoRefreshEnabled) }
    var autoPractice by remember(settings.autoRecordPracticeRounds) { mutableStateOf(settings.autoRecordPracticeRounds) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Branding, AI & UPI Settings", "Customize name, logo style, AI refresh & display UPI")
        }
        item {
            VipCard {
                Text("Brand Identity", style = MaterialTheme.typography.titleMedium, color = DeepSapphire)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = panelName,
                    onValueChange = { panelName = it },
                    label = { Text("Panel / App Display Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, unfocusedBorderColor = HairlineBlue),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = tagline,
                    onValueChange = { tagline = it },
                    label = { Text("Tagline") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, unfocusedBorderColor = HairlineBlue),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Logo Style", style = MaterialTheme.typography.labelMedium, color = SlateText)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("EMBLEM", "SHIELD", "BOT").forEach { style ->
                        FilterChip(
                            selected = logoStyle == style,
                            onClick = { logoStyle = style },
                            label = { Text(style) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricBlue, selectedLabelColor = PureWhite)
                        )
                    }
                    BrandLogoAvatar(logoStyle = logoStyle, size = 40.dp)
                }
            }
        }
        item {
            VipCard {
                Text("Informational UPI Display", style = MaterialTheme.typography.titleMedium, color = DeepSapphire)
                Text("Shown inside the manual verification request dialog (no automated gateway).", style = MaterialTheme.typography.bodySmall, color = SlateText)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = upiLabel, onValueChange = { upiLabel = it }, label = { Text("Account Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("UPI Display ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            VipCard {
                Text("AI Dashboard Settings", style = MaterialTheme.typography.titleMedium, color = DeepSapphire)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = refreshSec,
                    onValueChange = { refreshSec = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("Auto-Refresh Interval (10–120 sec)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingToggleRow("AI Bot ON by default", aiDefaultOn) { aiDefaultOn = it }
                SettingToggleRow("Auto-refresh analysis", autoRefresh) { autoRefresh = it }
                SettingToggleRow("Auto-record local practice rounds", autoPractice) { autoPractice = it }
            }
        }
        item {
            NeonBlueGlowButton(
                text = "SAVE ALL SETTINGS",
                icon = Icons.Rounded.Save,
                onClick = {
                    onUpdateSettings(
                        settings.copy(
                            panelName = panelName.trim(),
                            panelTagline = tagline.trim(),
                            logoStyle = logoStyle,
                            upiDisplayId = upiId.trim(),
                            upiAccountLabel = upiLabel.trim(),
                            aiRefreshSeconds = refreshSec.toIntOrNull() ?: 30,
                            aiBotDefaultOn = aiDefaultOn,
                            aiAutoRefreshEnabled = autoRefresh,
                            autoRecordPracticeRounds = autoPractice
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = DeepSapphire)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = ElectricBlue)
        )
    }
}

@Composable
fun AdminAlertsAndLogsTab(
    announcements: List<AnnouncementEntity>,
    activityLogs: List<ActivityLogEntity>,
    onSaveAnnouncement: (String, String, Boolean, () -> Unit) -> Unit,
    onToggleAnnouncement: (AnnouncementEntity) -> Unit,
    onDeleteAnnouncement: (AnnouncementEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Announcements", "Broadcast banner notices to all users")
        }
        item {
            VipCard {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Announcement Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                NeonBlueGlowButton(
                    text = "PUBLISH ANNOUNCEMENT",
                    icon = Icons.Rounded.Campaign,
                    onClick = {
                        onSaveAnnouncement(title, message, true) {
                            title = ""
                            message = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        items(announcements, key = { "ann_${it.id}" }) { ann ->
            VipCard(padding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ann.title, style = MaterialTheme.typography.titleSmall, color = DeepSapphire)
                        Text(ann.message, style = MaterialTheme.typography.bodySmall, color = SlateText)
                    }
                    Switch(
                        checked = ann.isActive,
                        onCheckedChange = { onToggleAnnouncement(ann) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = ElectricBlue)
                    )
                    IconButton(onClick = { onDeleteAnnouncement(ann) }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete announcement", tint = ErrorRed)
                    }
                }
            }
        }

        item {
            SectionHeader("Activity Logs", "Timestamped audit trail (${activityLogs.size})")
        }
        items(activityLogs.take(40), key = { "log_${it.id}" }) { log ->
            VipCard(padding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(log.action, if (log.actorRole == "ADMIN") "INFO" else "SUCCESS")
                    Text(DateTimeFmt.formatDateTime(log.createdAtMillis), style = MaterialTheme.typography.labelSmall, color = SlateText)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(log.details, style = MaterialTheme.typography.bodySmall, color = DeepSapphire)
                Text("${log.actorEmail} (${log.actorRole})", style = MaterialTheme.typography.labelSmall, color = SlateText)
            }
        }
    }
}
