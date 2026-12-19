package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.update.AppUpdateManager
import com.example.data.update.UpdateUiState
import com.example.ui.backup.BackupSyncScreen
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.GlassAmbientBackground
import com.example.ui.components.SplashScreen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.example.ui.database.DatabaseManagementScreen
import com.example.ui.electricity.ElectricityScreen
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCardElevated
import com.example.ui.theme.BentoVioletDark
import com.example.ui.theme.BentoVioletPrimary
import com.example.ui.theme.ElectricGoldPrimary
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorderHighlight
import com.example.ui.theme.GlassNavBarFill
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.RoseAlertBorder
import com.example.ui.theme.RoseAlertSubtle
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.WaterCyanPrimary
import com.example.ui.theme.WaterCyanSecondary
import com.example.ui.viewmodel.UtilityViewModel
import com.example.ui.water.WaterScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = true) {
                MainAppScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: UtilityViewModel = viewModel()
) {
    var showSplash by remember { mutableStateOf(true) }

    if (showSplash) {
        SplashScreen(onSplashComplete = { showSplash = false })
    } else {
        val uiState by viewModel.uiState.collectAsState()
        var selectedTab by remember { mutableIntStateOf(0) }
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current
        val coroutineScope = rememberCoroutineScope()
        val updateManager = remember(context) { AppUpdateManager(context.applicationContext) }
        var showExitDialog by remember { mutableStateOf(false) }
        var showUpdateDialog by remember { mutableStateOf(false) }
        var updateState by remember { mutableStateOf<UpdateUiState>(UpdateUiState.Idle) }
        var updateJob by remember { mutableStateOf<Job?>(null) }

        // Perbarui status izin pasang APK secara otomatis saat kembali dari pengaturan sistem
        DisposableEffect(lifecycleOwner, updateState) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    val current = updateState
                    if (current is UpdateUiState.ReadyToInstall) {
                        val needsPerm = !updateManager.canRequestPackageInstalls()
                        if (needsPerm != current.needsInstallPermission) {
                            updateState = current.copy(needsInstallPermission = needsPerm)
                        }
                    }
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        BackHandler(enabled = true) {
            if (selectedTab != 0) {
                selectedTab = 0
            } else {
                showExitDialog = true
            }
        }

        GlassAmbientBackground(activeTab = selectedTab) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                topBar = {
                    Column {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x800B1120))
                                            .border(
                                                width = 1.dp,
                                                brush = Brush.linearGradient(
                                                    listOf(ElectricGoldPrimary, WaterCyanSecondary)
                                                ),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ElectricBolt,
                                                contentDescription = null,
                                                tint = ElectricGoldPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Icon(
                                                imageVector = Icons.Default.WaterDrop,
                                                contentDescription = null,
                                                tint = WaterCyanSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Listrik & PDAM",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = (-0.1).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = when (selectedTab) {
                                                0 -> "Riwayat Token & Konversi kWh"
                                                1 -> "Meteran Air & Estimasi Tagihan"
                                                2 -> "Struktur Tarif & Profil Lokasi"
                                                else -> "Cadangkan JSON & Cloud Sync"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp,
                                                letterSpacing = 0.2.sp
                                            ),
                                            color = TextSecondaryDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            },
                            actions = {
                                val hasPendingUpdate = updateState is UpdateUiState.UpdateAvailable ||
                                    updateState is UpdateUiState.ReadyToInstall
                                IconButton(
                                    onClick = { showUpdateDialog = true },
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .testTag("top_bar_update_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color(0x660F172A))
                                                .border(
                                                    width = 1.dp,
                                                    color = if (hasPendingUpdate) {
                                                        ElectricGoldPrimary.copy(alpha = 0.65f)
                                                    } else {
                                                        Color(0x28FFFFFF)
                                                    },
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.SystemUpdate,
                                                contentDescription = "Cek Pembaruan Aplikasi",
                                                tint = if (hasPendingUpdate) ElectricGoldPrimary else WaterCyanSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        if (hasPendingUpdate) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(9.dp)
                                                    .clip(CircleShape)
                                                    .background(ElectricGoldPrimary)
                                                    .border(1.dp, Color(0xFF0A0D14), CircleShape)
                                            )
                                        }
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent,
                                scrolledContainerColor = Color(0xCC090E1A)
                            )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color.Transparent,
                                            Color(0x26FFFFFF),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                },
                bottomBar = {
                    Surface(
                        color = GlassNavBarFill,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        border = BorderStroke(
                            1.dp,
                            Brush.linearGradient(
                                listOf(GlassBorderHighlight, Color(0x10FFFFFF))
                            )
                        )
                    ) {
                        NavigationBar(
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .testTag("main_bottom_navigation_bar"),
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp
                        ) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 0) Icons.Filled.ElectricBolt else Icons.Outlined.ElectricBolt,
                                        contentDescription = "Listrik PLN"
                                    )
                                },
                                label = {
                                    Text(
                                        text = "Listrik",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF1F1600),
                                    selectedTextColor = ElectricGoldPrimary,
                                    indicatorColor = ElectricGoldPrimary,
                                    unselectedIconColor = TextMutedDark,
                                    unselectedTextColor = TextMutedDark
                                ),
                                modifier = Modifier.testTag("nav_item_electricity")
                            )

                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = {
                                    if (uiState.unpaidWaterBillsCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(
                                                    containerColor = RoseAlert,
                                                    contentColor = Color.White
                                                ) {
                                                    Text(uiState.unpaidWaterBillsCount.toString())
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selectedTab == 1) Icons.Filled.WaterDrop else Icons.Outlined.WaterDrop,
                                                contentDescription = "Air PDAM"
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selectedTab == 1) Icons.Filled.WaterDrop else Icons.Outlined.WaterDrop,
                                            contentDescription = "Air PDAM"
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = "PDAM",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = WaterCyanSecondary,
                                    indicatorColor = WaterCyanPrimary,
                                    unselectedIconColor = TextMutedDark,
                                    unselectedTextColor = TextMutedDark
                                ),
                                modifier = Modifier.testTag("nav_item_water")
                            )

                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 2) Icons.Filled.Storage else Icons.Outlined.Storage,
                                        contentDescription = "Database & Tarif"
                                    )
                                },
                                label = {
                                    Text(
                                        text = "Database",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = BentoVioletPrimary,
                                    indicatorColor = BentoVioletDark,
                                    unselectedIconColor = TextMutedDark,
                                    unselectedTextColor = TextMutedDark
                                ),
                                modifier = Modifier.testTag("nav_item_database")
                            )

                            NavigationBarItem(
                                selected = selectedTab == 3,
                                onClick = { selectedTab = 3 },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 3) Icons.Filled.CloudSync else Icons.Outlined.CloudSync,
                                        contentDescription = "Cadangkan & Sinkron"
                                    )
                                },
                                label = {
                                    Text(
                                        text = "Cadangkan",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = EmeraldSuccess,
                                    indicatorColor = Color(0xFF047857),
                                    unselectedIconColor = TextMutedDark,
                                    unselectedTextColor = TextMutedDark
                                ),
                                modifier = Modifier.testTag("nav_item_backup")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "MainTabContent"
                    ) { tab ->
                        when (tab) {
                            0 -> ElectricityScreen(
                                uiState = uiState,
                                viewModel = viewModel
                            )
                            1 -> WaterScreen(
                                uiState = uiState,
                                viewModel = viewModel
                            )
                            2 -> DatabaseManagementScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onNavigateToBackup = { selectedTab = 3 }
                            )
                            3 -> BackupSyncScreen(
                                uiState = uiState,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }

        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                icon = {
                    Surface(
                        shape = CircleShape,
                        color = RoseAlertSubtle,
                        border = BorderStroke(1.dp, RoseAlertBorder),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = null,
                                tint = RoseAlert,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                },
                title = {
                    Text(
                        text = "Keluar dari Aplikasi?",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                text = {
                    Text(
                        text = "Apakah Anda yakin ingin menutup dan keluar dari aplikasi Listrik & PDAM?",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        ),
                        color = TextSecondaryDark
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showExitDialog = false
                            (context as? Activity)?.finish()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoseAlert,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("confirm_exit_button")
                    ) {
                        Text("Keluar", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showExitDialog = false },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("cancel_exit_button")
                    ) {
                        Text("Batal", color = TextSecondaryDark, fontWeight = FontWeight.Medium)
                    }
                },
                shape = RoundedCornerShape(24.dp),
                containerColor = BentoCardElevated,
                modifier = Modifier
                    .border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
                    .testTag("exit_confirmation_dialog")
            )
        }

        if (showUpdateDialog) {
            AppUpdateDialog(
                state = updateState,
                onDismiss = {
                    if (updateState !is UpdateUiState.Downloading) {
                        showUpdateDialog = false
                    }
                },
                onCheckUpdate = {
                    updateJob?.cancel()
                    updateState = UpdateUiState.Checking
                    updateJob = coroutineScope.launch {
                        updateState = updateManager.checkForUpdate()
                    }
                },
                onDownloadUpdate = { info ->
                    updateJob?.cancel()
                    updateState = UpdateUiState.Downloading(
                        info = info,
                        percent = 0,
                        downloadedBytes = 0L,
                        totalBytes = 0L
                    )
                    updateJob = coroutineScope.launch {
                        try {
                            val result = updateManager.downloadApk(info) { percent, downloaded, total ->
                                updateState = UpdateUiState.Downloading(
                                    info = info,
                                    percent = percent,
                                    downloadedBytes = downloaded,
                                    totalBytes = total
                                )
                            }
                            result.onSuccess { apkFile ->
                                val installResult = updateManager.launchApkInstaller(apkFile)
                                val launched = installResult.getOrDefault(false)
                                updateState = UpdateUiState.ReadyToInstall(
                                    info = info,
                                    apkFile = apkFile,
                                    needsInstallPermission = !launched && !updateManager.canRequestPackageInstalls()
                                )
                                installResult.onFailure { err ->
                                    updateState = UpdateUiState.Error(
                                        message = "APK selesai diunduh, tetapi pemasang tidak dapat dibuka: ${err.localizedMessage ?: "kesalahan sistem"}"
                                    )
                                }
                            }.onFailure { err ->
                                updateState = UpdateUiState.Error(
                                    message = err.localizedMessage ?: "Gagal mengunduh file APK pembaruan."
                                )
                            }
                        } catch (_: CancellationException) {
                            updateState = UpdateUiState.UpdateAvailable(info)
                        }
                    }
                },
                onCancelDownload = {
                    updateJob?.cancel()
                    val current = updateState
                    updateState = if (current is UpdateUiState.Downloading) {
                        UpdateUiState.UpdateAvailable(current.info)
                    } else {
                        UpdateUiState.Idle
                    }
                },
                onInstallNow = {
                    val current = updateState
                    if (current is UpdateUiState.ReadyToInstall) {
                        val installResult = updateManager.launchApkInstaller(current.apkFile)
                        installResult.onSuccess { launched ->
                            if (!launched) {
                                updateState = current.copy(needsInstallPermission = true)
                                updateManager.openInstallPermissionSettings()
                            }
                        }.onFailure { err ->
                            updateState = UpdateUiState.Error(
                                message = err.localizedMessage ?: "Gagal membuka pemasang APK."
                            )
                        }
                    }
                },
                onOpenPermissionSettings = {
                    updateManager.openInstallPermissionSettings()
                },
                onOpenBrowserFallback = { url ->
                    updateManager.openUrlInBrowser(url)
                }
            )
        }
    }
}
