package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.ApkReleaseEntity
import com.example.data.AppSettingsEntity
import com.example.ui.components.DateTimeFmt
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ExperimentalNoticeBanner
import com.example.ui.components.NeonBlueGlowButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VipCard
import com.example.ui.theme.DeepSapphire
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftBlueSurface
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun ApkDownloadScreen(
    settings: AppSettingsEntity,
    releases: List<ApkReleaseEntity>,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val visibleReleases = releases.filter { it.isEnabled }
    val latestRelease = visibleReleases.firstOrNull { it.isLatest } ?: visibleReleases.firstOrNull()

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = PureWhite,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, HairlineBlue)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("apk_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = DeepSapphire
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "APK Download Center",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepSapphire
                    )
                    Text(
                        text = "Official ${settings.panelName} Android releases",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )
                }
                StatusPill("v${BuildConfig.VERSION_NAME}", "INFO")
                Spacer(modifier = Modifier.width(8.dp))
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Current Installed Version Strip
            item {
                VipCard(borderColor = HairlineBlue) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SoftBlueSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Android,
                                contentDescription = "Android APK",
                                tint = ElectricBlue,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Installed Build", style = MaterialTheme.typography.labelSmall, color = SlateText)
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DeepSapphire
                            )
                        }
                        val hasUpdate = latestRelease != null && latestRelease.versionCode > BuildConfig.VERSION_CODE
                        StatusPill(
                            label = if (hasUpdate) "UPDATE" else "CURRENT",
                            tone = if (hasUpdate) "WARNING" else "SUCCESS"
                        )
                    }
                }
            }

            // Latest Release Hero Card
            if (latestRelease == null) {
                item {
                    VipCard {
                        EmptyStateView(
                            title = "No APK releases published yet",
                            subtitle = "An administrator can publish verified HTTPS APK releases in Admin Panel → APK.",
                            icon = Icons.Rounded.SystemUpdate
                        )
                    }
                }
            } else {
                val hasValidUrl = latestRelease.downloadUrl.startsWith("https://", ignoreCase = true)
                item {
                    VipCard(borderColor = NeonCyan.copy(alpha = 0.6f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = ElectricBlue)
                                Text(
                                    text = "v${latestRelease.versionName} • Build ${latestRelease.versionCode}",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = DeepSapphire
                                )
                            }
                            StatusPill(
                                label = when {
                                    !hasValidUrl -> "LINK PENDING"
                                    latestRelease.versionCode > BuildConfig.VERSION_CODE -> "UPDATE READY"
                                    else -> "LATEST"
                                },
                                tone = if (hasValidUrl) "SUCCESS" else "WARNING"
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ApkMetaBadge("SIZE", latestRelease.fileSizeLabel, Modifier.weight(1f))
                            ApkMetaBadge("MIN OS", latestRelease.minAndroidVersion, Modifier.weight(1f))
                            ApkMetaBadge("RELEASED", DateTimeFmt.formatDate(latestRelease.publishedAtMillis), Modifier.weight(1f))
                        }

                        if (latestRelease.releaseNotes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("What's New", style = MaterialTheme.typography.titleSmall, color = DeepSapphire)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(latestRelease.releaseNotes, style = MaterialTheme.typography.bodySmall, color = SlateText)
                        }

                        if (latestRelease.sha256Checksum.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SoftBlueSurface,
                                border = BorderStroke(1.dp, HairlineBlue),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("SHA-256 Checksum", style = MaterialTheme.typography.labelSmall, color = SlateText)
                                        Text(
                                            text = latestRelease.sha256Checksum,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            color = DeepSapphire,
                                            maxLines = 2
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(latestRelease.sha256Checksum))
                                            onShowMessage("SHA-256 checksum copied.")
                                        }
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy checksum", tint = ElectricBlue)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        if (hasValidUrl) {
                            NeonBlueGlowButton(
                                text = "DOWNLOAD APK (${latestRelease.fileSizeLabel})",
                                icon = Icons.Rounded.Download,
                                onClick = {
                                    openVerifiedHttpsUrl(context, latestRelease.downloadUrl, onShowMessage)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "download_apk_button"
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(latestRelease.downloadUrl))
                                        onShowMessage("APK link copied to clipboard.")
                                    },
                                    border = BorderStroke(1.dp, ElectricBlue),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy Link", color = ElectricBlue, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        shareApkLink(context, settings.panelName, latestRelease, onShowMessage)
                                    },
                                    border = BorderStroke(1.dp, ElectricBlue),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Outlined.Share, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Share", color = ElectricBlue, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            ExperimentalNoticeBanner(
                                text = "Direct HTTPS APK link is not configured yet. To enable in-app browser downloads, open Admin Panel → APK and add your hosted APK HTTPS link (e.g., from AI Studio Export or GitHub Releases)."
                            )
                        }
                    }
                }
            }

            // Safe Installation Guide
            item {
                VipCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = ElectricBlue)
                        Text("Safe Installation Guide", style = MaterialTheme.typography.titleMedium, color = DeepSapphire)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Tap Download APK to open the verified HTTPS link in your browser.", style = MaterialTheme.typography.bodySmall, color = SlateText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("2. Verify the file size and optional SHA-256 checksum match this screen.", style = MaterialTheme.typography.bodySmall, color = SlateText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("3. Open the downloaded .apk file from your browser Downloads to install.", style = MaterialTheme.typography.bodySmall, color = SlateText)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "This app never installs files silently or runs hidden code.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue
                    )
                }
            }

            // Previous Releases List
            if (visibleReleases.size > 1) {
                item {
                    SectionHeader("Version History", "All published APK builds (${visibleReleases.size})")
                }
                items(visibleReleases, key = { "rel_${it.id}" }) { rel ->
                    val okUrl = rel.downloadUrl.startsWith("https://", ignoreCase = true)
                    VipCard(padding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "v${rel.versionName} (Build ${rel.versionCode})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepSapphire
                                )
                                Text(
                                    text = "${rel.fileSizeLabel} • ${rel.minAndroidVersion} • ${DateTimeFmt.formatDate(rel.publishedAtMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateText
                                )
                            }
                            if (okUrl) {
                                TextButton(onClick = { openVerifiedHttpsUrl(context, rel.downloadUrl, onShowMessage) }) {
                                    Text("Download", color = ElectricBlue, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                StatusPill(if (rel.isLatest) "LATEST" else "NO URL", "INFO")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApkMetaBadge(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SoftBlueSurface,
        border = BorderStroke(1.dp, HairlineBlue)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SlateText)
            Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = DeepSapphire, maxLines = 1)
        }
    }
}

