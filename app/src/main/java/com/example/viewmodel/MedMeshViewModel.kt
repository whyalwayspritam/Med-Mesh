package com.example.viewmodel

import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.HybridAiRepository
import com.example.data.AdminRepository
import com.example.data.MedMeshSeedData
import com.example.data.MedicineRepository
import com.example.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File

private const val TAG = "MedMeshViewModel"

enum class ScannerSubTab { MEDICINE_XRAY, LAB_TRANSLATOR }
enum class ElderSheetType { NONE, STRIP_READER, PILL_SCHEDULE, CAREGIVER_SYNC, SOS_CALL }
enum class ChemistSubTab { LIVE_PINGS, DEAD_STOCK, BIDS_FORECAST, COMPLIANCE_LEDGER }

sealed interface AiLoadState<out T> {
    data object Idle : AiLoadState<Nothing>
    data object Loading : AiLoadState<Nothing>
    data class Success<T>(val data: T) : AiLoadState<T>
    data class Error(val message: String) : AiLoadState<Nothing>
}

data class MedMeshUiState(
    val activeRole: AppRole = AppRole.PATIENT,
    val patientTab: PatientTab = PatientTab.COMMAND,
    val selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    val showApiDrawer: Boolean = false,
    val snackbarMessage: String? = null,

    // Auth & Admin Governance
    val currentUserProfile: UserProfile? = null,
    val isAdmin: Boolean = false,
    val sessionVerified: Boolean = false,
    val isSyncingSession: Boolean = true,
    val authFailureMessage: String? = null,
    val appConfig: AppConfig = AppConfig(),
    val allUsers: List<UserProfile> = emptyList(),
    val adminReferences: List<AdminReference> = emptyList(),
    val isAdminActionBusy: Boolean = false,

    // Active regimen
    val activePatientPills: List<String> = MedMeshSeedData.activePatientPills,
    val outbreakAlerts: List<OutbreakAlert> = MedMeshSeedData.outbreakAlerts,

    // Scanner & X-Ray
    val scannerSubTab: ScannerSubTab = ScannerSubTab.MEDICINE_XRAY,
    val medicineQueryInput: String = "",
    val selectedPhotoUri: Uri? = null,
    val monthlyTabsCount: Int = 30,
    val medicineState: AiLoadState<MedicineAnalysis> = AiLoadState.Success(MedMeshSeedData.presetMedicines.first()),
    val labInputText: String = MedMeshSeedData.sampleLabReportText,
    val labState: AiLoadState<LabReportAnalysis> = AiLoadState.Success(MedMeshSeedData.sampleLabAnalysis),

    // Voice Ask
    val showVoiceSheet: Boolean = false,
    val isRecordingVoice: Boolean = false,
    val voiceInputText: String = "",
    val voiceState: AiLoadState<VoiceQueryResult> = AiLoadState.Idle,

    // 5 km Mesh & Smart Cart & Reverse Bidding
    val sosBroadcastActive: Boolean = true,
    val sosMedicineQuery: String = "Human Actrapid Insulin + Telma 40",
    val only24x7Filter: Boolean = false,
    val onlyColdChainFilter: Boolean = false,
    val pharmacies: List<PharmacyNode> = MedMeshSeedData.pharmacyNodes,
    val selectedPharmacyId: String? = "ph_1",
    val smartCartSplit: SmartCartSplit = MedMeshSeedData.smartCartSplit,
    val reverseBids: List<ReverseBidOffer> = MedMeshSeedData.reverseBids,
    val showGstInvoiceDialog: Boolean = false,

    // Vault, Vitals & Ecosystem
    val cabinetItems: List<CabinetItem> = MedMeshSeedData.cabinetItems,
    val customMedicines: List<UserMedicineRecord> = emptyList(),
    val showAddMedicineDialog: Boolean = false,
    val addMedicinePrefillName: String = "",
    val addMedicinePrefillSalt: String = "",
    val vitals: List<VitalRecord> = MedMeshSeedData.initialVitals,
    val selectedHerb: String = "Ashwagandha",
    val showDoctorPrepSheet: Boolean = false,
    val showEmergencyCardSheet: Boolean = false,
    val showPharmacistChatSheet: Boolean = false,
    val showLabBookingSheet: Boolean = false,
    val showAbhaSyncSheet: Boolean = false,

    // Elder Care Mode
    val elderPillSlots: List<ElderPillSlot> = MedMeshSeedData.elderPillSchedule,
    val caregiverSync: CaregiverSyncState = MedMeshSeedData.initialCaregiverSync,
    val activeElderSheet: ElderSheetType = ElderSheetType.NONE,
    val elderStripScanResult: String = MedMeshSeedData.elderPillSchedule[0].instructionsByLang[AppLanguage.ENGLISH].orEmpty(),

    // Chemist Partner B2B Mode
    val chemistSubTab: ChemistSubTab = ChemistSubTab.LIVE_PINGS,
    val incomingPings: List<IncomingStockPing> = MedMeshSeedData.initialIncomingPings,
    val deadStockListings: List<DeadStockListing> = MedMeshSeedData.initialDeadStockListings,
    val seasonalForecasts: List<SeasonalForecast> = MedMeshSeedData.seasonalForecasts,
    val complianceLogs: List<ComplianceLogEntry> = MedMeshSeedData.initialComplianceLogs,
    val counterAiResult: String? = null,
    val isCounterAiLoading: Boolean = false,
    val khataCreditPendingRs: Int = 18450,
    val bidQuoteSubmitted: Boolean = false
)

