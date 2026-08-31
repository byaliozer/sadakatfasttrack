package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class LedgerType {
    EARN,          // Puan kazanımı
    REDEEM,        // Puan harcama
    CLAWBACK,      // İade/iptal durumunda geri alım
    EXPIRE         // Süresi dolma
}

enum class ServiceType {
    FLIGHT,               // Uçak bileti (x1)
    HOTEL,                // Otel konaklama (x1.5)
    CAR_RENTAL,           // Araç kiralama (x1.2)
    PROMOTION_CAMPAIGN,   // Kampanya çarpanı (x2)
    FAST_TRACK_PURCHASE   // Fast Track hak satın alımı
}

enum class LedgerStatus {
    CONFIRMED,  // Onaylandı
    PENDING,    // Beklemede (Uçuş/Konaklama öncesi)
    REJECTED    // Reddedildi
}

@Entity(tableName = "loyalty_ledger")
data class LoyaltyLedger(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val type: LedgerType,
    val serviceType: ServiceType,
    val pointsAmount: Int,
    val transactionAmountTl: Double = 0.0,
    val description: String,
    val referenceCode: String = "", // PNR / Otel Rezervasyon Kodu
    val status: LedgerStatus = LedgerStatus.CONFIRMED,
    val timestamp: Long = System.currentTimeMillis()
)
