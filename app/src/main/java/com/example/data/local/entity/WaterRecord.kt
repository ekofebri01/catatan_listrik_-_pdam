package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabel pencatatan meteran air PDAM per periode bulanan.
 * Menyimpan stand meter awal & akhir, pemakaian dalam m³, rincian biaya tetap,
 * estimasi tagihan otomatis, serta nominal bayar aktual & status pelunasan.
 *
 * Catatan: Nama field dijaga persis sama agar kompatibel penuh dengan file
 * cadangan VoltHydro_Backup.json dan skema Room v3.
 */
@Entity(tableName = "water_records")
data class WaterRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val periodMonth: Int, // 1..12
    val periodYear: Int,  // contoh: 2026
    val readingDateEpochMillis: Long = System.currentTimeMillis(),
    val previousMeterReading: Double,
    val currentMeterReading: Double,
    val usageM3: Double,
    val baseFee: Double = 15000.0,
    val ratePerM3: Double = 3200.0,
    val adminFee: Double = 2500.0,
    val maintenanceFee: Double = 3000.0,
    val estimatedBillAmount: Double,
    val actualPaidAmount: Double = 0.0,
    val isPaid: Boolean = false,
    val paidDateEpochMillis: Long? = null,
    val meterNumber: String = "",
    val pdamRegionName: String = "PDAM Tirta",
    val customerName: String = "",
    val notes: String = ""
) {
    /** Selisih pemakaian air aman (tidak negatif) dari stand awal ke akhir. */
    fun calculatedUsageM3(): Double = (currentMeterReading - previousMeterReading).coerceAtLeast(0.0)

    /** Nominal tagihan efektif: memakai nominal bayar aktual jika sudah lunas. */
    fun effectiveBillAmount(): Double =
        if (isPaid && actualPaidAmount > 0.0) actualPaidAmount else estimatedBillAmount
}
