package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.CustomerProfile
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.ElectricGoldBorder
import com.example.ui.theme.ElectricGoldPrimary
import com.example.ui.theme.ElectricGoldSecondary
import com.example.ui.theme.ElectricGoldSubtle
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassInnerFill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.RoseAlertBorder
import com.example.ui.theme.RoseAlertSubtle
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.WaterCyanBorder
import com.example.ui.theme.WaterCyanLight
import com.example.ui.theme.WaterCyanSecondary
import com.example.ui.theme.WaterCyanSubtle
import com.example.ui.viewmodel.TimeFilter
import com.example.ui.viewmodel.UtilityUiState
import com.example.ui.viewmodel.UtilityViewModel

@Composable
fun ExecutiveHeroMetricCard(
    modifier: Modifier = Modifier,
    title: String,
    primaryValue: String,
    secondaryValue: String,
    primarySublabel: String,
    secondarySublabel: String,
    icon: ImageVector,
    isElectric: Boolean,
    timeFilterLabel: String,
    onTimeFilterClick: () -> Unit,
    actionButtonText: String = if (isElectric) "Beli Token" else "Catat Meter",
    onActionClick: (() -> Unit)? = null
) {
    val accentColor = if (isElectric) ElectricGoldPrimary else WaterCyanSecondary
    val lightAccentColor = if (isElectric) ElectricGoldSecondary else WaterCyanLight
    val pillBg = if (isElectric) ElectricGoldSubtle else WaterCyanSubtle
    val pillBorder = if (isElectric) ElectricGoldBorder else WaterCyanBorder
    val categoryLabel = if (isElectric) "LISTRIK • PRABAYAR" else "PDAM • AIR BERSIH"

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 26.dp,
        accentTint = accentColor
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor.copy(alpha = 0.09f),
                modifier = Modifier
                    .size(88.dp)
                    .align(Alignment.TopEnd)
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = categoryLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp
                        ),
                        color = TextSecondaryDark
                    )
                }

                Text(
                    text = primarySublabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextMutedDark
                )

                Text(
                    text = primaryValue,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.6).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = secondarySublabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextMutedDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = secondaryValue,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = lightAccentColor
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = pillBg,
                        border = BorderStroke(1.dp, pillBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onTimeFilterClick() }
                    ) {
                        Text(
                            text = timeFilterLabel,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = accentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TokenDisplayCard(
    tokenNumber: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    val formattedToken = UtilityViewModel.formatTokenFormatted(tokenNumber)

    GlassInnerSurface(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        accentBorder = ElectricGoldBorder,
        onClick = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("PLN Token", tokenNumber.replace(Regex("[^0-9]"), ""))
            clipboard.setPrimaryClip(clip)
            copied = true
            Toast.makeText(context, "Nomor Token PLN disalin ke clipboard!", Toast.LENGTH_SHORT).show()
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "NO. STROOM TOKEN PLN",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ElectricGoldSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (formattedToken.isNotEmpty()) formattedToken else "-",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        fontSize = 14.sp
                    ),
                    color = ElectricGoldPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (copied) EmeraldSuccess.copy(alpha = 0.2f) else ElectricGoldSubtle)
                    .border(
                        1.dp,
                        if (copied) EmeraldSuccess.copy(alpha = 0.45f) else ElectricGoldBorder,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                    contentDescription = "Salin Token",
                    tint = if (copied) EmeraldSuccess else ElectricGoldPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun LocationSelectorBar(
    profiles: List<CustomerProfile>,
    selectedLocation: String?,
    onSelectLocation: (String?) -> Unit,
    modifier: Modifier = Modifier,
    isElectricTheme: Boolean = true,
    onAddNewLocation: (() -> Unit)? = null
) {
    val activeBorderColor = if (isElectricTheme) ElectricGoldBorder else WaterCyanBorder
    val activeSubtleColor = if (isElectricTheme) ElectricGoldSubtle else WaterCyanSubtle
    val activeTextColor = if (isElectricTheme) ElectricGoldPrimary else WaterCyanSecondary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isAllSelected = selectedLocation == null
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isAllSelected) activeSubtleColor else GlassInnerFill,
            border = BorderStroke(
                1.dp,
                if (isAllSelected) activeBorderColor else BentoBorder
            ),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onSelectLocation(null) }
                .testTag("location_filter_all")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = null,
                    tint = if (isAllSelected) activeTextColor else TextMutedDark,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Semua Lokasi",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isAllSelected) activeTextColor else TextSecondaryDark
                )
            }
        }

        profiles.forEach { profile ->
            val isSelected = selectedLocation.equals(profile.name, ignoreCase = true)
            val icon = when {
                profile.name.contains("kontrakan", ignoreCase = true) ||
                    profile.name.contains("kost", ignoreCase = true) ||
                    profile.name.contains("kios", ignoreCase = true) ||
                    profile.name.contains("2", ignoreCase = true) -> Icons.Default.Apartment
                else -> Icons.Default.Home
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) activeSubtleColor else GlassInnerFill,
                border = BorderStroke(
                    1.dp,
                    if (isSelected) activeBorderColor else BentoBorder
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectLocation(profile.name) }
                    .testTag("location_filter_${profile.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) activeTextColor else TextMutedDark,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) activeTextColor else TextSecondaryDark
                    )
                }
            }
        }

        if (onAddNewLocation != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GlassInnerFill,
                border = BorderStroke(1.dp, BentoBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onAddNewLocation() }
                    .testTag("add_new_location_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Lokasi",
                        tint = TextMutedDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tambah",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = TextMutedDark
                    )
                }
            }
        }
    }
}

