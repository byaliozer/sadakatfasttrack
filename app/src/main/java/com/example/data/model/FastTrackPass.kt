package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PassType {
    SINGLE_USE,    // Tek Kullanımlık
    MULTI_USE,     // Paket (örn. 5 Geçişlik)
    ANNUAL_UNLIMITED // 1 Yıl Sınırsız
}

enum class PassStatus {
    ACTIVE,        // Kullanıma Açık
    FULLY_USED,    // Bütün haklar kullanıldı
    EXPIRED,       // Süresi Doldu
    CANCELLED      // İptal Edildi
}

@Entity(tableName = "fast_track_passes")
data class FastTrackPass(
    @PrimaryKey val id: String, // Pass IDörn. FT-2026-8942
    val userEmail: String,
    val qrToken: String, // HMAC/JWT imzalı token simülasyonu
    val passType: PassType,
    val totalUses: Int = 1,
    val remainingUses: Int = 1,
    val airportCode: String = "IST & SAW", // İstanbul & Sabiha Gökçen
    val validFrom: Long = System.currentTimeMillis(),
    val validUntil: Long = System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000), // 1 yıl geçerli
    val status: PassStatus = PassStatus.ACTIVE,
    val purchasedWithPoints: Boolean = true,
    val pointsCost: Int = 1500,
    val createdAt: Long = System.currentTimeMillis()
)
