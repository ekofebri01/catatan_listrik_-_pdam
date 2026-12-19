package com.example.ui.database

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PlnTariffHelper
import com.example.data.local.entity.CustomerProfile
import com.example.data.local.entity.ElectricityPreset
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassInnerSurface
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCardElevated
import com.example.ui.theme.BentoVioletBorder
import com.example.ui.theme.BentoVioletPrimary
import com.example.ui.theme.BentoVioletSubtle
import com.example.ui.theme.ElectricGoldBorder
import com.example.ui.theme.ElectricGoldPrimary
import com.example.ui.theme.ElectricGoldSubtle
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSuccessBorder
import com.example.ui.theme.EmeraldSuccessSubtle
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.WaterCyanBorder
import com.example.ui.theme.WaterCyanLight
import com.example.ui.theme.WaterCyanSecondary
import com.example.ui.theme.WaterCyanSubtle
import com.example.ui.viewmodel.UtilityUiState
import com.example.ui.viewmodel.UtilityViewModel

@Composable
fun DatabaseManagementScreen(
    uiState: UtilityUiState,
    viewModel: UtilityViewModel,
    onNavigateToBackup: () -> Unit = {}
) {
    var showAddPresetDialog by remember { mutableStateOf(false) }
    var editingPreset by remember { mutableStateOf<ElectricityPreset?>(null) }
    var deletingPreset by remember { mutableStateOf<ElectricityPreset?>(null) }

    var showWaterTariffDialog by remember { mutableStateOf(false) }

    var showAddProfileDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<CustomerProfile?>(null) }
    var deletingProfile by remember { mutableStateOf<CustomerProfile?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("database_management_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section 1: Glass Header Info Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                accentTint = BentoVioletPrimary
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BentoVioletSubtle)
                            .border(1.dp, BentoVioletBorder, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = BentoVioletPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Database & Konfigurasi Tarif",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Kelola rasio token listrik, rumus PDAM & profil meteran",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = TextSecondaryDark
                        )
                    }
                }
            }
        }

        // Section 2: Electricity Presets
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ElectricBolt,
                                contentDescription = null,
                                tint = ElectricGoldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Preset Token Listrik",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElectricGoldSubtle,
                            border = BorderStroke(1.dp, ElectricGoldBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showAddPresetDialog = true }
                                .testTag("add_preset_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = ElectricGoldPrimary, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tambah", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ElectricGoldPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Edit perbandingan nominal pembelian dan kWh didapat (misal 50k dpt 33.2 kWh, 100k dpt 66.8 kWh):",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = TextMutedDark
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.presets.distinctBy { it.nominal }.forEach { preset ->
                            GlassInnerSurface(
                                cornerRadius = 14.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("preset_row_${preset.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = UtilityViewModel.formatRupiah(preset.nominal),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = ElectricGoldPrimary,
                                                fontSize = 15.sp,
                                                fontFeatureSettings = "tnum"
                                            )
                                        )
                                        Text(
                                            text = "Mendapat: ${preset.kwhReceived} kWh${if (preset.label.isNotEmpty()) " • ${preset.label}" else ""}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            color = TextSecondaryDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { editingPreset = preset },
                                            modifier = Modifier.testTag("edit_preset_${preset.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit Preset",
                                                tint = TextSecondaryDark,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { deletingPreset = preset },
                                            modifier = Modifier.testTag("delete_preset_${preset.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Hapus Preset",
                                                tint = RoseAlert,
                                                modifier = Modifier.size(18.dp)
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

        // Section 3: Water Tariff Configuration
        item {
            val cfg = uiState.config
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = WaterCyanSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Konfigurasi Tarif PDAM",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WaterCyanSubtle,
                            border = BorderStroke(1.dp, WaterCyanBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showWaterTariffDialog = true }
                                .testTag("edit_water_tariff_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = null, tint = WaterCyanSecondary, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Atur Tarif", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WaterCyanSecondary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GlassInnerSurface(
                        cornerRadius = 16.dp,
                        accentBorder = WaterCyanBorder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TariffSummaryRow("Biaya Beban / Abonemen", UtilityViewModel.formatRupiah(cfg.defaultWaterBaseFee))
                            TariffSummaryRow("Biaya Administrasi PDAM", UtilityViewModel.formatRupiah(cfg.defaultWaterAdminFee))
                            TariffSummaryRow("Pemeliharaan Meter", UtilityViewModel.formatRupiah(cfg.defaultWaterMaintenanceFee))
                            TariffSummaryRow(
                                label = "Model Perhitungan",
                                value = if (cfg.isTierPricingEnabled) {
                                    "Bertingkat (Blok 1–3)"
                                } else {
                                    "Flat @ ${UtilityViewModel.formatRupiah(cfg.defaultWaterRatePerM3)}/m³"
                                },
                                valueColor = WaterCyanLight
                            )
                        }
                    }
                }
            }
        }

        // Section 4: Customer Profile Management
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = BentoVioletPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Profil Lokasi & Meteran",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BentoVioletSubtle,
                            border = BorderStroke(1.dp, BentoVioletBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showAddProfileDialog = true }
                                .testTag("add_profile_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = BentoVioletPrimary, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tambah", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BentoVioletPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.profiles.forEach { profile ->
                            GlassInnerSurface(
                                cornerRadius = 14.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            profile.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        val option = PlnTariffHelper.getOptionByCode(profile.plnTariffType)
                                        val rateText = if (profile.plnTariffType == "CUSTOM") {
                                            "Rp ${profile.customRatePerKwh}/kWh"
                                        } else {
                                            "Rp ${option.ratePerKwh}/kWh"
                                        }
                                        Text(
                                            "PLN: ${profile.plnMeterNumber.ifBlank { "-" }} • ${option.name} ($rateText)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            color = TextSecondaryDark
                                        )
                                        if (profile.pdamMeterNumber.isNotEmpty()) {
                                            Text(
                                                "PDAM: ${profile.pdamMeterNumber} (${profile.pdamName})",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                color = TextSecondaryDark
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { editingProfile = profile }) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Edit Profil",
                                                tint = TextSecondaryDark,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        if (uiState.profiles.size > 1) {
                                            IconButton(onClick = { deletingProfile = profile }) {
                                                Icon(
                                                    Icons.Default.DeleteOutline,
                                                    contentDescription = "Hapus Profil",
                                                    tint = RoseAlert,
                                                    modifier = Modifier.size(18.dp)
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
        }

        // Section 5: Dedicated Link to Backup & Sync Tab
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("navigate_to_backup_card"),
                cornerRadius = 24.dp,
                accentTint = EmeraldSuccess,
                onClick = onNavigateToBackup
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(EmeraldSuccessSubtle)
                                .border(1.dp, EmeraldSuccessBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Cadangkan & Sinkronisasi",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Ekspor/Impor JSON & sinkronisasi Cloud",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = TextSecondaryDark
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldSuccessSubtle,
                        border = BorderStroke(1.dp, EmeraldSuccessBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Buka",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = EmeraldSuccess
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showAddPresetDialog) {
        AddEditPresetDialog(
            preset = null,
            onDismiss = { showAddPresetDialog = false },
            onSave = { viewModel.addOrUpdatePreset(it) }
        )
    }

    editingPreset?.let { preset ->
        AddEditPresetDialog(
            preset = preset,
            onDismiss = { editingPreset = null },
            onSave = {
                viewModel.addOrUpdatePreset(it)
                editingPreset = null
            }
        )
    }

    deletingPreset?.let { preset ->
        AlertDialog(
            onDismissRequest = { deletingPreset = null },
            containerColor = BentoCardElevated,
            title = { Text("Hapus Preset Listrik?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Preset ${UtilityViewModel.formatRupiah(preset.nominal)} (${preset.kwhReceived} kWh) akan dihapus.",
                    color = TextSecondaryDark
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePreset(preset)
                        deletingPreset = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseAlert, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_delete_preset_button")
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPreset = null }) {
                    Text("Batal", color = TextSecondaryDark)
                }
            },
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
        )
    }

    if (showWaterTariffDialog) {
        EditWaterTariffDialog(
            config = uiState.config,
            onDismiss = { showWaterTariffDialog = false },
            onSave = { viewModel.saveConfig(it) }
        )
    }

    if (showAddProfileDialog) {
        AddEditProfileDialog(
            profile = null,
            onDismiss = { showAddProfileDialog = false },
            onSave = { viewModel.addOrUpdateProfile(it) }
        )
    }

    editingProfile?.let { profile ->
        AddEditProfileDialog(
            profile = profile,
            onDismiss = { editingProfile = null },
            onSave = {
                viewModel.addOrUpdateProfile(it)
                editingProfile = null
            }
        )
    }

    deletingProfile?.let { profile ->
        AlertDialog(
            onDismissRequest = { deletingProfile = null },
            containerColor = BentoCardElevated,
            title = { Text("Hapus Profil Lokasi?", fontWeight = FontWeight.Bold) },
            text = { Text("Profil '${profile.name}' akan dihapus.", color = TextSecondaryDark) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteProfile(profile)
                        deletingProfile = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseAlert, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingProfile = null }) {
                    Text("Batal", color = TextSecondaryDark)
                }
            },
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
        )
    }
}

@Composable
private fun TariffSummaryRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = TextSecondaryDark
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor
        )
    }
}
