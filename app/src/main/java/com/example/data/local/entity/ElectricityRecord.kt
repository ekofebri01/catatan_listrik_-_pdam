package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabel riwayat pembelian token listrik prabayar PLN.
 * Menyimpan nominal rupiah, konversi kWh, nomor token 20 digit, identitas meter,
 * serta biaya admin/PPJ agar mudah diedit, diaudit, dan diekspor ke JSON backup.
 *
 * Catatan: Nama field dijaga persis sama agar kompatibel penuh dengan file
 * cadangan VoltHydro_Backup.json dan skema Room v3.
 */
@Entity(tableName = "electricity_records")
data class ElectricityRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochMillis: Long = System.currentTimeMillis(),
    val nominal: Double,
    val kwhReceived: Double,
    val tokenNumber: String = "",
    val meterNumber: String = "",
    val customerName: String = "",
    val tariffType: String = "R-1/1300 VA",
    val adminFee: Double = 2500.0,
    val ppjAmount: Double = 0.0,
    val isAppliedToMeter: Boolean = true,
    val notes: String = "",
    val merchant: String = "PLN Mobile"
) {
    /** Total biaya keluar aktual termasuk nominal token dan biaya admin. */
    fun totalPaidAmount(): Double = nominal + adminFee

    /** Harga efektif per kWh setelah dipotong biaya admin & pajak PPJ. */
    fun effectivePricePerKwh(): Double {
        if (kwhReceived <= 0.0) return 0.0
        val netEnergyCost = (nominal - ppjAmount).coerceAtLeast(0.0)
        return netEnergyCost / kwhReceived
    }
}
