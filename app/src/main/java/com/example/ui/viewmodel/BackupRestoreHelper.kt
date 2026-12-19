package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.widget.Toast
import com.example.data.repository.UtilityRepository
import com.example.data.local.entity.*
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BackupRestoreHelper(private val repository: UtilityRepository) {

    suspend fun exportData(context: Context, uri: Uri) {
        withContext(Dispatchers.IO) {
            try {
                val elRecords = repository.allElectricityRecords.first()
                val wtRecords = repository.allWaterRecords.first()
                val utilityRecords = repository.allUtilityRecords.first()
                val presets = repository.allPresets.first()
                val config = repository.config.first()
                val profiles = repository.allProfiles.first()

                val backupObj = JsonObject()
                val gson = Gson()
                
                backupObj.add("electricityRecords", gson.toJsonTree(elRecords))
                backupObj.add("waterRecords", gson.toJsonTree(wtRecords))
                backupObj.add("utilityRecords", gson.toJsonTree(utilityRecords))
                backupObj.add("presets", gson.toJsonTree(presets))
                backupObj.add("config", gson.toJsonTree(config))
                backupObj.add("profiles", gson.toJsonTree(profiles))
                
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(backupObj.toString().toByteArray())
                }
                
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Backup berhasil disimpan!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Gagal menyimpan backup", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    suspend fun importData(context: Context, uri: Uri) {
        withContext(Dispatchers.IO) {
            try {
                var jsonString = ""
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    jsonString = inputStream.bufferedReader().use { it.readText() }
                }
                if (jsonString.isBlank()) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "File backup kosong", Toast.LENGTH_SHORT).show()
                    }
                    return@withContext
                }

                val gson = com.google.gson.GsonBuilder()
                    .registerTypeAdapter(String::class.java, com.google.gson.JsonDeserializer<String> { json, _, _ ->
                        if (json == null || json.isJsonNull || !json.isJsonPrimitive) "" else json.asString
                    })
                    .create()
                val backupObj = gson.fromJson(jsonString, JsonObject::class.java)

                if (backupObj != null) {
                    if (backupObj.has("electricityRecords") && backupObj.get("electricityRecords").isJsonArray) {
                        val arr = backupObj.getAsJsonArray("electricityRecords")
                        arr.forEach { el ->
                            if (el.isJsonObject) {
                                val obj = el.asJsonObject
                                val id = if (obj.has("id")) obj.get("id").asLong else 0L
                                val dateEpochMillis = if (obj.has("dateEpochMillis")) obj.get("dateEpochMillis").asLong else System.currentTimeMillis()
                                val nominal = if (obj.has("nominal")) obj.get("nominal").asDouble else 0.0
                                val kwhReceived = if (obj.has("kwhReceived")) obj.get("kwhReceived").asDouble else 0.0
                                val tokenNumber = if (obj.has("tokenNumber") && !obj.get("tokenNumber").isJsonNull) obj.get("tokenNumber").asString else ""
                                val meterNumber = if (obj.has("meterNumber") && !obj.get("meterNumber").isJsonNull) obj.get("meterNumber").asString else ""
                                val customerName = if (obj.has("customerName") && !obj.get("customerName").isJsonNull) obj.get("customerName").asString else ""
                                val tariffType = if (obj.has("tariffType") && !obj.get("tariffType").isJsonNull) obj.get("tariffType").asString else "R-1/1300 VA"
                                val adminFee = if (obj.has("adminFee")) obj.get("adminFee").asDouble else 2500.0
                                val ppjAmount = if (obj.has("ppjAmount")) obj.get("ppjAmount").asDouble else 0.0
                                val isAppliedToMeter = if (obj.has("isAppliedToMeter")) obj.get("isAppliedToMeter").asBoolean else true
                                val notes = if (obj.has("notes") && !obj.get("notes").isJsonNull) obj.get("notes").asString else ""
                                val merchant = if (obj.has("merchant") && !obj.get("merchant").isJsonNull) obj.get("merchant").asString else "PLN Mobile"

                                repository.insertElectricityRecord(
                                    ElectricityRecord(
                                        id = id,
                                        dateEpochMillis = dateEpochMillis,
                                        nominal = nominal,
                                        kwhReceived = kwhReceived,
                                        tokenNumber = tokenNumber,
                                        meterNumber = meterNumber,
                                        customerName = customerName,
                                        tariffType = tariffType,
                                        adminFee = adminFee,
                                        ppjAmount = ppjAmount,
                                        isAppliedToMeter = isAppliedToMeter,
                                        notes = notes,
                                        merchant = merchant
                                    )
                                )
                            }
                        }
                    }
                    
                    if (backupObj.has("waterRecords") && backupObj.get("waterRecords").isJsonArray) {
                        val arr = backupObj.getAsJsonArray("waterRecords")
                        arr.forEach { el ->
                            if (el.isJsonObject) {
                                val obj = el.asJsonObject
                                val id = if (obj.has("id")) obj.get("id").asLong else 0L
                                val periodMonth = if (obj.has("periodMonth")) obj.get("periodMonth").asInt else 1
                                val periodYear = if (obj.has("periodYear")) obj.get("periodYear").asInt else 2026
                                val readingDateEpochMillis = if (obj.has("readingDateEpochMillis")) obj.get("readingDateEpochMillis").asLong else System.currentTimeMillis()
                                val previousMeterReading = if (obj.has("previousMeterReading")) obj.get("previousMeterReading").asDouble else 0.0
                                val currentMeterReading = if (obj.has("currentMeterReading")) obj.get("currentMeterReading").asDouble else 0.0
                                val usageM3 = if (obj.has("usageM3")) obj.get("usageM3").asDouble else 0.0
                                val baseFee = if (obj.has("baseFee")) obj.get("baseFee").asDouble else 15000.0
                                val ratePerM3 = if (obj.has("ratePerM3")) obj.get("ratePerM3").asDouble else 3200.0
                                val adminFee = if (obj.has("adminFee")) obj.get("adminFee").asDouble else 2500.0
                                val maintenanceFee = if (obj.has("maintenanceFee")) obj.get("maintenanceFee").asDouble else 3000.0
                                val estimatedBillAmount = if (obj.has("estimatedBillAmount")) obj.get("estimatedBillAmount").asDouble else 0.0
                                val actualPaidAmount = if (obj.has("actualPaidAmount")) obj.get("actualPaidAmount").asDouble else 0.0
                                val isPaid = if (obj.has("isPaid")) obj.get("isPaid").asBoolean else false
                                val paidDateEpochMillis = if (obj.has("paidDateEpochMillis") && !obj.get("paidDateEpochMillis").isJsonNull) obj.get("paidDateEpochMillis").asLong else null
                                val meterNumber = if (obj.has("meterNumber") && !obj.get("meterNumber").isJsonNull) obj.get("meterNumber").asString else ""
                                val pdamRegionName = if (obj.has("pdamRegionName") && !obj.get("pdamRegionName").isJsonNull) obj.get("pdamRegionName").asString else "PDAM Tirta"
                                val customerName = if (obj.has("customerName") && !obj.get("customerName").isJsonNull) obj.get("customerName").asString else ""
                                val notes = if (obj.has("notes") && !obj.get("notes").isJsonNull) obj.get("notes").asString else ""

                                repository.insertWaterRecord(
                                    WaterRecord(
                                        id = id,
                                        periodMonth = periodMonth,
                                        periodYear = periodYear,
                                        readingDateEpochMillis = readingDateEpochMillis,
                                        previousMeterReading = previousMeterReading,
                                        currentMeterReading = currentMeterReading,
                                        usageM3 = usageM3,
                                        baseFee = baseFee,
                                        ratePerM3 = ratePerM3,
                                        adminFee = adminFee,
                                        maintenanceFee = maintenanceFee,
                                        estimatedBillAmount = estimatedBillAmount,
                                        actualPaidAmount = actualPaidAmount,
                                        isPaid = isPaid,
                                        paidDateEpochMillis = paidDateEpochMillis,
                                        meterNumber = meterNumber,
                                        pdamRegionName = pdamRegionName,
                                        customerName = customerName,
                                        notes = notes
                                    )
                                )
                            }
                        }
                    }

                    if (backupObj.has("utilityRecords") && backupObj.get("utilityRecords").isJsonArray) {
                        val utilityRecords = gson.fromJson(backupObj.getAsJsonArray("utilityRecords"), Array<UtilityRecord>::class.java).toList()
                        utilityRecords.forEach { repository.insertUtilityRecord(it) }
                    }
                    
                    if (backupObj.has("presets") && backupObj.get("presets").isJsonArray) {
                        val arr = backupObj.getAsJsonArray("presets")
                        arr.forEach { el ->
                            if (el.isJsonObject) {
                                val obj = el.asJsonObject
                                val id = if (obj.has("id")) obj.get("id").asLong else 0L
                                val nominal = if (obj.has("nominal")) obj.get("nominal").asDouble else 0.0
                                val kwhReceived = if (obj.has("kwhReceived")) obj.get("kwhReceived").asDouble else 0.0
                                val adminFee = if (obj.has("adminFee")) obj.get("adminFee").asDouble else 2500.0
                                val ppjTaxPercent = if (obj.has("ppjTaxPercent")) obj.get("ppjTaxPercent").asDouble else 3.0
                                val label = if (obj.has("label") && !obj.get("label").isJsonNull) obj.get("label").asString else ""
                                val orderIndex = if (obj.has("orderIndex")) obj.get("orderIndex").asInt else 0
                                val tariffCategory = if (obj.has("tariffCategory") && !obj.get("tariffCategory").isJsonNull) obj.get("tariffCategory").asString else "SEMUA"

                                repository.insertPreset(
                                    ElectricityPreset(
                                        id = id,
                                        nominal = nominal,
                                        kwhReceived = kwhReceived,
                                        adminFee = adminFee,
                                        ppjTaxPercent = ppjTaxPercent,
                                        label = label,
                                        orderIndex = orderIndex,
                                        tariffCategory = tariffCategory
                                    )
                                )
                            }
                        }
                    }
                    
                    if (backupObj.has("config") && backupObj.get("config").isJsonObject) {
                        val obj = backupObj.getAsJsonObject("config")
                        val id = if (obj.has("id")) obj.get("id").asInt else 1
                        val defaultCustomerName = if (obj.has("defaultCustomerName") && !obj.get("defaultCustomerName").isJsonNull) obj.get("defaultCustomerName").asString else "Rumah Utama"
                        val defaultPlnMeterNumber = if (obj.has("defaultPlnMeterNumber") && !obj.get("defaultPlnMeterNumber").isJsonNull) obj.get("defaultPlnMeterNumber").asString else "542109876543"
                        val defaultPlnTariff = if (obj.has("defaultPlnTariff") && !obj.get("defaultPlnTariff").isJsonNull) obj.get("defaultPlnTariff").asString else "R-1/1300 VA"
                        val plnRatePerKwh = if (obj.has("plnRatePerKwh")) obj.get("plnRatePerKwh").asDouble else 1444.70
                        val defaultPdamMeterNumber = if (obj.has("defaultPdamMeterNumber") && !obj.get("defaultPdamMeterNumber").isJsonNull) obj.get("defaultPdamMeterNumber").asString else "081298412"
                        val defaultPdamName = if (obj.has("defaultPdamName") && !obj.get("defaultPdamName").isJsonNull) obj.get("defaultPdamName").asString else "PDAM Surya Sembada"
                        val defaultWaterBaseFee = if (obj.has("defaultWaterBaseFee")) obj.get("defaultWaterBaseFee").asDouble else 15000.0
                        val defaultWaterRatePerM3 = if (obj.has("defaultWaterRatePerM3")) obj.get("defaultWaterRatePerM3").asDouble else 3200.0
                        val defaultWaterAdminFee = if (obj.has("defaultWaterAdminFee")) obj.get("defaultWaterAdminFee").asDouble else 2500.0
                        val defaultWaterMaintenanceFee = if (obj.has("defaultWaterMaintenanceFee")) obj.get("defaultWaterMaintenanceFee").asDouble else 3000.0
                        val waterTariffTier1LimitM3 = if (obj.has("waterTariffTier1LimitM3")) obj.get("waterTariffTier1LimitM3").asDouble else 10.0
                        val waterTariffTier1Rate = if (obj.has("waterTariffTier1Rate")) obj.get("waterTariffTier1Rate").asDouble else 2400.0
                        val waterTariffTier2LimitM3 = if (obj.has("waterTariffTier2LimitM3")) obj.get("waterTariffTier2LimitM3").asDouble else 20.0
                        val waterTariffTier2Rate = if (obj.has("waterTariffTier2Rate")) obj.get("waterTariffTier2Rate").asDouble else 3600.0
                        val waterTariffTier3Rate = if (obj.has("waterTariffTier3Rate")) obj.get("waterTariffTier3Rate").asDouble else 5200.0
                        val isTierPricingEnabled = if (obj.has("isTierPricingEnabled")) obj.get("isTierPricingEnabled").asBoolean else true
                        val isAutoSyncEnabled = if (obj.has("isAutoSyncEnabled")) obj.get("isAutoSyncEnabled").asBoolean else true

                        repository.saveConfig(
                            UtilityConfig(
                                id = id,
                                defaultCustomerName = defaultCustomerName,
                                defaultPlnMeterNumber = defaultPlnMeterNumber,
                                defaultPlnTariff = defaultPlnTariff,
                                plnRatePerKwh = plnRatePerKwh,
                                defaultPdamMeterNumber = defaultPdamMeterNumber,
                                defaultPdamName = defaultPdamName,
                                defaultWaterBaseFee = defaultWaterBaseFee,
                                defaultWaterRatePerM3 = defaultWaterRatePerM3,
                                defaultWaterAdminFee = defaultWaterAdminFee,
                                defaultWaterMaintenanceFee = defaultWaterMaintenanceFee,
                                waterTariffTier1LimitM3 = waterTariffTier1LimitM3,
                                waterTariffTier1Rate = waterTariffTier1Rate,
                                waterTariffTier2LimitM3 = waterTariffTier2LimitM3,
                                waterTariffTier2Rate = waterTariffTier2Rate,
                                waterTariffTier3Rate = waterTariffTier3Rate,
                                isTierPricingEnabled = isTierPricingEnabled,
                                isAutoSyncEnabled = isAutoSyncEnabled
                            )
                        )
                    }
                    
                    if (backupObj.has("profiles") && backupObj.get("profiles").isJsonArray) {
                        val arr = backupObj.getAsJsonArray("profiles")
                        arr.forEach { el ->
                            if (el.isJsonObject) {
                                val obj = el.asJsonObject
                                val id = if (obj.has("id")) obj.get("id").asLong else 0L
                                val name = if (obj.has("name") && !obj.get("name").isJsonNull) obj.get("name").asString else "Lokasi"
                                val plnMeterNumber = if (obj.has("plnMeterNumber") && !obj.get("plnMeterNumber").isJsonNull) obj.get("plnMeterNumber").asString else ""
                                val plnTariffType = if (obj.has("plnTariffType") && !obj.get("plnTariffType").isJsonNull) obj.get("plnTariffType").asString else "R-1/1300 VA"
                                val customRatePerKwh = if (obj.has("customRatePerKwh")) obj.get("customRatePerKwh").asDouble else 0.0
                                val pdamMeterNumber = if (obj.has("pdamMeterNumber") && !obj.get("pdamMeterNumber").isJsonNull) obj.get("pdamMeterNumber").asString else ""
                                val pdamName = if (obj.has("pdamName") && !obj.get("pdamName").isJsonNull) obj.get("pdamName").asString else "PDAM"
                                val isDefault = if (obj.has("isDefault")) obj.get("isDefault").asBoolean else false

                                repository.insertProfile(
                                    CustomerProfile(
                                        id = id,
                                        name = name,
                                        plnMeterNumber = plnMeterNumber,
                                        plnTariffType = plnTariffType,
                                        customRatePerKwh = customRatePerKwh,
                                        pdamMeterNumber = pdamMeterNumber,
                                        pdamName = pdamName,
                                        isDefault = isDefault
                                    )
                                )
                            }
                        }
                    }
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Data backup berhasil dipulihkan ke aplikasi!", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Gagal memulihkan data: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    suspend fun exportAutoBackup(context: Context) {
        withContext(Dispatchers.IO) {
            try {
                val elRecords = repository.allElectricityRecords.first()
                val wtRecords = repository.allWaterRecords.first()
                val utilityRecords = repository.allUtilityRecords.first()
                val presets = repository.allPresets.first()
                val config = repository.config.first()
                val profiles = repository.allProfiles.first()

                val backupObj = JsonObject()
                val gson = Gson()
                
                backupObj.add("electricityRecords", gson.toJsonTree(elRecords))
                backupObj.add("waterRecords", gson.toJsonTree(wtRecords))
                backupObj.add("utilityRecords", gson.toJsonTree(utilityRecords))
                backupObj.add("presets", gson.toJsonTree(presets))
                backupObj.add("config", gson.toJsonTree(config))
                backupObj.add("profiles", gson.toJsonTree(profiles))

                val file = java.io.File(context.filesDir, "volthydro_autobackup.json")
                file.writeText(backupObj.toString())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun restoreAutoBackup(context: Context): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val file = java.io.File(context.filesDir, "volthydro_autobackup.json")
                if (!file.exists()) return@withContext false

                val jsonString = file.readText()
                if (jsonString.isBlank()) return@withContext false

                val gson = Gson()
                val backupObj = gson.fromJson(jsonString, JsonObject::class.java)

                if (backupObj.has("electricityRecords")) {
                    val elRecords = gson.fromJson(backupObj.getAsJsonArray("electricityRecords"), Array<ElectricityRecord>::class.java).toList()
                    elRecords.forEach { repository.insertElectricityRecord(it) }
                }
                if (backupObj.has("waterRecords")) {
                    val wtRecords = gson.fromJson(backupObj.getAsJsonArray("waterRecords"), Array<WaterRecord>::class.java).toList()
                    wtRecords.forEach { repository.insertWaterRecord(it) }
                }
                if (backupObj.has("utilityRecords")) {
                    val utilityRecords = gson.fromJson(backupObj.getAsJsonArray("utilityRecords"), Array<UtilityRecord>::class.java).toList()
                    utilityRecords.forEach { repository.insertUtilityRecord(it) }
                }
                if (backupObj.has("presets")) {
                    val presets = gson.fromJson(backupObj.getAsJsonArray("presets"), Array<ElectricityPreset>::class.java).toList()
                    presets.forEach { repository.insertPreset(it) }
                }
                if (backupObj.has("config")) {
                    val config = gson.fromJson(backupObj.getAsJsonObject("config"), UtilityConfig::class.java)
                    if (config != null) repository.saveConfig(config)
                }
                if (backupObj.has("profiles")) {
                    val profiles = gson.fromJson(backupObj.getAsJsonArray("profiles"), Array<CustomerProfile>::class.java).toList()
                    profiles.forEach { repository.insertProfile(it) }
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }
}