class MedMeshViewModel(
    private val adminRepository: AdminRepository,
    private val medicineRepository: MedicineRepository,
    private val currentUserId: String,
    private val aiRepository: HybridAiRepository = HybridAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedMeshUiState())
    val uiState: StateFlow<MedMeshUiState> = _uiState.asStateFlow()
    val telemetry: StateFlow<ApiTelemetry> = aiRepository.telemetry

    private var userProfileJob: Job? = null
    private var appConfigJob: Job? = null
    private var adminUsersJob: Job? = null
    private var adminRefsJob: Job? = null
    private var userMedicinesJob: Job? = null

    private var syncSessionJob: Job? = null

    init {
        startCountdownTickers()
    }

    fun syncAuthenticatedSession(pendingIntent: PendingAuthIntent) {
        syncSessionJob?.cancel()
        syncSessionJob = viewModelScope.launch {
            _uiState.update { it.copy(isSyncingSession = true, authFailureMessage = null) }
            val result = withTimeoutOrNull(12_000L) {
                adminRepository.bootstrapAndSyncSignedInUser(pendingIntent)
            } ?: Result.failure(Exception("Cloud verification timed out."))
            result.fold(
                onSuccess = { profile ->
                    applyVerifiedSessionProfile(
                        profile = profile,
                        pendingIntent = pendingIntent,
                        cloudNotice = null
                    )
                },
                onFailure = { err ->
                    val isExplicitPolicyRejection =
                        err is SecurityException ||
                            err is IllegalArgumentException ||
                            err is IllegalStateException
                    val fallbackProfile = if (!isExplicitPolicyRejection) {
                        adminRepository.buildFallbackProfileFromAuth(pendingIntent)
                    } else null

                    if (fallbackProfile != null &&
                        (pendingIntent.mode != AuthLoginMode.ADMIN_LOGIN || fallbackProfile.role == "ADMIN")
                    ) {
                        Log.w(TAG, "Cloud profile sync fallback used: ${err.localizedMessage}", err)
                        applyVerifiedSessionProfile(
                            profile = fallbackProfile,
                            pendingIntent = pendingIntent,
                            cloudNotice = "Cloud sync limited (${err.localizedMessage ?: "offline/AppCheck"}). Signed in via Google."
                        )
                    } else {
                        _uiState.update {
                            it.copy(
                                sessionVerified = false,
                                isSyncingSession = false,
                                authFailureMessage = err.localizedMessage ?: "Authentication verification failed."
                            )
                        }
                    }
                }
            )
        }
    }

    private fun applyVerifiedSessionProfile(
        profile: UserProfile,
        pendingIntent: PendingAuthIntent,
        cloudNotice: String?
    ) {
        val adminAccess = profile.role == "ADMIN"
        val initialRole = when {
            pendingIntent.mode == AuthLoginMode.ADMIN_LOGIN && adminAccess -> AppRole.ADMIN
            pendingIntent.mode == AuthLoginMode.CREATE_USER -> when (pendingIntent.preferredAccountMode) {
                "ELDER_CARE" -> AppRole.ELDER_CARE
                "CHEMIST_B2B" -> AppRole.CHEMIST_B2B
                else -> AppRole.PATIENT
            }
            else -> when (profile.accountMode) {
                "ELDER_CARE" -> AppRole.ELDER_CARE
                "CHEMIST_B2B" -> AppRole.CHEMIST_B2B
                else -> if (adminAccess && pendingIntent.mode == AuthLoginMode.ADMIN_LOGIN) AppRole.ADMIN else AppRole.PATIENT
            }
        }
        _uiState.update {
            it.copy(
                currentUserProfile = profile,
                isAdmin = adminAccess,
                activeRole = initialRole,
                sessionVerified = true,
                isSyncingSession = false,
                authFailureMessage = null,
                snackbarMessage = cloudNotice ?: it.snackbarMessage
            )
        }
        startCoreObservers()
        syncAdminObservers(adminAccess)
    }

    private fun startCoreObservers() {
        if (userProfileJob == null) {
            userProfileJob = viewModelScope.launch {
                adminRepository.observeUserProfile(currentUserId)
                    .catch { e ->
                        if (e is CancellationException) throw e
                        Log.w(TAG, "Profile listener stopped: ${e.message}")
                    }
                    .collect { profile ->
                        if (profile != null) {
                            val nowAdmin = profile.role == "ADMIN"
                            _uiState.update { state ->
                                val nextRole = if (state.activeRole == AppRole.ADMIN && !nowAdmin) {
                                    AppRole.PATIENT
                                } else {
                                    state.activeRole
                                }
                                state.copy(
                                    currentUserProfile = profile,
                                    isAdmin = nowAdmin,
                                    activeRole = nextRole
                                )
                            }
                            syncAdminObservers(nowAdmin)
                        }
                    }
            }
        }
        if (appConfigJob == null) {
            appConfigJob = viewModelScope.launch {
                adminRepository.observeAppConfig()
                    .catch { e ->
                        if (e is CancellationException) throw e
                        Log.w(TAG, "AppConfig listener stopped: ${e.message}")
                    }
                    .collect { cfg ->
                        _uiState.update { state ->
                            val updatedAlerts = if (cfg.outbreakAlertText.isNotBlank() && state.outbreakAlerts.isNotEmpty()) {
                                val first = state.outbreakAlerts.first().copy(headline = cfg.outbreakAlertText)
                                listOf(first) + state.outbreakAlerts.drop(1)
                            } else {
                                state.outbreakAlerts
                            }
                            val fallbackRole = when {
                                state.activeRole == AppRole.ELDER_CARE && !cfg.enableElderCareMode -> AppRole.PATIENT
                                state.activeRole == AppRole.CHEMIST_B2B && !cfg.enableChemistB2BMode -> AppRole.PATIENT
                                else -> state.activeRole
                            }
                            state.copy(
                                appConfig = cfg,
                                outbreakAlerts = updatedAlerts,
                                activeRole = fallbackRole
                            )
                        }
                    }
            }
        }
        if (userMedicinesJob == null) {
            userMedicinesJob = viewModelScope.launch {
                medicineRepository.observeUserMedicines(currentUserId)
                    .catch { e ->
                        if (e is CancellationException) throw e
                        Log.w(TAG, "Medicines listener stopped: ${e.message}")
                    }
                    .collect { cloudMeds ->
                        _uiState.update { state ->
                            mergeCustomMedicinesIntoState(state, cloudMeds)
                        }
                    }
            }
        }
    }

    private fun syncAdminObservers(isAdmin: Boolean) {
        if (isAdmin) {
            if (adminUsersJob == null) {
                adminUsersJob = viewModelScope.launch {
                    adminRepository.observeAllUsers()
                        .catch { e ->
                            if (e is CancellationException) throw e
                            Log.w(TAG, "Users listener error: ${e.message}")
                        }
                        .collect { list ->
                            _uiState.update { it.copy(allUsers = list) }
                        }
                }
            }
            if (adminRefsJob == null) {
                adminRefsJob = viewModelScope.launch {
                    adminRepository.observeAdminReferences()
                        .catch { e ->
                            if (e is CancellationException) throw e
                            Log.w(TAG, "Admin references listener error: ${e.message}")
                        }
                        .collect { refs ->
                            _uiState.update { it.copy(adminReferences = refs) }
                        }
                }
            }
        } else {
            adminUsersJob?.cancel()
            adminUsersJob = null
            adminRefsJob?.cancel()
            adminRefsJob = null
            _uiState.update { it.copy(allUsers = emptyList(), adminReferences = emptyList()) }
        }
    }

    fun prepareForSignOut() {
        userProfileJob?.cancel()
        userProfileJob = null
        appConfigJob?.cancel()
        appConfigJob = null
        adminUsersJob?.cancel()
        adminUsersJob = null
        adminRefsJob?.cancel()
        adminRefsJob = null
        userMedicinesJob?.cancel()
        userMedicinesJob = null
    }

    override fun onCleared() {
        prepareForSignOut()
        super.onCleared()
    }

    private fun startCountdownTickers() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    val updatedPings = state.incomingPings.map { ping ->
                        if (ping.lockedByChemist && ping.lockSecondsLeft > 0) {
                            ping.copy(lockSecondsLeft = ping.lockSecondsLeft - 1)
                        } else ping
                    }
                    state.copy(incomingPings = updatedPings)
                }
            }
        }
    }

    // --- Admin Actions ---
    fun adminCreateUser(name: String, email: String, role: String, mode: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminActionBusy = true) }
            val res = adminRepository.createManagedUser(name, email, role, mode)
            _uiState.update {
                it.copy(
                    isAdminActionBusy = false,
                    snackbarMessage = res.fold(
                        onSuccess = { "User $name created ($role)." },
                        onFailure = { err -> err.localizedMessage ?: "Failed to create user." }
                    )
                )
            }
        }
    }

    fun adminToggleUserRole(target: UserProfile, makeAdmin: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminActionBusy = true) }
            val res = adminRepository.setUserAdminRole(target, makeAdmin)
            _uiState.update {
                it.copy(
                    isAdminActionBusy = false,
                    snackbarMessage = res.fold(
                        onSuccess = {
                            if (makeAdmin) "${target.displayName} promoted to Administrator!"
                            else "${target.displayName} changed to User."
                        },
                        onFailure = { err -> err.localizedMessage ?: "Failed to update role." }
                    )
                )
            }
        }
    }

    fun adminToggleUserStatus(targetUid: String, active: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminActionBusy = true) }
            val res = adminRepository.setUserStatus(targetUid, active)
            _uiState.update {
                it.copy(
                    isAdminActionBusy = false,
                    snackbarMessage = res.fold(
                        onSuccess = { if (active) "User account activated." else "User account suspended." },
                        onFailure = { err -> err.localizedMessage ?: "Failed to update status." }
                    )
                )
            }
        }
    }

    fun adminDeleteUser(targetUid: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminActionBusy = true) }
            val res = adminRepository.deleteUser(targetUid)
            _uiState.update {
                it.copy(
                    isAdminActionBusy = false,
                    snackbarMessage = res.fold(
                        onSuccess = { "User removed from directory." },
                        onFailure = { err -> err.localizedMessage ?: "Failed to remove user." }
                    )
                )
            }
        }
    }

    fun adminCreateReference(code: String, label: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminActionBusy = true) }
            val res = adminRepository.createAdminReference(code, label)
            _uiState.update {
                it.copy(
                    isAdminActionBusy = false,
                    snackbarMessage = res.fold(
                        onSuccess = { "Admin Reference $code created & active." },
                        onFailure = { err -> err.localizedMessage ?: "Failed to create Admin Reference." }
                    )
                )
            }
        }
    }

    fun adminToggleReference(code: String, active: Boolean) {
        viewModelScope.launch {
            val res = adminRepository.toggleAdminReference(code, active)
            res.onFailure { err ->
                showMessage(err.localizedMessage ?: "Failed to update reference.")
            }
        }
    }

    fun adminDeleteReference(code: String) {
        viewModelScope.launch {
            val res = adminRepository.deleteAdminReference(code)
            _uiState.update {
                it.copy(
                    snackbarMessage = res.fold(
                        onSuccess = { "Admin Reference $code deleted." },
                        onFailure = { err -> err.localizedMessage ?: "Failed to delete reference." }
                    )
                )
            }
        }
    }

    fun adminSaveAppConfig(config: AppConfig) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAdminActionBusy = true) }
            val res = adminRepository.saveAppConfig(config)
            _uiState.update {
                it.copy(
                    isAdminActionBusy = false,
                    snackbarMessage = res.fold(
                        onSuccess = { "Global App Control settings applied live!" },
                        onFailure = { err -> err.localizedMessage ?: "Failed to save settings." }
                    )
                )
            }
        }
    }

    fun selectRole(role: AppRole) {
        if (role == AppRole.ADMIN && !_uiState.value.isAdmin) {
            showMessage("Administrator access required.")
            return
        }
        _uiState.update { it.copy(activeRole = role) }
    }

    fun selectPatientTab(tab: PatientTab) {
        _uiState.update { it.copy(patientTab = tab) }
    }

    fun selectLanguage(lang: AppLanguage) {
        _uiState.update { state ->
            val currentSlot = state.elderPillSlots.firstOrNull()
            val updatedElderText = currentSlot?.instructionsByLang?.get(lang) ?: state.elderStripScanResult
            state.copy(selectedLanguage = lang, elderStripScanResult = updatedElderText)
        }
    }

    fun toggleApiDrawer(open: Boolean) {
        _uiState.update { it.copy(showApiDrawer = open) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    // --- Scanner & Generic X-Ray ---
    fun setScannerSubTab(tab: ScannerSubTab) {
        _uiState.update { it.copy(scannerSubTab = tab) }
    }

    fun updateMedicineQuery(text: String) {
        _uiState.update { it.copy(medicineQueryInput = text) }
    }

    fun updateMonthlyTabs(count: Int) {
        _uiState.update { it.copy(monthlyTabsCount = count.coerceIn(5, 120)) }
    }

    fun selectPresetMedicine(medicine: MedicineAnalysis) {
        _uiState.update {
            it.copy(
                activeRole = AppRole.PATIENT,
                patientTab = PatientTab.SCANNER,
                scannerSubTab = ScannerSubTab.MEDICINE_XRAY,
                medicineQueryInput = medicine.brandName,
                monthlyTabsCount = medicine.defaultMonthlyTabs,
                medicineState = AiLoadState.Success(medicine)
            )
        }
    }

    fun analyzeCustomMedicine(query: String = _uiState.value.medicineQueryInput) {
        if (query.isBlank()) return
        if (!_uiState.value.appConfig.enableGroqAi) {
            _uiState.update { it.copy(medicineState = AiLoadState.Error("Groq Fast AI is currently paused by Administrator.")) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(medicineState = AiLoadState.Loading) }
            try {
                val result = aiRepository.analyzeMedicineText(query, _uiState.value.activePatientPills)
                _uiState.update {
                    it.copy(
                        medicineState = AiLoadState.Success(result),
                        monthlyTabsCount = result.defaultMonthlyTabs
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Medicine text analysis failed", e)
                _uiState.update {
                    it.copy(medicineState = AiLoadState.Error(e.localizedMessage ?: "Analysis failed."))
                }
            }
        }
    }

    fun analyzePickedPhoto(uri: Uri, bitmap: Bitmap) {
        if (!_uiState.value.appConfig.enableGeminiVision) {
            showMessage("Gemini 3.8 Vision is currently paused by Administrator.")
            return
        }
        viewModelScope.launch {
            val isLab = _uiState.value.scannerSubTab == ScannerSubTab.LAB_TRANSLATOR
            if (isLab) {
                _uiState.update { it.copy(selectedPhotoUri = uri, labState = AiLoadState.Loading) }
                try {
                    val res = aiRepository.analyzeLabReport(bitmap, "")
                    res.fold(
                        onSuccess = { report ->
                            _uiState.update { it.copy(labState = AiLoadState.Success(report)) }
                        },
                        onFailure = { err ->
                            _uiState.update {
                                it.copy(labState = AiLoadState.Error(err.localizedMessage ?: "Gemini Vision lab scan failed."))
                            }
                        }
                    )
                } catch (e: CancellationException) {
                    throw e
                }
            } else {
                _uiState.update {
                    it.copy(
                        selectedPhotoUri = uri,
                        medicineState = AiLoadState.Loading
                    )
                }
                try {
                    val res = aiRepository.analyzePrescriptionPhoto(bitmap, _uiState.value.activePatientPills)
                    res.fold(
                        onSuccess = { analysis ->
                            _uiState.update {
                                it.copy(
                                    medicineState = AiLoadState.Success(analysis),
                                    monthlyTabsCount = analysis.defaultMonthlyTabs
                                )
                            }
                        },
                        onFailure = { err ->
                            _uiState.update {
                                it.copy(medicineState = AiLoadState.Error(err.localizedMessage ?: "Gemini Vision scan failed."))
                            }
                        }
                    )
                } catch (e: CancellationException) {
                    throw e
                }
            }
        }
    }

    fun updateLabInputText(text: String) {
        _uiState.update { it.copy(labInputText = text) }
    }

    fun translateLabReportText() {
        val text = _uiState.value.labInputText
        if (text.isBlank()) return
        if (text.trim() == MedMeshSeedData.sampleLabReportText.trim()) {
            _uiState.update { it.copy(labState = AiLoadState.Success(MedMeshSeedData.sampleLabAnalysis)) }
            return
        }
        if (!_uiState.value.appConfig.enableGroqAi) {
            _uiState.update { it.copy(labState = AiLoadState.Error("Groq Fast AI is currently paused by Administrator.")) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(labState = AiLoadState.Loading) }
            try {
                val res = aiRepository.analyzeLabReport(null, text)
                res.fold(
                    onSuccess = { report ->
                        _uiState.update { it.copy(labState = AiLoadState.Success(report)) }
                    },
                    onFailure = { err ->
                        _uiState.update {
                            it.copy(labState = AiLoadState.Error(err.localizedMessage ?: "Lab translation failed."))
                        }
                    }
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    // --- Voice Ask ---
    fun setVoiceSheetOpen(open: Boolean) {
        _uiState.update { it.copy(showVoiceSheet = open) }
    }

    fun setRecordingVoice(recording: Boolean) {
        _uiState.update { it.copy(isRecordingVoice = recording) }
    }

    fun updateVoiceInputText(text: String) {
        _uiState.update { it.copy(voiceInputText = text) }
    }

    fun submitVoiceQuery(queryText: String, audioFile: File? = null) {
        if (!_uiState.value.appConfig.enableGroqAi) {
            _uiState.update { it.copy(voiceState = AiLoadState.Error("Groq Voice AI is currently paused by Administrator.")) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(voiceState = AiLoadState.Loading, voiceInputText = queryText) }
            try {
                val res = aiRepository.askVoiceQuestion(
                    queryText = queryText.ifBlank { "Check medicine interaction and Jan Aushadhi option" },
                    audioFile = audioFile,
                    language = _uiState.value.selectedLanguage
                )
                _uiState.update { it.copy(voiceState = AiLoadState.Success(res)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(voiceState = AiLoadState.Error(e.localizedMessage ?: "Voice inference failed."))
                }
            }
        }
    }

    // --- Hyperlocal Mesh ---
    fun updateSosQuery(query: String) {
        _uiState.update { it.copy(sosMedicineQuery = query) }
    }

    fun broadcastSosPing() {
        _uiState.update {
            it.copy(
                sosBroadcastActive = true,
                snackbarMessage = "5 km SOS Stock-Ping broadcast to 5 nearby verified chemists!"
            )
        }
    }

    fun toggle24x7Filter() {
        _uiState.update { it.copy(only24x7Filter = !it.only24x7Filter) }
    }

    fun toggleColdChainFilter() {
        _uiState.update { it.copy(onlyColdChainFilter = !it.onlyColdChainFilter) }
    }

    fun selectPharmacy(shopId: String) {
        _uiState.update { it.copy(selectedPharmacyId = shopId) }
    }

    fun lockShopInventory(shopId: String) {
        _uiState.update { state ->
            val updated = state.pharmacies.map { ph ->
                if (ph.id == shopId) ph.copy(isLockedByUser = true, lockMinutesRemaining = 30) else ph
            }
            val shopName = updated.firstOrNull { it.id == shopId }?.name ?: "Pharmacy"
            state.copy(
                pharmacies = updated,
                snackbarMessage = "30-min Inventory Lock confirmed at $shopName!"
            )
        }
    }

    fun toggleDiscreetPackaging() {
        _uiState.update { state ->
            state.copy(
                smartCartSplit = state.smartCartSplit.copy(
                    discreetPackaging = !state.smartCartSplit.discreetPackaging
                )
            )
        }
    }

    fun setGstInvoiceVisible(visible: Boolean) {
        _uiState.update { it.copy(showGstInvoiceDialog = visible) }
    }

    fun acceptReverseBid(bidId: String) {
        _uiState.update { state ->
            val updated = state.reverseBids.map { it.copy(accepted = it.id == bidId) }
            val acceptedName = updated.firstOrNull { it.accepted }?.pharmacyName ?: "Chemist"
            state.copy(
                reverseBids = updated,
                snackbarMessage = "3-Month Price Lock activated with $acceptedName!"
            )
        }
    }

    // --- Vault, Vitals & Ecosystem ---
    fun openAddMedicineDialog(prefillName: String = "", prefillSalt: String = "") {
        _uiState.update {
            it.copy(
                showAddMedicineDialog = true,
                addMedicinePrefillName = prefillName,
                addMedicinePrefillSalt = prefillSalt
            )
        }
    }

    fun dismissAddMedicineDialog() {
        _uiState.update {
            it.copy(
                showAddMedicineDialog = false,
                addMedicinePrefillName = "",
                addMedicinePrefillSalt = ""
            )
        }
    }

    fun addUserMedicine(
        name: String,
        salt: String,
        dosage: String,
        period: PillPeriod,
        tabletsCount: Int,
        daysToExpiry: Int,
        storageRule: String,
        addToDailyGuard: Boolean
    ) {
        val tempId = "med_${System.currentTimeMillis()}"
        val record = UserMedicineRecord(
            id = tempId,
            userId = currentUserId,
            name = name.trim(),
            salt = salt.trim(),
            dosage = dosage.trim().ifBlank { "1 tablet daily" },
            period = period.name,
            tabletsLeft = tabletsCount.coerceIn(1, 1000),
            totalTablets = tabletsCount.coerceIn(1, 1000),
            daysToExpiry = daysToExpiry.coerceIn(0, 3650),
            storageRule = storageRule,
            addToDailyGuard = addToDailyGuard
        )
        _uiState.update { state ->
            val updated = listOf(record) + state.customMedicines.filterNot { it.id == tempId }
            mergeCustomMedicinesIntoState(state, updated).copy(
                showAddMedicineDialog = false,
                addMedicinePrefillName = "",
                addMedicinePrefillSalt = "",
                snackbarMessage = "${record.name} added to your Medicine Vault!"
            )
        }
        viewModelScope.launch {
            medicineRepository.saveUserMedicine(record).onFailure { err ->
                Log.w(TAG, "Cloud medicine save fallback (kept locally): ${err.message}")
            }
        }
    }

    fun deleteCustomMedicine(medId: String) {
        _uiState.update { state ->
            val updated = state.customMedicines.filterNot { it.id == medId }
            mergeCustomMedicinesIntoState(state, updated).copy(
                snackbarMessage = "Medicine removed from your vault."
            )
        }
        viewModelScope.launch {
            medicineRepository.deleteUserMedicine(medId).onFailure { err ->
                Log.w(TAG, "Cloud medicine delete warning: ${err.message}")
            }
        }
    }

    private fun mergeCustomMedicinesIntoState(
        state: MedMeshUiState,
        customMeds: List<UserMedicineRecord>
    ): MedMeshUiState {
        val donatedIds = state.cabinetItems.filter { it.donated }.map { it.id }.toSet()
        val customCabinet = customMeds.map { med ->
            CabinetItem(
                id = med.id,
                name = med.name,
                salt = med.salt.ifBlank { med.dosage },
                tabletsLeft = med.tabletsLeft,
                totalTablets = med.totalTablets,
                daysToExpiry = med.daysToExpiry,
                storageRule = med.storageRule,
                ngoEligible = med.daysToExpiry in 15..90 && med.tabletsLeft >= 5,
                donated = med.id in donatedIds,
                isCustom = true
            )
        }
        val mergedCabinet = customCabinet + MedMeshSeedData.cabinetItems.map { seed ->
            if (seed.id in donatedIds) seed.copy(donated = true) else seed
        }

        val customGuardLabels = customMeds
            .filter { it.addToDailyGuard }
            .map { med ->
                if (med.salt.isNotBlank()) "${med.name} (${med.salt})" else med.name
            }
        val mergedActivePills = (customGuardLabels + MedMeshSeedData.activePatientPills).distinct()

        val takenStateMap = state.elderPillSlots.associate { it.id to (it.taken to it.tabletsRemaining) }
        val customElderSlots = customMeds
            .filter { it.addToDailyGuard }
            .map { med ->
                val period = runCatching { PillPeriod.valueOf(med.period) }.getOrDefault(PillPeriod.MORNING)
                val slotId = "custom_${med.id}"
                val prev = takenStateMap[slotId]
                val instruction = "${period.label} medicine (${med.name}) — ${med.dosage}."
                ElderPillSlot(
                    id = slotId,
                    period = period,
                    pillName = med.name,
                    dosage = med.dosage,
                    tabletsRemaining = prev?.second ?: med.tabletsLeft,
                    pillColorHex = 0xFF00E5A3,
                    pillShape = PillShape.OVAL,
                    instructionsByLang = mapOf(
                        AppLanguage.ENGLISH to instruction,
                        AppLanguage.HINDI to instruction,
                        AppLanguage.GUJARATI to instruction,
                        AppLanguage.MARATHI to instruction
                    ),
                    taken = prev?.first ?: false
                )
            }
        val seedElderSlots = MedMeshSeedData.elderPillSchedule.map { seed ->
            val prev = takenStateMap[seed.id]
            if (prev != null) seed.copy(taken = prev.first, tabletsRemaining = prev.second) else seed
        }

        return state.copy(
            customMedicines = customMeds,
            cabinetItems = mergedCabinet,
            activePatientPills = mergedActivePills,
            elderPillSlots = customElderSlots + seedElderSlots
        )
    }

    fun donateCabinetItem(itemId: String) {
        _uiState.update { state ->
            val updated = state.cabinetItems.map {
                if (it.id == itemId) it.copy(donated = true) else it
            }
            state.copy(
                cabinetItems = updated,
                snackbarMessage = "Pickup scheduled with Uday MedBank NGO! Thank you for preventing waste."
            )
        }
    }

    fun logNewVital(label: String, value: String, unit: String) {
        if (value.isBlank()) return
        val newVital = VitalRecord(
            id = "v_${System.currentTimeMillis()}",
            label = label,
            value = value.trim(),
            unit = unit,
            timestamp = "Just now",
            status = AlertSeverity.SAFE
        )
        _uiState.update { state ->
            state.copy(
                vitals = listOf(newVital) + state.vitals,
                snackbarMessage = "$label logged ($value $unit)"
            )
        }
    }

    fun selectHerb(herb: String) {
        _uiState.update { it.copy(selectedHerb = herb) }
    }

    fun setDoctorPrepSheet(open: Boolean) {
        _uiState.update { it.copy(showDoctorPrepSheet = open) }
    }

    fun setEmergencyCardSheet(open: Boolean) {
        _uiState.update { it.copy(showEmergencyCardSheet = open) }
    }

    fun setPharmacistChatSheet(open: Boolean) {
        _uiState.update { it.copy(showPharmacistChatSheet = open) }
    }

    fun setLabBookingSheet(open: Boolean) {
        _uiState.update { it.copy(showLabBookingSheet = open) }
    }

    fun setAbhaSyncSheet(open: Boolean) {
        _uiState.update { it.copy(showAbhaSyncSheet = open) }
    }

    // --- Elder Care Mode ---
    fun openElderSheet(sheet: ElderSheetType) {
        _uiState.update { it.copy(activeElderSheet = sheet) }
    }

    fun toggleElderPillTaken(slotId: String) {
        _uiState.update { state ->
            val updated = state.elderPillSlots.map { slot ->
                if (slot.id == slotId) {
                    val nowTaken = !slot.taken
                    val newRem = if (nowTaken) (slot.tabletsRemaining - 1).coerceAtLeast(0) else slot.tabletsRemaining + 1
                    slot.copy(taken = nowTaken, tabletsRemaining = newRem)
                } else slot
            }
            state.copy(
                elderPillSlots = updated,
                caregiverSync = state.caregiverSync.copy(lastSyncedText = "Synced just now • Family notified")
            )
        }
    }

    fun simulateElderStripScan(slot: ElderPillSlot) {
        val text = slot.instructionsByLang[_uiState.value.selectedLanguage]
            ?: slot.instructionsByLang[AppLanguage.ENGLISH].orEmpty()
        _uiState.update { it.copy(elderStripScanResult = text) }
    }

    fun triggerElderAutoRefill(pillName: String) {
        _uiState.update {
            it.copy(snackbarMessage = "Auto-refill triggered for $pillName via shared sibling wallet!")
        }
    }

    // --- Chemist Partner B2B Mode ---
    fun selectChemistSubTab(tab: ChemistSubTab) {
        _uiState.update { it.copy(chemistSubTab = tab) }
    }

    fun confirmAndLockIncomingPing(pingId: String) {
        _uiState.update { state ->
            val updated = state.incomingPings.map { ping ->
                if (ping.id == pingId) ping.copy(lockedByChemist = true, lockSecondsLeft = 1800) else ping
            }
            state.copy(
                incomingPings = updated,
                snackbarMessage = "Stock confirmed & 30-min inventory lock sent to patient!"
            )
        }
    }

    fun claimDeadStock(listingId: String) {
        _uiState.update { state ->
            val updated = state.deadStockListings.map {
                if (listingId == it.id) it.copy(claimed = true) else it
            }
            state.copy(
                deadStockListings = updated,
                snackbarMessage = "B2B Dead-Stock batch claimed on Khata credit!"
            )
        }
    }

    fun addDeadStockListing(medName: String, batch: String, monthsLeft: Int, discountPct: Int) {
        if (medName.isBlank()) return
        val newItem = DeadStockListing(
            id = "ds_${System.currentTimeMillis()}",
            medicineName = medName.trim(),
            batchNumber = batch.ifBlank { "MM-2026B" },
            monthsToExpiry = monthsLeft.coerceIn(2, 9),
            boxesAvailable = 10,
            mrpPerBoxRs = 190,
            wholesaleDiscountPct = discountPct.coerceIn(15, 70),
            sellerPharmacy = "Your Store (MedMesh Partner)",
            distanceKm = 0.0
        )
        _uiState.update { state ->
            state.copy(
                deadStockListings = listOf(newItem) + state.deadStockListings,
                snackbarMessage = "Surplus short-expiry batch listed on Chemist Exchange!"
            )
        }
    }

    fun submitReverseBidQuote() {
        _uiState.update {
            it.copy(
                bidQuoteSubmitted = true,
                snackbarMessage = "Custom 32% bundle quote + 3-month price-lock sent to patient!"
            )
        }
    }

    fun runB2BCounterAi(rxSummary: String) {
        if (!_uiState.value.appConfig.enableGroqAi) {
            _uiState.update { it.copy(counterAiResult = "Groq Fast AI is currently paused by Administrator.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isCounterAiLoading = true) }
            try {
                val res = aiRepository.generateCounterSubstitute(rxSummary)
                _uiState.update { it.copy(counterAiResult = res, isCounterAiLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        counterAiResult = "Counter AI unavailable: ${e.localizedMessage}",
                        isCounterAiLoading = false
                    )
                }
            }
        }
    }

    fun addComplianceLog(scheduleTag: String, medName: String, rxCode: String, qty: String) {
        if (medName.isBlank()) return
        val entry = ComplianceLogEntry(
            id = "cl_${System.currentTimeMillis()}",
            scheduleTag = scheduleTag,
            medicineName = medName.trim(),
            rxCode = rxCode.ifBlank { "RX-NEW-901" },
            quantityDispensed = qty.ifBlank { "10 tabs" },
            timestamp = "Just now"
        )
        _uiState.update { state ->
            state.copy(
                complianceLogs = listOf(entry) + state.complianceLogs,
                snackbarMessage = "$scheduleTag dispensing logged to CDSCO audit register."
            )
        }
    }
}
