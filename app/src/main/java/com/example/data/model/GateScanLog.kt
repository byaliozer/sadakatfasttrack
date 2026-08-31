package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class GateValidationResult {
    VALID,          // ✅ GEÇERLİ
    ALREADY_USED,   // ⚠️ KULLANILMIŞ
    EXPIRED,        // ❌ SÜRESİ DOLMUŞ
    INVALID         // ⛔ GEÇERSİZ / SAHTE QR
}

@Entity(tableName = "gate_scan_logs")
data class GateScanLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val passId: String,
    val userEmail: String,
    val airportCode: String,
    val gateName: String,
    val staffUser: String = "Sabiha Gökçen Kapı Görevlisi #12",
    val validationResult: GateValidationResult,
    val resultMessage: String,
    val scannedAt: Long = System.currentTimeMillis()
)