@Composable
fun AdminApkTab(
    releases: List<ApkReleaseEntity>,
    onSaveRelease: (ApkReleaseEntity, () -> Unit) -> Unit,
    onDeleteRelease: (ApkReleaseEntity) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ApkReleaseEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "APK Distribution System",
                subtitle = "Publish versions, HTTPS download links & checksums"
            )
        }
        item {
            ExperimentalNoticeBanner(
                text = "Export your signed APK from AI Studio Settings → Export, host it on HTTPS (e.g., GitHub Releases), then paste the direct https:// link below."
            )
        }
        item {
            NeonBlueGlowButton(
                text = "PUBLISH NEW APK RELEASE",
                icon = Icons.Rounded.Add,
                onClick = { showCreate = true },
                modifier = Modifier.fillMaxWidth(),
                testTag = "admin_add_apk_button"
            )
        }
        items(releases, key = { it.id }) { rel ->
            VipCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "v${rel.versionName} (Build ${rel.versionCode})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DeepSapphire
                            )
                            if (rel.isLatest) StatusPill("LATEST", "SUCCESS")
                            if (!rel.isEnabled) StatusPill("HIDDEN", "WARNING")
                        }
                        Text("${rel.fileSizeLabel} • ${rel.minAndroidVersion}", style = MaterialTheme.typography.bodySmall, color = SlateText)
                        Text(
                            text = rel.downloadUrl.ifBlank { "No HTTPS link configured yet" },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (rel.downloadUrl.startsWith("https://", true)) ElectricBlue else SlateText,
                            maxLines = 2
                        )
                    }
                    Row {
                        IconButton(onClick = { editing = rel }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit APK release", tint = ElectricBlue)
                        }
                        IconButton(onClick = { onDeleteRelease(rel) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete APK release", tint = ErrorRed)
                        }
                    }
                }
            }
        }
    }

    if (showCreate || editing != null) {
        ApkReleaseEditorDialog(
            initial = editing,
            onDismiss = {
                showCreate = false
                editing = null
            },
            onSave = { rel ->
                onSaveRelease(rel) {
                    showCreate = false
                    editing = null
                }
            }
        )
    }
}

