package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.configureAppCheck
import com.example.data.AdminRepository
import com.example.data.MedicineRepository
import com.example.model.AppRole
import com.example.model.PatientTab
import com.example.model.PendingAuthIntent
import com.example.ui.components.AddMedicineDialog
import com.example.ui.components.ApiStatusBottomSheet
import com.example.ui.components.GlassCard
import com.example.ui.components.MedMeshTopHeader
import com.example.ui.components.VoiceAskBottomSheet
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.ElderSheetType
import com.example.viewmodel.MedMeshViewModel
import com.example.viewmodel.ScannerSubTab
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        setContent {
            val auth = remember { Firebase.auth }
            val currentUser by auth.authStateFlow()
                .collectAsStateWithLifecycle(initialValue = auth.currentUser)

            var pendingAuthIntent by remember { mutableStateOf(PendingAuthIntent()) }
            var authErrorBanner by remember { mutableStateOf<String?>(null) }

            val user = currentUser
            if (user == null) {
                MedMeshTheme(elderCareMode = false) {
                    AuthScreen(
                        externalErrorMessage = authErrorBanner,
                        onPrepareAuthIntent = { intentPayload ->
                            authErrorBanner = null
                            pendingAuthIntent = intentPayload
                        },
                        onAuthSuccess = { intentPayload ->
                            authErrorBanner = null
                            pendingAuthIntent = intentPayload
                        }
                    )
                }
            } else {
                key(user.uid) {
                    MedMeshAuthenticatedApp(
                        currentUserId = user.uid,
                        userEmail = user.email ?: user.displayName ?: "Signed in with Google",
                        pendingAuthIntent = pendingAuthIntent,
                        onAuthRejectedSignOut = { errorMsg ->
                            authErrorBanner = errorMsg
                            pendingAuthIntent = PendingAuthIntent()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MedMeshAuthenticatedApp(
    currentUserId: String,
    userEmail: String,
    pendingAuthIntent: PendingAuthIntent,
    onAuthRejectedSignOut: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val adminRepository = remember(context) { AdminRepository(context.applicationContext) }
    val medicineRepository = remember(context) { MedicineRepository(context.applicationContext) }

    val viewModel: MedMeshViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                MedMeshViewModel(
                    adminRepository = adminRepository,
                    medicineRepository = medicineRepository,
                    currentUserId = currentUserId
                )
            }
        }
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(currentUserId, pendingAuthIntent) {
        viewModel.syncAuthenticatedSession(pendingAuthIntent)
    }

    LaunchedEffect(state.authFailureMessage) {
        val err = state.authFailureMessage
        if (!err.isNullOrBlank()) {
            signOutFromGoogle(
                credentialManager = credentialManager,
                scope = scope,
                onBeforeSignOut = { viewModel.prepareForSignOut() },
                onBeforeFirebaseSignOut = { onAuthRejectedSignOut(err) }
            )
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (state.isSyncingSession && !state.sessionVerified) {
        MedMeshTheme(elderCareMode = false) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianCanvas),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = BioluminescentEmerald)
                    Text(
                        text = "Verifying MedMesh Identity & Permissions...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                }
            }
        }
        return
    }

    val isSuspended = !state.isAdmin && state.currentUserProfile?.status == "SUSPENDED"
    val isMaintenanceLocked = !state.isAdmin && state.appConfig.maintenanceMode
    if (isSuspended || isMaintenanceLocked) {
        MedMeshTheme(elderCareMode = false) {
            StatusGateScreen(
                title = if (isSuspended) "Account Suspended" else "Maintenance Mode Active",
                message = if (isSuspended) {
                    "Your MedMesh account ($userEmail) has been suspended by an Administrator."
                } else {
                    "MedMesh is currently in Administrator Maintenance Mode. Please check back shortly."
                },
                onSignOut = {
                    signOutFromGoogle(
                        credentialManager = credentialManager,
                        scope = scope,
                        onBeforeSignOut = { viewModel.prepareForSignOut() }
                    )
                }
            )
        }
        return
    }

    val availableRoles = remember(state.isAdmin, state.appConfig) {
        buildList {
            add(AppRole.PATIENT)
            if (state.isAdmin || state.appConfig.enableElderCareMode) add(AppRole.ELDER_CARE)
            if (state.isAdmin || state.appConfig.enableChemistB2BMode) add(AppRole.CHEMIST_B2B)
            if (state.isAdmin) add(AppRole.ADMIN)
        }
    }

    // BackHandler for non-root roles or secondary tabs
    BackHandler(
        enabled = state.activeRole != AppRole.PATIENT || state.patientTab != PatientTab.COMMAND
    ) {
        when {
            state.activeRole == AppRole.ELDER_CARE && state.activeElderSheet != ElderSheetType.NONE -> {
                viewModel.openElderSheet(ElderSheetType.NONE)
            }
            state.activeRole != AppRole.PATIENT -> {
                viewModel.selectRole(AppRole.PATIENT)
            }
            state.patientTab != PatientTab.COMMAND -> {
                viewModel.selectPatientTab(PatientTab.COMMAND)
            }
        }
    }

    MedMeshTheme(elderCareMode = state.activeRole == AppRole.ELDER_CARE) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianCanvas)
        ) {
            val useNavRail = maxWidth >= 700.dp && state.activeRole == AppRole.PATIENT

            Scaffold(
                containerColor = ObsidianCanvas,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    MedMeshTopHeader(
                        activeRole = state.activeRole,
                        availableRoles = availableRoles,
                        telemetry = telemetry,
                        onSelectRole = viewModel::selectRole,
                        onOpenApiDrawer = { viewModel.toggleApiDrawer(true) },
                        onLogoutClick = { showLogoutConfirm = true }
                    )
                },
                bottomBar = {
                    if (state.activeRole == AppRole.PATIENT && !useNavRail) {
                        NavigationBar(
                            containerColor = ElevatedSurface,
                            contentColor = TextPrimary,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            PatientTab.entries.forEach { tab ->
                                val selected = state.patientTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectPatientTab(tab) },
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianCanvas,
                                        selectedTextColor = BioluminescentEmerald,
                                        indicatorColor = BioluminescentEmerald,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = ElevatedSurface,
                            contentColor = TextPrimary
                        ) {
                            PatientTab.entries.forEach { tab ->
                                val selected = state.patientTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectPatientTab(tab) },
                                    icon = { Icon(tabIcon(tab, selected), contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianCanvas,
                                        indicatorColor = BioluminescentEmerald,
                                        selectedTextColor = BioluminescentEmerald,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        when (state.activeRole) {
                            AppRole.PATIENT -> {
                                when (state.patientTab) {
                                    PatientTab.COMMAND -> PatientCommandScreen(
                                        activePills = state.activePatientPills,
                                        outbreakAlerts = state.outbreakAlerts,
                                        globalAnnouncement = state.appConfig.globalAnnouncement,
                                        isAdmin = state.isAdmin,
                                        onOpenAdminConsole = { viewModel.selectRole(AppRole.ADMIN) },
                                        onOpenAddMedicine = { viewModel.openAddMedicineDialog() },
                                        onOpenScanner = {
                                            viewModel.setScannerSubTab(ScannerSubTab.MEDICINE_XRAY)
                                            viewModel.selectPatientTab(PatientTab.SCANNER)
                                        },
                                        onOpenMesh = { viewModel.selectPatientTab(PatientTab.MESH) },
                                        onOpenVoiceAsk = { viewModel.setVoiceSheetOpen(true) },
                                        onSwitchToElderCare = {
                                            if (state.isAdmin || state.appConfig.enableElderCareMode) {
                                                viewModel.selectRole(AppRole.ELDER_CARE)
                                            } else {
                                                viewModel.showMessage("Elder Care Mode is paused by Administrator.")
                                            }
                                        },
                                        onSelectPreset = viewModel::selectPresetMedicine,
                                        onOpenDoctorPrep = {
                                            viewModel.selectPatientTab(PatientTab.VAULT)
                                            viewModel.setDoctorPrepSheet(true)
                                        }
                                    )
                                    PatientTab.SCANNER -> PatientScannerScreen(
                                        subTab = state.scannerSubTab,
                                        medicineQuery = state.medicineQueryInput,
                                        selectedPhotoUri = state.selectedPhotoUri,
                                        monthlyTabsCount = state.monthlyTabsCount,
                                        selectedLanguage = state.selectedLanguage,
                                        medicineState = state.medicineState,
                                        labInputText = state.labInputText,
                                        labState = state.labState,
                                        onSubTabChange = viewModel::setScannerSubTab,
                                        onQueryChange = viewModel::updateMedicineQuery,
                                        onAnalyzeMedicine = viewModel::analyzeCustomMedicine,
                                        onSelectPreset = viewModel::selectPresetMedicine,
                                        onPhotoPicked = viewModel::analyzePickedPhoto,
                                        onMonthlyTabsChange = viewModel::updateMonthlyTabs,
                                        onLanguageChange = viewModel::selectLanguage,
                                        onLabInputChange = viewModel::updateLabInputText,
                                        onTranslateLabText = viewModel::translateLabReportText,
                                        onAddScannedMedicine = { med ->
                                            viewModel.openAddMedicineDialog(
                                                prefillName = med.brandName,
                                                prefillSalt = med.saltComposition
                                            )
                                        },
                                        onNotify = viewModel::showMessage
                                    )
                                    PatientTab.MESH -> PatientMeshScreen(
                                        sosQuery = state.sosMedicineQuery,
                                        only24x7 = state.only24x7Filter,
                                        onlyColdChain = state.onlyColdChainFilter,
                                        pharmacies = state.pharmacies,
                                        selectedPharmacyId = state.selectedPharmacyId,
                                        smartCartSplit = state.smartCartSplit,
                                        reverseBids = state.reverseBids,
                                        showGstDialog = state.showGstInvoiceDialog,
                                        onSosQueryChange = viewModel::updateSosQuery,
                                        onBroadcastSos = viewModel::broadcastSosPing,
                                        onToggle24x7 = viewModel::toggle24x7Filter,
                                        onToggleColdChain = viewModel::toggleColdChainFilter,
                                        onSelectPharmacy = viewModel::selectPharmacy,
                                        onLockShop = viewModel::lockShopInventory,
                                        onToggleDiscreet = viewModel::toggleDiscreetPackaging,
                                        onAcceptBid = viewModel::acceptReverseBid,
                                        onSetGstDialog = viewModel::setGstInvoiceVisible,
                                        onNotify = viewModel::showMessage
                                    )
                                    PatientTab.VAULT -> PatientVaultScreen(
                                        cabinetItems = state.cabinetItems,
                                        vitals = state.vitals,
                                        selectedHerb = state.selectedHerb,
                                        showDoctorPrep = state.showDoctorPrepSheet,
                                        showEmergencyCard = state.showEmergencyCardSheet,
                                        showPharmacistChat = state.showPharmacistChatSheet,
                                        showLabBooking = state.showLabBookingSheet,
                                        showAbhaSync = state.showAbhaSyncSheet,
                                        onOpenAddMedicine = { viewModel.openAddMedicineDialog() },
                                        onDeleteCustomMedicine = viewModel::deleteCustomMedicine,
                                        onDonateItem = viewModel::donateCabinetItem,
                                        onLogVital = viewModel::logNewVital,
                                        onSelectHerb = viewModel::selectHerb,
                                        onSetDoctorPrep = viewModel::setDoctorPrepSheet,
                                        onSetEmergencyCard = viewModel::setEmergencyCardSheet,
                                        onSetPharmacistChat = viewModel::setPharmacistChatSheet,
                                        onSetLabBooking = viewModel::setLabBookingSheet,
                                        onSetAbhaSync = viewModel::setAbhaSyncSheet,
                                        onNotify = viewModel::showMessage
                                    )
                                }
                            }

                            AppRole.ELDER_CARE -> ElderCareScreen(
                                selectedLanguage = state.selectedLanguage,
                                pillSlots = state.elderPillSlots,
                                caregiverSync = state.caregiverSync,
                                activeSheet = state.activeElderSheet,
                                stripScanResult = state.elderStripScanResult,
                                onLanguageChange = viewModel::selectLanguage,
                                onOpenSheet = viewModel::openElderSheet,
                                onTogglePillTaken = viewModel::toggleElderPillTaken,
                                onSimulateStripScan = viewModel::simulateElderStripScan,
                                onTriggerAutoRefill = viewModel::triggerElderAutoRefill,
                                onOpenAddMedicine = { viewModel.openAddMedicineDialog() },
                                onNotify = viewModel::showMessage
                            )

                            AppRole.CHEMIST_B2B -> ChemistB2BScreen(
                                subTab = state.chemistSubTab,
                                incomingPings = state.incomingPings,
                                deadStockListings = state.deadStockListings,
                                seasonalForecasts = state.seasonalForecasts,
                                complianceLogs = state.complianceLogs,
                                counterAiResult = state.counterAiResult,
                                isCounterAiLoading = state.isCounterAiLoading,
                                khataPendingRs = state.khataCreditPendingRs,
                                bidQuoteSubmitted = state.bidQuoteSubmitted,
                                onSelectSubTab = viewModel::selectChemistSubTab,
                                onConfirmAndLockPing = viewModel::confirmAndLockIncomingPing,
                                onClaimDeadStock = viewModel::claimDeadStock,
                                onAddDeadStock = viewModel::addDeadStockListing,
                                onSubmitReverseBidQuote = viewModel::submitReverseBidQuote,
                                onRunCounterAi = viewModel::runB2BCounterAi,
                                onAddComplianceLog = viewModel::addComplianceLog,
                                onNotify = viewModel::showMessage
                            )

                            AppRole.ADMIN -> AdminConsoleScreen(
                                currentUserId = currentUserId,
                                users = state.allUsers,
                                adminReferences = state.adminReferences,
                                appConfig = state.appConfig,
                                isAdminBusy = state.isAdminActionBusy,
                                onCreateUser = viewModel::adminCreateUser,
                                onToggleAdminRole = viewModel::adminToggleUserRole,
                                onToggleUserStatus = viewModel::adminToggleUserStatus,
                                onDeleteUser = viewModel::adminDeleteUser,
                                onCreateReference = viewModel::adminCreateReference,
                                onToggleReference = viewModel::adminToggleReference,
                                onDeleteReference = viewModel::adminDeleteReference,
                                onSaveAppConfig = viewModel::adminSaveAppConfig,
                                onNotify = viewModel::showMessage
                            )
                        }
                    }
                }
            }

            if (state.showApiDrawer) {
                ApiStatusBottomSheet(
                    telemetry = telemetry,
                    userEmail = userEmail,
                    isAdmin = state.isAdmin,
                    onOpenAdminConsole = {
                        viewModel.toggleApiDrawer(false)
                        viewModel.selectRole(AppRole.ADMIN)
                    },
                    onSignOut = {
                        viewModel.toggleApiDrawer(false)
                        signOutFromGoogle(
                            credentialManager = credentialManager,
                            scope = scope,
                            onBeforeSignOut = { viewModel.prepareForSignOut() }
                        )
                    },
                    onDismiss = { viewModel.toggleApiDrawer(false) }
                )
            }

            if (state.showVoiceSheet) {
                VoiceAskBottomSheet(
                    voiceInputText = state.voiceInputText,
                    isRecording = state.isRecordingVoice,
                    voiceState = state.voiceState,
                    onInputChange = viewModel::updateVoiceInputText,
                    onRecordingChanged = viewModel::setRecordingVoice,
                    onSubmitQuery = viewModel::submitVoiceQuery,
                    onDismiss = { viewModel.setVoiceSheetOpen(false) }
                )
            }

            if (state.showAddMedicineDialog) {
                AddMedicineDialog(
                    initialName = state.addMedicinePrefillName,
                    initialSalt = state.addMedicinePrefillSalt,
                    onDismiss = viewModel::dismissAddMedicineDialog,
                    onConfirm = viewModel::addUserMedicine
                )
            }

            if (showLogoutConfirm) {
                AlertDialog(
                    onDismissRequest = { showLogoutConfirm = false },
                    containerColor = ElevatedSurface,
                    title = { Text("Log Out of MedMesh?", color = TextPrimary) },
                    text = {
                        Text(
                            text = "Signed in as $userEmail.\nLog out now to switch accounts or sign in as a different user.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showLogoutConfirm = false
                                signOutFromGoogle(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onBeforeSignOut = { viewModel.prepareForSignOut() }
                                )
                            },
                            modifier = Modifier.testTag("confirm_logout_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonCoral,
                                contentColor = TextPrimary
                            )
                        ) {
                            Text("Log Out", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutConfirm = false }) {
                            Text("Cancel", color = TextSecondary)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun StatusGateScreen(
    title: String,
    message: String,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(borderColor = CrimsonCoral.copy(alpha = 0.6f)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.GppBad,
                    contentDescription = title,
                    tint = CrimsonCoral,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CrimsonCoral)
                ) {
                    Text("Sign Out", color = CrimsonCoral, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun tabIcon(tab: PatientTab, selected: Boolean) = when (tab) {
    PatientTab.COMMAND -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    PatientTab.SCANNER -> if (selected) Icons.Filled.DocumentScanner else Icons.Outlined.DocumentScanner
    PatientTab.MESH -> if (selected) Icons.Filled.Radar else Icons.Outlined.Radar
    PatientTab.VAULT -> if (selected) Icons.Filled.MedicalServices else Icons.Outlined.MedicalServices
}