@Composable
fun LocationBadge(
    locationName: String,
    modifier: Modifier = Modifier,
    isElectric: Boolean = true
) {
    val bg = if (isElectric) ElectricGoldSubtle else WaterCyanSubtle
    val border = if (isElectric) ElectricGoldBorder else WaterCyanBorder
    val text = if (isElectric) ElectricGoldPrimary else WaterCyanSecondary
    val icon = when {
        locationName.contains("kontrakan", ignoreCase = true) ||
            locationName.contains("kost", ignoreCase = true) ||
            locationName.contains("kios", ignoreCase = true) ||
            locationName.contains("2", ignoreCase = true) -> Icons.Default.Apartment
        else -> Icons.Default.Home
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = text,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = locationName.ifEmpty { "Lokasi 1" },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.2.sp
                ),
                color = text
            )
        }
    }
}

@Composable
fun ExecutiveElectricCompactCard(
    uiState: UtilityUiState,
    onTimeFilterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokenDays = if (uiState.estimatedDailyKwh > 0) (63.6 / uiState.estimatedDailyKwh).toInt() else 0

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 26.dp,
        accentTint = ElectricGoldPrimary
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Icon(
                imageVector = Icons.Default.ElectricBolt,
                contentDescription = null,
                tint = ElectricGoldPrimary.copy(alpha = 0.08f),
                modifier = Modifier
                    .size(92.dp)
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(ElectricGoldPrimary)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = "LISTRIK • PRABAYAR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ElectricGoldSecondary
                        )
                    }

                    Surface(
                        onClick = onTimeFilterClick,
                        shape = RoundedCornerShape(12.dp),
                        color = ElectricGoldSubtle,
                        border = BorderStroke(1.dp, ElectricGoldBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = if (uiState.selectedTimeFilter == TimeFilter.THIS_MONTH) "Bulan Ini" else "Semua Waktu",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ElectricGoldPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TOTAL BIAYA TOKEN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 0.9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextMutedDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = UtilityViewModel.formatRupiah(uiState.totalElectricitySpentThisMonth),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "ENERGI MASUK",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 0.9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextMutedDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = UtilityViewModel.formatKwh(uiState.totalKwhThisMonth),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = ElectricGoldPrimary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassInnerSurface(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 12.dp
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(
                                text = "RATA2 HARIAN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    letterSpacing = 0.7.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextMutedDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = UtilityViewModel.formatKwh(uiState.estimatedDailyKwh),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = ElectricGoldPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    GlassInnerSurface(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 12.dp
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(
                                text = "DURASI TOKEN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    letterSpacing = 0.7.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextMutedDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (tokenDays > 0) "~ $tokenDays Hari" else "-",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = ElectricGoldPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    GlassInnerSurface(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 12.dp
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(
                                text = "PROYEKSI BLN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    letterSpacing = 0.7.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextMutedDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = UtilityViewModel.formatKwh(uiState.estimatedMonthlyKwh),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = ElectricGoldPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExecutiveWaterCompactCard(
    uiState: UtilityUiState,
    onTimeFilterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 26.dp,
        accentTint = WaterCyanSecondary
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Icon(
                imageVector = Icons.Default.WaterDrop,
                contentDescription = null,
                tint = WaterCyanSecondary.copy(alpha = 0.08f),
                modifier = Modifier
                    .size(92.dp)
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(WaterCyanSecondary)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = "PDAM • AIR BERSIH",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = WaterCyanLight
                        )
                    }

                    Surface(
                        onClick = onTimeFilterClick,
                        shape = RoundedCornerShape(12.dp),
                        color = WaterCyanSubtle,
                        border = BorderStroke(1.dp, WaterCyanBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = if (uiState.selectedTimeFilter == TimeFilter.THIS_MONTH) "Bulan Ini" else "Semua Waktu",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = WaterCyanSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ESTIMASI TAGIHAN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 0.9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextMutedDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = UtilityViewModel.formatRupiah(uiState.totalWaterBillEstimatedThisMonth),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "PEMAKAIAN AIR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 0.9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextMutedDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = UtilityViewModel.formatM3(uiState.totalWaterUsageThisMonth),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = WaterCyanSecondary
                        )
                    }
                }

                if (uiState.unpaidWaterBillsCount > 0) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = RoseAlertSubtle,
                        border = BorderStroke(1.dp, RoseAlertBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(RoseAlert.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PendingActions,
                                    contentDescription = null,
                                    tint = RoseAlert,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${uiState.unpaidWaterBillsCount} Tagihan Belum Dibayar",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = RoseAlert
                            )
                        }
                    }
                }
            }
        }
    }
}
