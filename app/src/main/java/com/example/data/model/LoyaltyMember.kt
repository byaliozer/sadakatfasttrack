package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "loyalty_members")
data class LoyaltyMember(
    @PrimaryKey val email: String,
    val name: String,
    val phone: String,
    val companyName: String,
    val pointsBalance: Int = 0,
    val tierLevel: String = "VIP Silver", // VIP Silver, VIP Gold, Platinum
    val isCorporateApproved: Boolean = true,
    val kvkkAccepted: Boolean = true
)
