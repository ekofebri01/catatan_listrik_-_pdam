package com.example.ui.water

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.WaterRecord
import com.example.ui.components.ExecutiveWaterCompactCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassInnerSurface
import com.example.ui.components.LocationBadge
import com.example.ui.components.LocationSelectorBar
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCardElevated
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSuccessBorder
import com.example.ui.theme.EmeraldSuccessSubtle
import com.example.ui.theme.GlassInnerFill
import com.example.ui.theme.JetBrainsMonoFontFamily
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
import com.example.ui.viewmodel.UtilityUiState
import com.example.ui.viewmodel.UtilityViewModel

@Composable
fun WaterScreen(
    uiState: UtilityUiState,
    viewModel: UtilityViewModel
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<WaterRecord?>(null) }
    var deletingRecord by remember { mutableStateOf<WaterRecord?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredRecords = remember(uiState.waterRecords, searchQuery) {
        if (searchQuery.isBlank()) {
            uiState.waterRecords
        } else {
            uiState.waterRecords.filter {
                it.customerName.contains(searchQuery, ignoreCase = true) ||
                    it.meterNumber.contains(searchQuery, ignoreCase = true) ||
                    it.pdamRegionName.contains(searchQuery, ignoreCase = true) ||
                    it.notes.contains(searchQuery, ignoreCase = true) ||
                    UtilityViewModel.getMonthName(it.periodMonth).contains(searchQuery, ignoreCase = true)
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
            // Fixed Header Section: Combined Glass Hero + Cyan Location Selector + Search Bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExecutiveWaterCompactCard(
                    uiState = uiState,
                    onTimeFilterClick = { viewModel.toggleTimeFilter() },
                    modifier = Modifier.testTag("water_hero_metric_card")
                )

                LocationSelectorBar(
                    profiles = uiState.profiles,
                    selectedLocation = uiState.selectedLocationFilter,
                    onSelectLocation = { viewModel.setLocationFilter(it) },
                    isElectricTheme = false,
                    modifier = Modifier.testTag("water_location_selector_bar")
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Cari bulan, no meter, lokasi, catatan...",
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
                            tint = WaterCyanSecondary.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("water_search_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0x8A0D1424),
                        unfocusedContainerColor = GlassInnerFill,
                        focusedBorderColor = WaterCyanBorder,
                        unfocusedBorderColor = BentoBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = WaterCyanSecondary
                    )
                )
            }

            // Scrollable Payment History List (Only this section scrolls)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("water_record_list"),
                contentPadding = PaddingValues(bottom = 92.dp, top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filteredRecords.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .testTag("water_empty_state_card"),
                            cornerRadius = 24.dp,
                            accentTint = WaterCyanSecondary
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
                                        .background(WaterCyanSubtle)
                                        .border(1.dp, WaterCyanBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WaterDrop,
                                        contentDescription = null,
                                        tint = WaterCyanSecondary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = if (searchQuery.isNotBlank()) "Tidak Ditemukan" else "Belum Ada Catatan Meteran Air",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (searchQuery.isNotBlank()) {
                                        "Coba kata kunci pencarian lainnya."
                                    } else {
                                        "Catat stand meter air Anda untuk menghitung pemakaian m³ & estimasi tagihan otomatis."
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
                    WaterRecordCard(
                        record = record,
                        onEdit = { editingRecord = record },
                        onDelete = { deletingRecord = record },
                        onTogglePaid = { isPaid ->
                            viewModel.markWaterAsPaid(record, isPaid)
                        }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = WaterCyanPrimary,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_water_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Add, contentDescription = "Catat Meter Air")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Catat Meter Air", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }

    if (showAddDialog) {
        val latest = uiState.waterRecords.firstOrNull()
        AddEditWaterDialog(
            initialRecord = null,
            latestRecord = latest,
            config = uiState.config,
            profiles = uiState.profiles,
            defaultSelectedLocation = uiState.selectedLocationFilter,
            onGetLatestForLocation = { loc -> viewModel.getLatestWaterRecordForLocation(loc) },
            onDismiss = { showAddDialog = false },
            onSave = { viewModel.addOrUpdateWater(it) },
            onCalculateBill = { viewModel.calculateEstimatedWaterBill(it) }
        )
    }

    editingRecord?.let { record ->
        AddEditWaterDialog(
            initialRecord = record,
            latestRecord = null,
            config = uiState.config,
            profiles = uiState.profiles,
            defaultSelectedLocation = record.customerName,
            onGetLatestForLocation = { loc -> viewModel.getLatestWaterRecordForLocation(loc) },
            onDismiss = { editingRecord = null },
            onSave = {
                viewModel.addOrUpdateWater(it)
                editingRecord = null
            },
            onCalculateBill = { viewModel.calculateEstimatedWaterBill(it) }
        )
    }

    deletingRecord?.let { record ->
        AlertDialog(
            onDismissRequest = { deletingRecord = null },
            containerColor = BentoCardElevated,
            title = { Text("Hapus Catatan PDAM?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Catatan meteran periode ${UtilityViewModel.getMonthName(record.periodMonth)} ${record.periodYear} akan dihapus.",
                    color = TextSecondaryDark
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteWater(record)
                        deletingRecord = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseAlert, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("confirm_delete_water_button")
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletingRecord = null },
                    modifier = Modifier.testTag("cancel_delete_water_button")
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
fun WaterRecordCard(
    record: WaterRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTogglePaid: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("water_card_${record.id}"),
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
                        text = "${UtilityViewModel.getMonthName(record.periodMonth)} ${record.periodYear}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Dicatat: ${UtilityViewModel.formatDateShort(record.readingDateEpochMillis)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = TextMutedDark
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (record.isPaid) EmeraldSuccessSubtle else RoseAlertSubtle,
                    border = BorderStroke(
                        1.dp,
                        if (record.isPaid) EmeraldSuccessBorder else RoseAlertBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTogglePaid(!record.isPaid) }
                        .testTag("toggle_paid_water_${record.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (record.isPaid) Icons.Default.CheckCircle else Icons.Default.PendingActions,
                            contentDescription = null,
                            tint = if (record.isPaid) EmeraldSuccess else RoseAlert,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (record.isPaid) "LUNAS" else "BELUM BAYAR",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.4.sp
                            ),
                            color = if (record.isPaid) EmeraldSuccess else RoseAlert
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            GlassInnerSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                accentBorder = WaterCyanBorder
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "STAND AWAL",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, letterSpacing = 0.8.sp),
                            color = TextMutedDark
                        )
                        Text(
                            text = "${record.previousMeterReading}",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = WaterCyanSecondary,
                        modifier = Modifier.size(16.dp)
                    )

                    Column {
                        Text(
                            text = "STAND AKHIR",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, letterSpacing = 0.8.sp),
                            color = TextMutedDark
                        )
                        Text(
                            text = "${record.currentMeterReading}",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.dp)
                            .background(BentoBorder)
                    )

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "PEMAKAIAN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = WaterCyanSecondary
                        )
                        Text(
                            text = UtilityViewModel.formatM3(record.usageM3),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = WaterCyanLight
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (record.isPaid && record.actualPaidAmount > 0) "TOTAL DIBAYAR" else "PERKIRAAN TAGIHAN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextMutedDark
                    )
                    Text(
                        text = UtilityViewModel.formatRupiah(record.effectiveBillAmount()),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        ),
                        color = if (record.isPaid) EmeraldSuccess else WaterCyanSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_water_${record.id}")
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
                        modifier = Modifier.testTag("delete_water_${record.id}")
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

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (record.customerName.isNotEmpty()) {
                    LocationBadge(
                        locationName = record.customerName,
                        isElectric = false
                    )
                }
                if (record.meterNumber.isNotEmpty() || record.pdamRegionName.isNotEmpty()) {
                    Text(
                        text = "No. ${record.meterNumber.ifEmpty { "-" }} • ${record.pdamRegionName}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = TextMutedDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (record.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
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
