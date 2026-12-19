package com.example.ui.electricity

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ElectricityRecord
import com.example.ui.components.ExecutiveElectricCompactCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassInnerSurface
import com.example.ui.components.LocationBadge
import com.example.ui.components.LocationSelectorBar
import com.example.ui.components.TokenDisplayCard
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCardElevated
import com.example.ui.theme.ElectricGoldBorder
import com.example.ui.theme.ElectricGoldPrimary
import com.example.ui.theme.ElectricGoldSubtle
import com.example.ui.theme.GlassInnerFill
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.viewmodel.UtilityUiState
import com.example.ui.viewmodel.UtilityViewModel

@Composable
fun ElectricityScreen(
    uiState: UtilityUiState,
    viewModel: UtilityViewModel
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<ElectricityRecord?>(null) }
    var deletingRecord by remember { mutableStateOf<ElectricityRecord?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredRecords = remember(uiState.electricityRecords, searchQuery) {
        if (searchQuery.isBlank()) {
            uiState.electricityRecords
        } else {
            uiState.electricityRecords.filter {
                val cal = java.util.Calendar.getInstance().apply { timeInMillis = it.dateEpochMillis }
                val monthName = java.text.SimpleDateFormat("MMMM", java.util.Locale("id", "ID")).format(cal.time)

                it.customerName.contains(searchQuery, ignoreCase = true) ||
                    it.meterNumber.contains(searchQuery, ignoreCase = true) ||
                    it.tokenNumber.contains(searchQuery, ignoreCase = true) ||
                    it.merchant.contains(searchQuery, ignoreCase = true) ||
                    it.notes.contains(searchQuery, ignoreCase = true) ||
                    monthName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Fixed Header Section: Combined Glass Hero + Location Selector + Search Bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExecutiveElectricCompactCard(
                    uiState = uiState,
                    onTimeFilterClick = { viewModel.toggleTimeFilter() },
                    modifier = Modifier.testTag("electricity_hero_metric_card")
                )

                LocationSelectorBar(
                    profiles = uiState.profiles,
                    selectedLocation = uiState.selectedLocationFilter,
                    onSelectLocation = { viewModel.setLocationFilter(it) },
                    isElectricTheme = true,
                    modifier = Modifier.testTag("electricity_location_selector_bar")
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Cari bulan, token, ID meter, catatan...",
                            color = TextMutedDark,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari",
                            tint = ElectricGoldPrimary.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("electricity_search_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0x8A0D1424),
                        unfocusedContainerColor = GlassInnerFill,
                        focusedBorderColor = ElectricGoldBorder,
                        unfocusedBorderColor = BentoBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = ElectricGoldPrimary
                    )
                )
            }

            // Scrollable Payment History List (Only this section scrolls)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("electricity_record_list"),
                contentPadding = PaddingValues(bottom = 92.dp, top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filteredRecords.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .testTag("electricity_empty_state_card"),
                            cornerRadius = 24.dp,
                            accentTint = ElectricGoldPrimary
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(ElectricGoldSubtle)
                                        .border(1.dp, ElectricGoldBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ElectricBolt,
                                        contentDescription = null,
                                        tint = ElectricGoldPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = if (searchQuery.isNotBlank()) "Tidak Ditemukan" else "Belum Ada Riwayat Token",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (searchQuery.isNotBlank()) {
                                        "Coba kata kunci lain atau hapus pencarian."
                                    } else {
                                        "Klik 'Catat Token' untuk menambahkan histori pembelian listrik PLN."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMutedDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                items(filteredRecords, key = { it.id }) { record ->
                    ElectricityRecordCard(
                        record = record,
                        onEdit = { editingRecord = record },
                        onDelete = { deletingRecord = record }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = ElectricGoldPrimary,
            contentColor = Color(0xFF1F1600),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_electricity_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Add, contentDescription = "Beli Token")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Catat Token", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }

    if (showAddDialog) {
        AddEditElectricityDialog(
            initialRecord = null,
            presets = uiState.presets,
            profiles = uiState.profiles,
            defaultSelectedLocation = uiState.selectedLocationFilter,
            defaultMeter = uiState.config.defaultPlnMeterNumber,
            onDismiss = { showAddDialog = false },
            onSave = { viewModel.addOrUpdateElectricity(it) },
            onEstimateKwh = { viewModel.estimateKwhForNominal(it) }
        )
    }

    editingRecord?.let { record ->
        AddEditElectricityDialog(
            initialRecord = record,
            presets = uiState.presets,
            profiles = uiState.profiles,
            defaultSelectedLocation = record.customerName,
            defaultMeter = uiState.config.defaultPlnMeterNumber,
            onDismiss = { editingRecord = null },
            onSave = {
                viewModel.addOrUpdateElectricity(it)
                editingRecord = null
            },
            onEstimateKwh = { viewModel.estimateKwhForNominal(it) }
        )
    }

    deletingRecord?.let { record ->
        AlertDialog(
            onDismissRequest = { deletingRecord = null },
            containerColor = BentoCardElevated,
            title = { Text("Hapus Catatan Listrik?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Catatan pembelian token ${UtilityViewModel.formatRupiah(record.nominal)} (${record.kwhReceived} kWh) akan dihapus secara permanen.",
                    color = TextSecondaryDark
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteElectricity(record)
                        deletingRecord = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseAlert, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_delete_electricity_button")
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletingRecord = null },
                    modifier = Modifier.testTag("cancel_delete_electricity_button")
                ) {
                    Text("Batal", color = TextSecondaryDark)
                }
            },
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
        )
    }
}

@Composable
fun ElectricityRecordCard(
    record: ElectricityRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("electricity_card_${record.id}"),
        cornerRadius = 22.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = UtilityViewModel.formatRupiah(record.nominal),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = ElectricGoldPrimary
                        )
                    )
                    Text(
                        text = UtilityViewModel.formatDate(record.dateEpochMillis),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = TextMutedDark
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ElectricGoldSubtle,
                    border = BorderStroke(1.dp, ElectricGoldBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ElectricBolt,
                            contentDescription = null,
                            tint = ElectricGoldPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${record.kwhReceived} kWh",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = ElectricGoldPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (record.tokenNumber.isNotBlank()) {
                TokenDisplayCard(tokenNumber = record.tokenNumber)
                Spacer(modifier = Modifier.height(10.dp))
            }

            GlassInnerSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 14.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (record.customerName.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LocationBadge(
                                    locationName = record.customerName,
                                    isElectric = true
                                )
                                if (record.merchant.isNotEmpty()) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "• ${record.merchant}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = TextMutedDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Text(
                            text = "ID: ${record.meterNumber.ifEmpty { "-" }} • ${record.tariffType}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.4.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = TextSecondaryDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.testTag("edit_electricity_${record.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = TextSecondaryDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_electricity_${record.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus",
                                tint = RoseAlert,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (record.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Catatan: ${record.notes}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontStyle = FontStyle.Italic,
                        fontSize = 11.sp
                    ),
                    color = TextMutedDark
                )
            }
        }
    }
}
