package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.FastTrackPass
import com.example.data.model.GateScanLog
import com.example.data.model.LoyaltyLedger
import com.example.data.model.LoyaltyMember
import kotlinx.coroutines.flow.Flow

@Dao
interface PlazaDao {
    // Member operations
    @Query("SELECT * FROM loyalty_members WHERE email = :email")
    fun getMember(email: String): Flow<LoyaltyMember?>

    @Query("SELECT * FROM loyalty_members LIMIT 1")
    fun getFirstMember(): Flow<LoyaltyMember?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: LoyaltyMember)

    @Update
    suspend fun updateMember(member: LoyaltyMember)

    @Query("UPDATE loyalty_members SET pointsBalance = pointsBalance + :delta WHERE email = :email")
    suspend fun updateMemberPoints(email: String, delta: Int)

    // Ledger operations
    @Query("SELECT * FROM loyalty_ledger ORDER BY timestamp DESC")
    fun getAllLedgerEntries(): Flow<List<LoyaltyLedger>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedger(ledger: LoyaltyLedger)

    @Query("SELECT * FROM loyalty_ledger WHERE status = 'PENDING'")
    fun getPendingLedgerEntries(): Flow<List<LoyaltyLedger>>

    @Query("UPDATE loyalty_ledger SET status = :status WHERE id = :id")
    suspend fun updateLedgerStatus(id: Long, status: String)

    // Fast Track Passes operations
    @Query("SELECT * FROM fast_track_passes ORDER BY createdAt DESC")
    fun getAllPasses(): Flow<List<FastTrackPass>>

    @Query("SELECT * FROM fast_track_passes WHERE status = 'ACTIVE' ORDER BY createdAt DESC")
    fun getActivePasses(): Flow<List<FastTrackPass>>

    @Query("SELECT * FROM fast_track_passes WHERE id = :passId LIMIT 1")
    suspend fun getPassById(passId: String): FastTrackPass?

    @Query("SELECT * FROM fast_track_passes WHERE qrToken = :qrToken LIMIT 1")
    suspend fun getPassByQrToken(qrToken: String): FastTrackPass?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPass(pass: FastTrackPass)

    @Update
    suspend fun updatePass(pass: FastTrackPass)

    // Gate Scan Logs operations
    @Query("SELECT * FROM gate_scan_logs ORDER BY scannedAt DESC")
    fun getAllGateLogs(): Flow<List<GateScanLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScanLog(log: GateScanLog)
}
