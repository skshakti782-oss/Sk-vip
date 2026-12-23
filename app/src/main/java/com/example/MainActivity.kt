package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GameMode
import com.example.ui.components.FullScreenBg
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AiBotScreen
import com.example.ui.screens.ApkDownloadScreen
import com.example.ui.screens.MembershipScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.WingoDashboardScreen
import com.example.ui.theme.DeepSapphire
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkVipTheme
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftBlueSurface
import com.example.viewmodel.AppTab
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkVipTheme {
                SkVipRootApp()
            }
        }
    }
}

private data class NavItemSpec(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_ITEMS = listOf(
    NavItemSpec(AppTab.HOME, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavItemSpec(AppTab.AI_BOT, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavItemSpec(AppTab.RESULTS, Icons.Rounded.History, Icons.Outlined.History),
    NavItemSpec(AppTab.PLANS, Icons.Rounded.WorkspacePremium, Icons.Outlined.WorkspacePremium),
    NavItemSpec(AppTab.ACCOUNT, Icons.Rounded.Person, Icons.Outlined.Person)
)

@Composable
private fun SkVipRootApp(vm: MainViewModel = viewModel()) {
    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val showAdminPanel by vm.showAdminPanel.collectAsStateWithLifecycle()
    val showApkCenter by vm.showApkCenter.collectAsStateWithLifecycle()
    val selectedMode by vm.selectedGameMode.collectAsStateWithLifecycle()
    val livePeriod by vm.livePeriod.collectAsStateWithLifecycle()
    val aiBotEnabled by vm.aiBotEnabled.collectAsStateWithLifecycle()
    val aiAutoRefresh by vm.aiAutoRefresh.collectAsStateWithLifecycle()
    val refreshCountdown by vm.aiRefreshCountdown.collectAsStateWithLifecycle()
    val isAnalyzing by vm.isAnalyzing.collectAsStateWithLifecycle()
    val snapshot30s by vm.snapshot30s.collectAsStateWithLifecycle()
    val snapshot1m by vm.snapshot1m.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val adminCount by vm.adminCount.collectAsStateWithLifecycle()
    val authBusy by vm.authBusy.collectAsStateWithLifecycle()
    val allUsers by vm.allUsers.collectAsStateWithLifecycle()
    val allPlans by vm.allPlans.collectAsStateWithLifecycle()
    val allPaymentRequests by vm.allPaymentRequests.collectAsStateWithLifecycle()
    val myPaymentRequests by vm.myPaymentRequests.collectAsStateWithLifecycle()
    val allResults by vm.allResults.collectAsStateWithLifecycle()
    val allApkReleases by vm.allApkReleases.collectAsStateWithLifecycle()
    val allAnalyses by vm.allAnalyses.collectAsStateWithLifecycle()
    val allAnnouncements by vm.allAnnouncements.collectAsStateWithLifecycle()
    val allActivityLogs by vm.allActivityLogs.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val userMessage by vm.userMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(userMessage) {
        val msg = userMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearMessage()
    }

    val activeSnapshot = if (selectedMode == GameMode.WINGO_30S) snapshot30s else snapshot1m

    FullScreenBg {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = DeepSapphire,
                            contentColor = PureWhite
                        )
                    }
                },
                bottomBar = {
                    if (!useRail && !showAdminPanel && !showApkCenter) {
                        Surface(
                            color = PureWhite,
                            shadowElevation = 10.dp,
                            border = BorderStroke(1.dp, HairlineBlue)
                        ) {
                            NavigationBar(
                                containerColor = PureWhite,
                                tonalElevation = 0.dp
                            ) {
                                NAV_ITEMS.forEach { item ->
                                    val selected = activeTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.tab.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ElectricBlue,
                                            selectedTextColor = ElectricBlue,
                                            indicatorColor = SoftBlueSurface,
                                            unselectedIconColor = SlateText,
                                            unselectedTextColor = SlateText
                                        ),
                                        modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && !showAdminPanel && !showApkCenter) {
                        Surface(
                            color = PureWhite,
                            border = BorderStroke(1.dp, HairlineBlue),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            NavigationRail(
                                containerColor = PureWhite,
                                modifier = Modifier.windowInsetsPadding(WindowInsets(0))
                            ) {
                                NAV_ITEMS.forEach { item ->
                                    val selected = activeTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.tab.label
                                            )
                                        },
                                        label = { Text(item.tab.label, maxLines = 1) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = ElectricBlue,
                                            selectedTextColor = ElectricBlue,
                                            indicatorColor = SoftBlueSurface,
                                            unselectedIconColor = SlateText,
                                            unselectedTextColor = SlateText
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 720.dp)
                        ) {
                            val latestApk = allApkReleases.filter { it.isEnabled }.let { enabled ->
                                enabled.firstOrNull { it.isLatest } ?: enabled.firstOrNull()
                            }
                            if (showAdminPanel && currentUser?.role == "ADMIN") {
                                AdminPanelScreen(
                                    settings = settings,
                                    users = allUsers,
                                    plans = allPlans,
                                    paymentRequests = allPaymentRequests,
                                    results = allResults,
                                    analyses = allAnalyses,
                                    announcements = allAnnouncements,
                                    activityLogs = allActivityLogs,
                                    apkReleases = allApkReleases,
                                    onBack = vm::closeAdminPanel,
                                    onSavePlan = vm::adminSavePlan,
                                    onDeletePlan = vm::adminDeletePlan,
                                    onToggleUserStatus = vm::adminToggleUserStatus,
                                    onAssignMembership = vm::adminAssignMembership,
                                    onRevokeMembership = vm::adminRevokeMembership,
                                    onProcessPayment = vm::adminProcessPayment,
                                    onAddResult = vm::adminAddResult,
                                    onUpdateResult = vm::adminUpdateResult,
                                    onDeleteResult = vm::adminDeleteResult,
                                    onUpdateSettings = vm::adminUpdateSettings,
                                    onSaveAnnouncement = vm::adminSaveAnnouncement,
                                    onToggleAnnouncement = vm::adminToggleAnnouncement,
                                    onDeleteAnnouncement = vm::adminDeleteAnnouncement,
                                    onSaveApkRelease = vm::adminSaveApkRelease,
                                    onDeleteApkRelease = vm::adminDeleteApkRelease
                                )
                            } else if (showApkCenter) {
                                ApkDownloadScreen(
                                    settings = settings,
                                    releases = allApkReleases,
                                    onBack = vm::closeApkCenter,
                                    onShowMessage = vm::showInfoMessage
                                )
                            } else {
                                when (activeTab) {
                                    AppTab.HOME -> WingoDashboardScreen(
                                        settings = settings,
                                        currentUser = currentUser,
                                        selectedMode = selectedMode,
                                        livePeriod = livePeriod,
                                        results = allResults,
                                        snapshot = activeSnapshot,
                                        announcements = allAnnouncements,
                                        aiBotEnabled = aiBotEnabled,
                                        latestApk = latestApk,
                                        onSelectMode = vm::selectGameMode,
                                        onToggleAiBot = vm::toggleAiBot,
                                        onOpenAiBot = { vm.selectTab(AppTab.AI_BOT) },
                                        onOpenResults = { vm.selectTab(AppTab.RESULTS) },
                                        onOpenPlans = { vm.selectTab(AppTab.PLANS) },
                                        onOpenApkCenter = vm::openApkCenter
                                    )
                                    AppTab.AI_BOT -> AiBotScreen(
                                        selectedMode = selectedMode,
                                        aiBotEnabled = aiBotEnabled,
                                        aiAutoRefresh = aiAutoRefresh,
                                        refreshCountdown = refreshCountdown,
                                        isAnalyzing = isAnalyzing,
                                        snapshot = activeSnapshot,
                                        analysisHistory = allAnalyses,
                                        onSelectMode = vm::selectGameMode,
                                        onToggleBot = vm::toggleAiBot,
                                        onToggleAutoRefresh = vm::toggleAiAutoRefresh,
                                        onRefreshNow = { vm.refreshAnalysisNow(saveToHistory = true) }
                                    )
                                    AppTab.RESULTS -> ResultsScreen(
                                        allResults = allResults,
                                        initialMode = selectedMode
                                    )
                                    AppTab.PLANS -> MembershipScreen(
                                        currentUser = currentUser,
                                        settings = settings,
                                        plans = allPlans,
                                        myRequests = myPaymentRequests,
                                        onSubmitVerification = vm::submitAccessVerification,
                                        onGoToAccount = { vm.selectTab(AppTab.ACCOUNT) }
                                    )
                                    AppTab.ACCOUNT -> AccountScreen(
                                        settings = settings,
                                        currentUser = currentUser,
                                        adminCount = adminCount,
                                        authBusy = authBusy,
                                        notifications = notifications,
                                        analysisHistory = allAnalyses,
                                        onLogin = vm::login,
                                        onRegister = vm::register,
                                        onClaimFirstAdmin = vm::claimFirstAdmin,
                                        onLogout = vm::logout,
                                        onUpdateName = vm::updateProfileName,
                                        onOpenPlans = { vm.selectTab(AppTab.PLANS) },
                                        onOpenApkCenter = vm::openApkCenter,
                                        onOpenAdminPanel = vm::openAdminPanel,
                                        onMarkNotificationRead = vm::markNotificationRead,
                                        onMarkAllRead = vm::markAllNotificationsRead
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
