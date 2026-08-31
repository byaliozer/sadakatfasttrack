package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PlazaDatabase
import com.example.data.local.PlazaRepository
import com.example.data.model.FastTrackPass
import com.example.data.model.GateScanLog
import com.example.data.model.LoyaltyLedger
import com.example.data.model.LoyaltyMember
import com.example.data.model.PassType
import com.example.data.model.ServiceType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class UiEvent {
    data class ShowToast(val message: String) : UiEvent()
    data class ScanSuccess(val scanLog: GateScanLog) : UiEvent()
}

data class DashboardUiState(
    val member: LoyaltyMember? = null,
    val totalPoints: Int = 0,
    val equivalentValueTl: Double = 0.0, // 100 pt = 5 TL (5% value)
    val activePassCount: Int = 0,
    val recentTransactions: List<LoyaltyLedger> = emptyList(),
    val activePassesList: List<FastTrackPass> = emptyList(),
    val isLoading: Boolean = false
)

class PlazaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = PlazaDatabase.getDatabase(application)
    private val repository = PlazaRepository(db.plazaDao())

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow: SharedFlow<UiEvent> = _eventFlow.asSharedFlow()

    private val _selectedPassForDetail = MutableStateFlow<FastTrackPass?>(null)
    val selectedPassForDetail: StateFlow<FastTrackPass?> = _selectedPassForDetail.asStateFlow()

    val memberState: StateFlow<LoyaltyMember?> = repository.currentMember
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allLedgerEntries: StateFlow<List<LoyaltyLedger>> = repository.allLedgerEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activePasses: StateFlow<List<FastTrackPass>> = repository.activePasses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allPasses: StateFlow<List<FastTrackPass>> = repository.allPasses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val gateScanLogs: StateFlow<List<GateScanLog>> = repository.gateScanLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val dashboardState: StateFlow<DashboardUiState> = combine(
        memberState,
        allLedgerEntries,
        activePasses
    ) { member, ledgers, passes ->
        val points = member?.pointsBalance ?: 0
        val tlVal = (points / 100.0) * 5.0 // 100 pt = 5 TL
        DashboardUiState(
            member = member,
            totalPoints = points,
            equivalentValueTl = tlVal,
            activePassCount = passes.size,
            recentTransactions = ledgers.take(5),
            activePassesList = passes
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    fun selectPassForDetail(pass: FastTrackPass?) {
        _selectedPassForDetail.value = pass
    }

    fun buyFastTrackWithPoints(
        passType: PassType,
        pointsCost: Int,
        totalUses: Int,
        title: String
    ) {
        viewModelScope.launch {
            val member = memberState.value
            if (member == null) return@launch

            if (member.pointsBalance < pointsCost) {
                _eventFlow.emit(UiEvent.ShowToast("Yetersiz Plaza Puan Bakiye! (Gerekli: $pointsCost Puan)"))
                return@launch
            }

            repository.buyFastTrackPassWithPoints(
                userEmail = member.email,
                passType = passType,
                pointsCost = pointsCost,
                totalUses = totalUses,
                title = title
            )

            _eventFlow.emit(UiEvent.ShowToast("Tebrikler! $title başarıyla hesabınıza tanımlandı 🎉"))
        }
    }

    fun addPendingPNRRequest(
        pnrCode: String,
        serviceType: ServiceType,
        amountTl: Double,
        description: String
    ) {
        viewModelScope.launch {
            val member = memberState.value ?: return@launch
            if (pnrCode.isBlank() || amountTl <= 0.0) {
                _eventFlow.emit(UiEvent.ShowToast("Lütfen geçerli PNR kodu ve tutar giriniz."))
                return@launch
            }

            // Points formula calculation:
            // Flight: 100 TL = 1 pt (x1)
            // Hotel: 100 TL = 1.5 pt (x1.5)
            // Car: 100 TL = 1.2 pt (x1.2)
            val multiplier = when (serviceType) {
                ServiceType.FLIGHT -> 1.0
                ServiceType.HOTEL -> 1.5
                ServiceType.CAR_RENTAL -> 1.2
                ServiceType.PROMOTION_CAMPAIGN -> 2.0
                ServiceType.FAST_TRACK_PURCHASE -> 1.0
            }

            val calculatedPoints = ((amountTl / 100.0) * multiplier).toInt()

            repository.addPendingPNRRequest(
                userEmail = member.email,
                pnrCode = pnrCode.uppercase(),
                serviceType = serviceType,
                amountTl = amountTl,
                calculatedPoints = calculatedPoints,
                description = description
            )

            _eventFlow.emit(UiEvent.ShowToast("İşlem kaydı oluşturuldu. +$calculatedPoints Puan onay bekliyor ⏳"))
        }
    }

    fun scanGatePass(qrContent: String) {
        viewModelScope.launch {
            if (qrContent.isBlank()) {
                _eventFlow.emit(UiEvent.ShowToast("Lütfen bir QR Kod okutun"))
                return@launch
            }

            val log = repository.validateAndUsePassAtGate(qrContent)
            _eventFlow.emit(UiEvent.ScanSuccess(log))
        }
    }
}