@Composable
private fun ApkReleaseEditorDialog(
    initial: ApkReleaseEntity?,
    onDismiss: () -> Unit,
    onSave: (ApkReleaseEntity) -> Unit
) {
    var versionName by remember { mutableStateOf(initial?.versionName ?: "1.1") }
    var versionCode by remember { mutableStateOf(initial?.versionCode?.toString() ?: "2") }
    var fileSize by remember { mutableStateOf(initial?.fileSizeLabel ?: "21 MB") }
    var minOs by remember { mutableStateOf(initial?.minAndroidVersion ?: "Android 7.0+") }
    var url by remember { mutableStateOf(initial?.downloadUrl ?: "") }
    var checksum by remember { mutableStateOf(initial?.sha256Checksum ?: "") }
    var notes by remember { mutableStateOf(initial?.releaseNotes ?: "") }
    var isLatest by remember { mutableStateOf(initial?.isLatest ?: true) }
    var isEnabled by remember { mutableStateOf(initial?.isEnabled ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (initial == null) "Publish APK Release" else "Edit APK Release") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = versionName,
                        onValueChange = { versionName = it },
                        label = { Text("Version") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = versionCode,
                        onValueChange = { versionCode = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Build #") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fileSize,
                        onValueChange = { fileSize = it },
                        label = { Text("Size (e.g. 21 MB)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minOs,
                        onValueChange = { minOs = it },
                        label = { Text("Min Android") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("HTTPS Download URL") },
                    placeholder = { Text("https://example.com/sk-vip.apk") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = HairlineBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = checksum,
                    onValueChange = { checksum = it },
                    label = { Text("SHA-256 Checksum (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Release Notes") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Set as Latest Release", style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = isLatest,
                        onCheckedChange = { isLatest = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = ElectricBlue)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Visible to Users", style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { isEnabled = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = ElectricBlue)
                    )
                }
            }
        },
        confirmButton = {
            NeonBlueGlowButton(
                text = "SAVE APK",
                onClick = {
                    onSave(
                        ApkReleaseEntity(
                            id = initial?.id ?: 0L,
                            versionName = versionName.trim(),
                            versionCode = versionCode.toIntOrNull() ?: 1,
                            fileSizeLabel = fileSize.trim(),
                            minAndroidVersion = minOs.trim(),
                            downloadUrl = url.trim(),
                            sha256Checksum = checksum.trim(),
                            releaseNotes = notes.trim(),
                            isLatest = isLatest,
                            isEnabled = isEnabled,
                            publishedAtMillis = initial?.publishedAtMillis ?: System.currentTimeMillis()
                        )
                    )
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun openVerifiedHttpsUrl(context: Context, url: String, onError: (String) -> Unit) {
    if (!url.startsWith("https://", ignoreCase = true)) {
        onError("Only verified HTTPS download links are allowed.")
        return
    }
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onError("No browser app found to open the download link.")
    } catch (_: Exception) {
        onError("Could not open download link.")
    }
}

private fun shareApkLink(context: Context, appName: String, release: ApkReleaseEntity, onError: (String) -> Unit) {
    try {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "$appName APK v${release.versionName} (${release.fileSizeLabel}): ${release.downloadUrl}"
            )
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share APK Link"))
    } catch (_: Exception) {
        onError("Unable to open share menu.")
    }
}
