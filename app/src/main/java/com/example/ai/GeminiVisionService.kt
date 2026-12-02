package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.model.*
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiVisionService"

class GeminiVisionService {

    private val medicineSchema = Schema.obj(
        properties = mapOf(
            "brandName" to Schema.string(description = "Detected medicine brand name"),
            "saltComposition" to Schema.string(description = "Exact active pharmaceutical salt and strength"),
            "manufacturer" to Schema.string(description = "Manufacturer if visible or Unknown"),
            "brandPricePerTab" to Schema.double(description = "Estimated Indian MRP per tablet in INR"),
            "janAushadhiName" to Schema.string(description = "Equivalent Jan Aushadhi generic name"),
            "janAushadhiPerTab" to Schema.double(description = "Estimated Jan Aushadhi price per tablet in INR"),
            "topGenericName" to Schema.string(description = "Top branded generic equivalent in India"),
            "topGenericPerTab" to Schema.double(description = "Estimated top generic price per tablet in INR"),
            "englishSummary" to Schema.string(description = "Plain-language patient usage guide in English"),
            "hindiSummary" to Schema.string(description = "Plain-language summary in Hindi"),
            "gujaratiSummary" to Schema.string(description = "Plain-language summary in Gujarati"),
            "marathiSummary" to Schema.string(description = "Plain-language summary in Marathi"),
            "foodAlcoholClash" to Schema.string(description = "Food and alcohol interaction note"),
            "pregnancyNote" to Schema.string(description = "Pregnancy and lactation safety note"),
            "pediatricRule" to Schema.string(description = "Pediatric weight-based dosing caution"),
            "interactionTitle" to Schema.string(description = "Primary interaction check headline"),
            "interactionDetail" to Schema.string(description = "Interaction check against Telma 40, Glycomet 500, Ecosprin 75"),
            "interactionSeverity" to Schema.enumeration(listOf("SAFE", "CAUTION", "DANGER")),
            "doctorSwitchMessage" to Schema.string(description = "Polite WhatsApp message asking doctor to approve generic salt switch")
        )
    )

