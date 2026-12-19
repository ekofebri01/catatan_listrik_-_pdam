package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.data.update.AppUpdateManager
import com.example.data.update.RemoteUpdateInfo
import com.example.data.update.UpdateUiState
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.ElectricGoldBorder
import com.example.ui.theme.ElectricGoldPrimary
import com.example.ui.theme.ElectricGoldSubtle
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSuccessBorder
import com.example.ui.theme.EmeraldSuccessSubtle
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.RoseAlertBorder
import com.example.ui.theme.RoseAlertSubtle
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.WaterCyanBorder
import com.example.ui.theme.WaterCyanLight
import com.example.ui.theme.WaterCyanPrimary
import com.example.ui.theme.WaterCyanSecondary
import com.example.ui.theme.WaterCyanSubtle

@Composable
fun AppUpdateDialog(
    state: UpdateUiState,
    onDismiss: () -> Unit,
    onCheckUpdate: () -> Unit,
    onDownloadUpdate: (RemoteUpdateInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstallNow: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onOpenBrowserFallback: (String) -> Unit
) {
    Dialog(
        onDismissRequest = {
            if (state !is UpdateUiState.Downloading) onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("app_update_dialog"),
            cornerRadius = 26.dp,
            accentTint = when (state) {
                is UpdateUiState.UpdateAvailable,
                is UpdateUiState.ReadyToInstall -> ElectricGoldPrimary
                is UpdateUiState.UpToDate -> EmeraldSuccess
                is UpdateUiState.Error -> RoseAlert
                else -> WaterCyanSecondary
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(WaterCyanSubtle)
                                .border(1.dp, WaterCyanBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = WaterCyanSecondary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Pembaruan Aplikasi",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Versi terpasang: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = TextSecondaryDark
                            )
                        }
                    }

                    if (state !is UpdateUiState.Downloading) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_update_dialog_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = TextSecondaryDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Body by State
                when (state) {
                    is UpdateUiState.Idle -> {
                        GlassInnerSurface(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Cek Manual dari GitHub",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Aplikasi akan memeriksa file version.json pada repositori ekofebri01/catatan_listrik_-_pdam tanpa batas kuota API. Tidak ada pengecekan otomatis saat aplikasi dibuka.",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                    color = TextSecondaryDark
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenBrowserFallback(AppUpdateManager.RELEASES_PAGE_URL) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BentoBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_github_releases_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInBrowser,
                                    contentDescription = null,
                                    tint = TextSecondaryDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("GitHub", color = TextSecondaryDark, fontWeight = FontWeight.SemiBold)
                            }

                            Button(
                                onClick = onCheckUpdate,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WaterCyanPrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("check_update_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cek Pembaruan", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    is UpdateUiState.Checking -> {
                        GlassInnerSurface(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = WaterCyanSecondary,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Memeriksa versi terbaru...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    is UpdateUiState.UpToDate -> {
                        GlassInnerSurface(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            accentBorder = EmeraldSuccessBorder
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldSuccessSubtle),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Aplikasi Sudah Terbaru",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldSuccess
                                    )
                                    Text(
                                        text = "Dicek pada ${state.checkedAtLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMutedDark
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onCheckUpdate,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BentoBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("recheck_update_button")
                            ) {
                                Text("Cek Ulang", color = TextSecondaryDark, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldSuccess,
                                    contentColor = Color(0xFF042F1E)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Tutup", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    is UpdateUiState.UpdateAvailable -> {
                        val info = state.info
                        VersionComparisonBanner(info = info)
                        ChangelogBox(changelog = info.changelog)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenBrowserFallback(AppUpdateManager.RELEASES_PAGE_URL) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BentoBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("fallback_browser_update_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInBrowser,
                                    contentDescription = null,
                                    tint = TextSecondaryDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Browser", color = TextSecondaryDark)
                            }
                            Button(
                                onClick = { onDownloadUpdate(info) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricGoldPrimary,
                                    contentColor = Color(0xFF1F1600)
                                ),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .testTag("download_update_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Unduh & Pasang", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    is UpdateUiState.Downloading -> {
                        VersionComparisonBanner(info = state.info)

                        GlassInnerSurface(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            accentBorder = WaterCyanBorder
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Mengunduh pembaruan APK...",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = WaterCyanLight
                                    )
                                    Text(
                                        text = if (state.totalBytes > 0) "${state.percent}%" else "Memproses",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = ElectricGoldPrimary
                                    )
                                }

                                if (state.totalBytes > 0) {
                                    LinearProgressIndicator(
                                        progress = { (state.percent / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(99.dp)),
                                        color = ElectricGoldPrimary,
                                        trackColor = Color(0x26FFFFFF)
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(99.dp)),
                                        color = WaterCyanSecondary,
                                        trackColor = Color(0x26FFFFFF)
                                    )
                                }

                                Text(
                                    text = if (state.totalBytes > 0) {
                                        "${AppUpdateManager.formatMegabytes(state.downloadedBytes)} / ${AppUpdateManager.formatMegabytes(state.totalBytes)}"
                                    } else {
                                        "${AppUpdateManager.formatMegabytes(state.downloadedBytes)} terunduh"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = TextMutedDark
                                )
                            }
                        }

                        TextButton(
                            onClick = onCancelDownload,
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("cancel_download_update_button")
                        ) {
                            Text("Batalkan Unduhan", color = RoseAlert, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    is UpdateUiState.ReadyToInstall -> {
                        VersionComparisonBanner(info = state.info)

                        if (state.needsInstallPermission) {
                            GlassInnerSurface(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 14.dp,
                                accentBorder = ElectricGoldBorder
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Security,
                                        contentDescription = null,
                                        tint = ElectricGoldPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Aktifkan izin \"Izinkan dari sumber ini\" agar sistem Android dapat memasang pembaruan APK.",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                                        color = TextSecondaryDark
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOpenPermissionSettings,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ElectricGoldBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("open_install_permission_button")
                                ) {
                                    Text("Buka Izin", color = ElectricGoldPrimary, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = onInstallNow,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldSuccess,
                                        contentColor = Color(0xFF042F1E)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("install_update_button")
                                ) {
                                    Text("Pasang", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            GlassInnerSurface(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 14.dp,
                                accentBorder = EmeraldSuccessBorder
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "File APK (${AppUpdateManager.formatMegabytes(state.apkFile.length())}) siap dipasang. Pastikan ditandatangani dengan keystore yang sama.",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                                        color = TextSecondaryDark
                                    )
                                }
                            }

                            Button(
                                onClick = onInstallNow,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricGoldPrimary,
                                    contentColor = Color(0xFF1F1600)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("install_update_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.InstallMobile,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Pasang Sekarang", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    is UpdateUiState.Error -> {
                        GlassInnerSurface(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            accentBorder = RoseAlertBorder
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = RoseAlert,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenBrowserFallback(state.fallbackUrl) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BentoBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("error_open_browser_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInBrowser,
                                    contentDescription = null,
                                    tint = TextSecondaryDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Browser", color = TextSecondaryDark)
                            }
                            Button(
                                onClick = onCheckUpdate,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WaterCyanPrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .testTag("retry_update_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Coba Lagi", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VersionComparisonBanner(info: RemoteUpdateInfo) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ElectricGoldSubtle,
        border = BorderStroke(1.dp, ElectricGoldBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.NewReleases,
                    contentDescription = null,
                    tint = ElectricGoldPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Pembaruan Tersedia",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        ),
                        color = ElectricGoldPrimary
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} → v${info.versionName} (Build ${info.versionCode})",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (info.releaseDate.isNotBlank()) {
                Text(
                    text = info.releaseDate,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextSecondaryDark
                )
            }
        }
    }
}

@Composable
private fun ChangelogBox(changelog: List<String>) {
    GlassInnerSurface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 180.dp),
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "WHAT'S NEW / CHANGELOG",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = WaterCyanSecondary
            )

            if (changelog.isEmpty()) {
                Text(
                    text = "Pembaruan performa dan perbaikan bug.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryDark
                )
            } else {
                changelog.forEach { item ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(ElectricGoldPrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
