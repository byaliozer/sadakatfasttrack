package com.example.data.local

import com.example.data.model.FastTrackPass
import com.example.data.model.GateScanLog
import com.example.data.model.GateValidationResult
import com.example.data.model.LedgerStatus
import com.example.data.model.LedgerType
import com.example.data.model.LoyaltyLedger
import com.example.data.model.LoyaltyMember
import com.example.data.model.PassStatus
import com.example.data.model.PassType
import com.example.data.model.ServiceType
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class PlazaRepository(private val dao: PlazaDao) {

    val currentMember: Flow<LoyaltyMember?> = dao.getFirstMember()
    val allLedgerEntries: Flow<List<LoyaltyLedger>> = dao.getAllLedgerEntries()
    val allPasses: Flow<List<FastTrackPass>> = dao.getAllPasses()
    val activePasses: Flow<List<FastTrackPass>> = dao.getActivePasses()
    val gateScanLogs: Flow<List<GateScanLog>> = dao.getAllGateLogs()

    suspend fun seedInitialDataIfEmpty() {
        // Seed default member if not present
        val defaultEmail = "ali.ozer@plazaturizm.com"
        val member = LoyaltyMember(
            email = defaultEmail,
            name = "Ali Özer",
            phone = "+90 532 555 0199",
            companyName = "Plaza Teknoloji A.Ş.",
            pointsBalance = 4850,
            tierLevel = "VIP Gold",
            isCorporateApproved = true,
            kvkkAccepted = true
        )
        dao.insertMember(member)

        // Seed initial ledger entries
        val initialLedgers = listOf(
            LoyaltyLedger(
                userEmail = defaultEmail,
                type = LedgerType.EARN,
                serviceType = ServiceType.FLIGHT,
                pointsAmount = 2500,
                transactionAmountTl = 25000.0,
                description = "İstanbul - Londra THY Bilet Alımı",
                referenceCode = "PNR-TK8821",
                status = LedgerStatus.CONFIRMED,
                timestamp = System.currentTimeMillis() - (5 * 24 * 60 * 60 * 1000L)
            ),
            LoyaltyLedger(
                userEmail = defaultEmail,
                type = LedgerType.EARN,
                serviceType = ServiceType.HOTEL,
                pointsAmount = 3000,
                transactionAmountTl = 20000.0,
                description = "Hilton London Konaklaması (1.5x Çarpan)",
                referenceCode = "HTL-99420",
                status = LedgerStatus.CONFIRMED,
                timestamp = System.currentTimeMillis() - (3 * 24 * 60 * 60 * 1000L)
            ),
            LoyaltyLedger(
                userEmail = defaultEmail,
                type = LedgerType.REDEEM,
                serviceType = ServiceType.FAST_TRACK_PURCHASE,
                pointsAmount = -1500,
                transactionAmountTl = 0.0,
                description = "Plaza Fast Track Geçiş Hakkı Dönüştürme",
                referenceCode = "FT-2026-1001",
                status = LedgerStatus.CONFIRMED,
                timestamp = System.currentTimeMillis() - (1 * 24 * 60 * 60 * 1000L)
            ),
            LoyaltyLedger(
                userEmail = defaultEmail,
                type = LedgerType.EARN,
                serviceType = ServiceType.CAR_RENTAL,
                pointsAmount = 850,
                transactionAmountTl = 7083.0,
                description = "Avis Sabiha Gökçen Araç Kiralama",
                referenceCode = "CAR-7712",
                status = LedgerStatus.CONFIRMED,
                timestamp = System.currentTimeMillis() - (12 * 60 * 60 * 1000L)
            )
        )

        for (ledger in initialLedgers) {
            dao.insertLedger(ledger)
        }

        // Seed initial active Fast Track Pass
        val passId1 = "FT-2026-1001"
        val pass1 = FastTrackPass(
            id = passId1,
            userEmail = defaultEmail,
            qrToken = "PLAZA_JWT_HMAC_PASS_${UUID.randomUUID().toString().take(8).uppercase()}",
            passType = PassType.SINGLE_USE,
            totalUses = 2,
            remainingUses = 2,
            airportCode = "IST / SAW",
            validUntil = System.currentTimeMillis() + (180L * 24 * 60 * 60 * 1000L),
            status = PassStatus.ACTIVE,
            purchasedWithPoints = true,
            pointsCost = 1500
        )
        dao.insertPass(pass1)
    }

    suspend fun buyFastTrackPassWithPoints(
        userEmail: String,
        passType: PassType,
        pointsCost: Int,
        totalUses: Int,
        title: String
    ): Result<FastTrackPass> {
        val passId = "FT-2026-${(1000..9999).random()}"
        val token = "PLAZA_JWT_HMAC_${UUID.randomUUID().toString().take(12).uppercase()}"

        // Create pass
        val pass = FastTrackPass(
            id = passId,
            userEmail = userEmail,
            qrToken = token,
            passType = passType,
            totalUses = totalUses,
            remainingUses = totalUses,
            airportCode = "IST / SAW (Tüm Hatlar)",
            validUntil = System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000L),
            status = PassStatus.ACTIVE,
            purchasedWithPoints = true,
            pointsCost = pointsCost
        )

        // Deduct points from balance
        dao.updateMemberPoints(userEmail, -pointsCost)

        // Log transaction
        val ledger = LoyaltyLedger(
            userEmail = userEmail,
            type = LedgerType.REDEEM,
            serviceType = ServiceType.FAST_TRACK_PURCHASE,
            pointsAmount = -pointsCost,
            transactionAmountTl = 0.0,
            description = "Fast Track Alımı: $title",
            referenceCode = passId,
            status = LedgerStatus.CONFIRMED,
            timestamp = System.currentTimeMillis()
        )

        dao.insertPass(pass)
        dao.insertLedger(ledger)

        return Result.success(pass)
    }

    suspend fun addPendingPNRRequest(
        userEmail: String,
        pnrCode: String,
        serviceType: ServiceType,
        amountTl: Double,
        calculatedPoints: Int,
        description: String
    ) {
        val ledger = LoyaltyLedger(
            userEmail = userEmail,
            type = LedgerType.EARN,
            serviceType = serviceType,
            pointsAmount = calculatedPoints,
            transactionAmountTl = amountTl,
            description = "$description (Eşleştirme Bekliyor)",
            referenceCode = pnrCode,
            status = LedgerStatus.PENDING,
            timestamp = System.currentTimeMillis()
        )
        dao.insertLedger(ledger)
    }

    suspend fun validateAndUsePassAtGate(
        qrCodeContent: String,
        airportCode: String = "SAW Sabiha Gökçen VIP Turnike #3",
        staffUser: String = "Görevli Ahmet K."
    ): GateScanLog {
        // Find pass by QR token or passId
        val pass = dao.getPassByQrToken(qrCodeContent) ?: dao.getPassById(qrCodeContent)

        if (pass == null) {
            val log = GateScanLog(
                passId = qrCodeContent.take(15),
                userEmail = "Bilinmeyen",
                airportCode = airportCode,
                gateName = "Kapı #1",
                staffUser = staffUser,
                validationResult = GateValidationResult.INVALID,
                resultMessage = "Sistemde kaydı bulunmayan geçersiz/sahte QR kod!",
                scannedAt = System.currentTimeMillis()
            )
            dao.insertScanLog(log)
            return log
        }

        val currentTime = System.currentTimeMillis()
        if (pass.status != PassStatus.ACTIVE || pass.remainingUses <= 0) {
            val log = GateScanLog(
                passId = pass.id,
                userEmail = pass.userEmail,
                airportCode = airportCode,
                gateName = "Kapı #1",
                staffUser = staffUser,
                validationResult = GateValidationResult.ALREADY_USED,
                resultMessage = "Bu Fast Track hakkı daha önce kullanılmış (Kalan hak: 0)!",
                scannedAt = System.currentTimeMillis()
            )
            dao.insertScanLog(log)
            return log
        }

        if (currentTime > pass.validUntil) {
            val log = GateScanLog(
                passId = pass.id,
                userEmail = pass.userEmail,
                airportCode = airportCode,
                gateName = "Kapı #1",
                staffUser = staffUser,
                validationResult = GateValidationResult.EXPIRED,
                resultMessage = "Fast Track hakkının kullanım süresi dolmuş!",
                scannedAt = System.currentTimeMillis()
            )
            dao.insertScanLog(log)
            return log
        }

        // Pass is valid! Deduct 1 usage
        val newRemaining = pass.remainingUses - 1
        val updatedPass = pass.copy(
            remainingUses = newRemaining,
            status = if (newRemaining <= 0 && pass.passType != PassType.ANNUAL_UNLIMITED) PassStatus.FULLY_USED else PassStatus.ACTIVE
        )
        dao.updatePass(updatedPass)

        val successLog = GateScanLog(
            passId = pass.id,
            userEmail = pass.userEmail,
            airportCode = airportCode,
            gateName = "Kapı #1 VIP Turnike",
            staffUser = staffUser,
            validationResult = GateValidationResult.VALID,
            resultMessage = "GEÇİŞ ONAYLANDI! Kalan Hak: ${if (pass.passType == PassType.ANNUAL_UNLIMITED) "Sınırsız" else newRemaining}",
            scannedAt = System.currentTimeMillis()
        )
        dao.insertScanLog(successLog)
        return successLog
    }
}
