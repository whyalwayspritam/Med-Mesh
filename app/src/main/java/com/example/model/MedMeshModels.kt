package com.example.model

enum class AppRole(val label: String) {
    PATIENT("Patient"),
    ELDER_CARE("Elder Care"),
    CHEMIST_B2B("Chemist B2B"),
    ADMIN("Admin")
}

enum class PatientTab(val label: String) {
    COMMAND("Command"),
    SCANNER("AI X-Ray"),
    MESH("5km Mesh"),
    VAULT("Vault")
}

enum class AppLanguage(val label: String, val nativeName: String, val localeCode: String) {
    ENGLISH("English", "English", "en-IN"),
    HINDI("Hindi", "हिन्दी", "hi-IN"),
    GUJARATI("Gujarati", "ગુજરાતી", "gu-IN"),
    MARATHI("Marathi", "मराठी", "mr-IN")
}

enum class AlertSeverity { SAFE, CAUTION, DANGER }

data class InteractionCheck(
    val title: String,
    val detail: String,
    val severity: AlertSeverity
)

data class MedicineAnalysis(
    val id: String,
    val brandName: String,
    val saltComposition: String,
    val manufacturer: String,
    val stripUnits: Int,
    val brandPricePerTab: Double,
    val janAushadhiName: String,
    val janAushadhiPerTab: Double,
    val topGenericName: String,
    val topGenericPerTab: Double,
    val defaultMonthlyTabs: Int,
    val explanationsByLang: Map<AppLanguage, String>,
    val duplicateSaltWarning: String?,
    val drugFoodAlcoholClash: String,
    val pregnancyLactationNote: String,
    val pediatricWeightRule: String,
    val interactions: List<InteractionCheck>,
    val doctorSwitchCardText: String,
    val safeguardBadge: String = "Consult a licensed doctor before changing dosage",
    val aiEngineLabel: String = "Groq gpt-oss-20b + 120b + Safeguard",
    val latencyMs: Long = 142L,
    val isLiveApi: Boolean = false
) {
    fun annualSavingsVsJanAushadhi(monthlyTabs: Int = defaultMonthlyTabs): Double =
        ((brandPricePerTab - janAushadhiPerTab).coerceAtLeast(0.0)) * monthlyTabs * 12.0

    fun savingsPercent(): Int =
        if (brandPricePerTab > 0) (((brandPricePerTab - janAushadhiPerTab) / brandPricePerTab) * 100).toInt().coerceIn(0, 99)
        else 0
}

enum class MarkerStatus { NORMAL, HIGH, LOW, CRITICAL }

data class LabMarker(
    val name: String,
    val value: String,
    val unit: String,
    val referenceRange: String,
    val status: MarkerStatus,
    val plainNote: String
)

data class LabReportAnalysis(
    val reportTitle: String,
    val overallSummary: String,
    val markers: List<LabMarker>,
    val actionChecklist: List<String>,
    val engineLabel: String,
    val latencyMs: Long,
    val isLiveApi: Boolean
)

data class OutbreakAlert(
    val id: String,
    val pinCode: String,
    val headline: String,
    val detail: String,
    val severity: AlertSeverity,
    val tag: String
)

data class PharmacyNode(
    val id: String,
    val name: String,
    val distanceKm: Double,
    val angleDeg: Float,
    val ringFraction: Float,
    val coldChainVerified: Boolean,
    val is24x7: Boolean,
    val stockScore: String,
    val quoteTotalRs: Int,
    val lockMinutesRemaining: Int,
    val isLockedByUser: Boolean,
    val itemsInStock: List<String>,
    val etaMinutes: Int
)

data class SmartCartSplit(
    val stop1Shop: String,
    val stop1Items: List<String>,
    val stop1Subtotal: Int,
    val stop2Shop: String,
    val stop2Items: List<String>,
    val stop2Subtotal: Int,
    val riderName: String,
    val totalEtaMin: Int,
    val otpCode: String,
    val discreetPackaging: Boolean
)