    private val labSchema = Schema.obj(
        properties = mapOf(
            "reportTitle" to Schema.string(description = "Lab report or discharge summary title"),
            "overallSummary" to Schema.string(description = "Plain-language overview highlighting out-of-range markers"),
            "markers" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(),
                        "value" to Schema.string(),
                        "unit" to Schema.string(),
                        "referenceRange" to Schema.string(),
                        "status" to Schema.enumeration(listOf("NORMAL", "HIGH", "LOW", "CRITICAL")),
                        "plainNote" to Schema.string()
                    )
                )
            ),
            "actionChecklist" to Schema.array(items = Schema.string())
        )
    )

    private val medicineModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = medicineSchema
            }
        )
    }

    private val labModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = labSchema
            }
        )
    }

    suspend fun analyzeMedicineImage(
        bitmap: Bitmap,
        activePills: List<String>
    ): Result<MedicineAnalysis> {
        val startMs = System.currentTimeMillis()
        return try {
            val scaled = scaleBitmapIfNeeded(bitmap)
            val prompt = """
                You are a clinical Indian pharmacist vision parser. Read this medicine strip, handwritten prescription, or GS1 batch QR photo.
                Extract the medicine brand, exact salt composition, Indian ₹/tablet MRP vs Jan Aushadhi & top generic prices, multilingual plain explanations (English, Hindi, Gujarati, Marathi), food/alcohol/pregnancy/pediatric safety, and check interactions against the patient's active pills: ${activePills.joinToString(", ")}.
                Never diagnose or instruct self-medication changes; include a respectful doctor generic-switch approval message.
            """.trimIndent()

            val response = withTimeout(60_000L) {
                medicineModel.generateContent(
                    content {
                        image(scaled)
                        text(prompt)
                    }
                )
            }
            val jsonText = response.text ?: throw IllegalStateException("Gemini Vision returned empty response.")
            val json = JSONObject(jsonText)
            val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)

            val severity = runCatching {
                AlertSeverity.valueOf(json.optString("interactionSeverity", "CAUTION"))
            }.getOrDefault(AlertSeverity.CAUTION)

            Result.success(
                MedicineAnalysis(
                    id = "vision_${System.currentTimeMillis()}",
                    brandName = json.getString("brandName"),
                    saltComposition = json.getString("saltComposition"),
                    manufacturer = json.optString("manufacturer", "Verified Indian Label"),
                    stripUnits = 10,
                    brandPricePerTab = json.optDouble("brandPricePerTab", 12.0),
                    janAushadhiName = json.optString("janAushadhiName", "Jan Aushadhi Equivalent"),
                    janAushadhiPerTab = json.optDouble("janAushadhiPerTab", 2.1),
                    topGenericName = json.optString("topGenericName", "Standard IP Generic"),
                    topGenericPerTab = json.optDouble("topGenericPerTab", 5.5),
                    defaultMonthlyTabs = 30,
                    explanationsByLang = mapOf(
                        AppLanguage.ENGLISH to json.getString("englishSummary"),
                        AppLanguage.HINDI to json.getString("hindiSummary"),
                        AppLanguage.GUJARATI to json.getString("gujaratiSummary"),
                        AppLanguage.MARATHI to json.getString("marathiSummary")
                    ),
                    duplicateSaltWarning = if (activePills.any { json.getString("saltComposition").contains(it.substringAfter("(").substringBefore(")"), ignoreCase = true) }) {
                        "Possible duplicate salt detected against your active pill list!"
                    } else null,
                    drugFoodAlcoholClash = json.getString("foodAlcoholClash"),
                    pregnancyLactationNote = json.getString("pregnancyNote"),
                    pediatricWeightRule = json.getString("pediatricRule"),
                    interactions = listOf(
                        InteractionCheck(
                            title = json.getString("interactionTitle"),
                            detail = json.getString("interactionDetail"),
                            severity = severity
                        )
                    ),
                    doctorSwitchCardText = json.getString("doctorSwitchMessage"),
                    aiEngineLabel = "Gemini 3.8 Flash Vision + Safeguard",
                    latencyMs = elapsed,
                    isLiveApi = true
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini Vision timed out", e)
            Result.failure(RuntimeException("Gemini Vision timed out after 60s. Please retry with a clearer photo."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini Vision medicine scan failed", e)
            Result.failure(e)
        }
    }

    suspend fun analyzeLabImageOrText(
        bitmap: Bitmap?,
        rawText: String?
    ): Result<LabReportAnalysis> {
        val startMs = System.currentTimeMillis()
        return try {
            val sanitized = PiiScrubber.scrub(rawText.orEmpty()).sanitizedText
            val prompt = """
                You are a clinical laboratory & discharge translator. Explain every biomarker in simple, reassuring plain language, flag out-of-range values (HIGH, LOW, CRITICAL, NORMAL), and provide a 3-item action checklist for the patient's doctor visit.
                ${if (sanitized.isNotBlank()) "Report Text:\n$sanitized" else "Read the attached lab report or discharge summary image."}
            """.trimIndent()

            val response = withTimeout(60_000L) {
                if (bitmap != null) {
                    val scaled = scaleBitmapIfNeeded(bitmap)
                    labModel.generateContent(
                        content {
                            image(scaled)
                            text(prompt)
                        }
                    )
                } else {
                    labModel.generateContent(prompt)
                }
            }
            val jsonText = response.text ?: throw IllegalStateException("Gemini Lab translator returned empty text.")
            val json = JSONObject(jsonText)
            val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)

            val markersArray = json.getJSONArray("markers")
            val markers = (0 until markersArray.length()).map { i ->
                val item = markersArray.getJSONObject(i)
                val status = runCatching {
                    MarkerStatus.valueOf(item.optString("status", "NORMAL"))
                }.getOrDefault(MarkerStatus.NORMAL)
                LabMarker(
                    name = item.getString("name"),
                    value = item.getString("value"),
                    unit = item.optString("unit", ""),
                    referenceRange = item.optString("referenceRange", ""),
                    status = status,
                    plainNote = item.getString("plainNote")
                )
            }

            val checklistArray = json.getJSONArray("actionChecklist")
            val checklist = (0 until checklistArray.length()).map { checklistArray.getString(it) }

            Result.success(
                LabReportAnalysis(
                    reportTitle = json.getString("reportTitle"),
                    overallSummary = json.getString("overallSummary"),
                    markers = markers,
                    actionChecklist = checklist,
                    engineLabel = "Gemini 3.8 Flash",
                    latencyMs = elapsed,
                    isLiveApi = true
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini Lab analysis timed out", e)
            Result.failure(RuntimeException("Lab analysis timed out after 60s."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini Lab analysis failed", e)
            Result.failure(e)
        }
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap): Bitmap {
        val maxDim = 1280
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        return Bitmap.createScaledBitmap(bitmap, (w * ratio).toInt().coerceAtLeast(1), (h * ratio).toInt().coerceAtLeast(1), true)
    }
}