data class ReverseBidOffer(
    val id: String,
    val pharmacyName: String,
    val distanceKm: Double,
    val discountPercent: Int,
    val monthlyQuoteRs: Int,
    val threeMonthPriceLock: Boolean,
    val gstInvoiceSupported: Boolean,
    val deliveryEta: String,
    val accepted: Boolean = false
)

data class CabinetItem(
    val id: String,
    val name: String,
    val salt: String,
    val tabletsLeft: Int,
    val totalTablets: Int,
    val daysToExpiry: Int,
    val storageRule: String,
    val cdscoRecallAlert: String? = null,
    val ngoEligible: Boolean = false,
    val donated: Boolean = false,
    val isCustom: Boolean = false
)

data class UserMedicineRecord(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val salt: String = "",
    val dosage: String = "1 tab daily",
    val period: String = "MORNING",
    val tabletsLeft: Int = 10,
    val totalTablets: Int = 10,
    val daysToExpiry: Int = 180,
    val storageRule: String = "Store below 25°C in a dry place",
    val addToDailyGuard: Boolean = true
)

data class VitalRecord(
    val id: String,
    val label: String,
    val value: String,
    val unit: String,
    val timestamp: String,
    val status: AlertSeverity
)

enum class PillPeriod(val label: String, val timeHint: String) {
    MORNING("Morning", "8:00 AM • After Breakfast"),
    AFTERNOON("Afternoon", "1:30 PM • After Lunch"),
    EVENING("Evening", "6:00 PM • Light Snack"),
    NIGHT("Night", "9:30 PM • Before Sleep")
}

enum class PillShape { OVAL, CAPSULE, ROUND, HALF_TAB }

data class ElderPillSlot(
    val id: String,
    val period: PillPeriod,
    val pillName: String,
    val dosage: String,
    val tabletsRemaining: Int,
    val pillColorHex: Long,
    val pillShape: PillShape,
    val instructionsByLang: Map<AppLanguage, String>,
    val taken: Boolean = false
)

data class CaregiverSyncState(
    val caregiverName: String,
    val relation: String,
    val lastSyncedText: String,
    val missedDoseEscalationActive: Boolean,
    val sharedWalletBalanceRs: Int,
    val siblingSplitSummary: String
)

data class IncomingStockPing(
    val id: String,
    val patientToken: String,
    val medicineQuery: String,
    val quantityText: String,
    val distanceKm: Double,
    val urgency: AlertSeverity,
    val coldChainRequired: Boolean,
    val lockedByChemist: Boolean = false,
    val lockSecondsLeft: Int = 1800
)

data class DeadStockListing(
    val id: String,
    val medicineName: String,
    val batchNumber: String,
    val monthsToExpiry: Int,
    val boxesAvailable: Int,
    val mrpPerBoxRs: Int,
    val wholesaleDiscountPct: Int,
    val sellerPharmacy: String,
    val distanceKm: Double,
    val claimed: Boolean = false
)

data class ComplianceLogEntry(
    val id: String,
    val scheduleTag: String,
    val medicineName: String,
    val rxCode: String,
    val quantityDispensed: String,
    val timestamp: String
)

data class SeasonalForecast(
    val id: String,
    val category: String,
    val spikePercent: Int,
    val reason: String,
    val suggestedRestock: String
)

data class ApiTelemetry(
    val groqKeyConfigured: Boolean = false,
    val geminiReady: Boolean = true,
    val fastModelName: String = "openai/gpt-oss-20b",
    val deepModelName: String = "openai/gpt-oss-120b",
    val voiceModelName: String = "whisper-large-v3-turbo",
    val safeguardModelName: String = "openai/gpt-oss-safeguard-20b",
    val visionModelName: String = "gemini-3.8-flash",
    val lastLatencyMs: Long = 138L,
    val lastEngineUsed: String = "Groq gpt-oss-20b (Cached)",
    val liveCallsCount: Int = 0,
    val cachedCallsCount: Int = 4,
    val fallbackCallsCount: Int = 0,
    val zeroPiiActive: Boolean = true,
    val piiItemsScrubbed: Int = 3
)

data class VoiceQueryResult(
    val transcript: String,
    val answer: String,
    val engineLabel: String,
    val latencyMs: Long,
    val isLiveApi: Boolean
)
