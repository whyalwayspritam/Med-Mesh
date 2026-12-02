package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MedMeshSeedData
import com.example.model.*
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import com.example.viewmodel.AiLoadState
import com.example.viewmodel.ScannerSubTab
import kotlin.math.roundToInt

@Composable
fun PatientScannerScreen(
    subTab: ScannerSubTab,
    medicineQuery: String,
    selectedPhotoUri: Uri?,
    monthlyTabsCount: Int,
    selectedLanguage: AppLanguage,
    medicineState: AiLoadState<MedicineAnalysis>,
    labInputText: String,
    labState: AiLoadState<LabReportAnalysis>,
    onSubTabChange: (ScannerSubTab) -> Unit,
    onQueryChange: (String) -> Unit,
    onAnalyzeMedicine: (String) -> Unit,
    onSelectPreset: (MedicineAnalysis) -> Unit,
    onPhotoPicked: (Uri, android.graphics.Bitmap) -> Unit,
    onMonthlyTabsChange: (Int) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onLabInputChange: (String) -> Unit,
    onTranslateLabText: () -> Unit,
    onAddScannedMedicine: (MedicineAnalysis) -> Unit = {},
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()?.let { bitmap ->
                onPhotoPicked(uri, bitmap)
            } ?: onNotify("Unable to decode image file.")
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Sub-Tab Switcher: Medicine & Generic X-Ray vs Lab Report Translator
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScannerTabChip(
                    label = "Medicine & Generic X-Ray",
                    selected = subTab == ScannerSubTab.MEDICINE_XRAY,
                    onClick = { onSubTabChange(ScannerSubTab.MEDICINE_XRAY) },
                    modifier = Modifier.weight(1f)
                )
                ScannerTabChip(
                    label = "Lab & Discharge AI",
                    selected = subTab == ScannerSubTab.LAB_TRANSLATOR,
                    onClick = { onSubTabChange(ScannerSubTab.LAB_TRANSLATOR) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Photo Upload + Input Card
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (subTab == ScannerSubTab.MEDICINE_XRAY)
                                "GEMINI 3.8 FLASH + GROQ X-RAY"
                            else
                                "LAB REPORT & DISCHARGE TRANSLATOR",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan
                        )
                        Text(
                            text = if (subTab == ScannerSubTab.MEDICINE_XRAY)
                                "Scan Rx photo, strip, QR code or enter brand"
                            else
                                "Upload blood report photo or paste values",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("scanner_photo_button"),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = CyanDim,
                            contentColor = ElectricCyan
                        )
                    ) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = "Pick photo", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Photo")
                    }
                }

                if (selectedPhotoUri != null) {
                    Spacer(Modifier.height(10.dp))
                    AsyncImage(
                        model = selectedPhotoUri,
                        contentDescription = "Uploaded prescription or lab photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(Modifier.height(12.dp))

                if (subTab == ScannerSubTab.MEDICINE_XRAY) {
                    OutlinedTextField(
                        value = medicineQuery,
                        onValueChange = onQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("medicine_query_input"),
                        label = { Text("Enter medicine name or strip text (e.g. Rosuvas 10)") },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(
                                onClick = { onAnalyzeMedicine(medicineQuery) },
                                modifier = Modifier.testTag("analyze_medicine_button")
                            ) {
                                Icon(Icons.Filled.Search, contentDescription = "Analyze", tint = BioluminescentEmerald)
                            }
                        }
                    )

                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MedMeshSeedData.presetMedicines, key = { it.id }) { preset ->
                            FilterChip(
                                selected = (medicineState as? AiLoadState.Success)?.data?.id == preset.id,
                                onClick = { onSelectPreset(preset) },
                                label = { Text(preset.brandName.substringBefore(" Tablet").substringBefore(" Capsule")) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldDim,
                                    selectedLabelColor = BioluminescentEmerald
                                )
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = labInputText,
                        onValueChange = onLabInputChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 110.dp),
                        label = { Text("Paste blood test or discharge summary") }
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onTranslateLabText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("translate_lab_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = ObsidianCanvas
                        )
                    ) {
                        Icon(Icons.Filled.Biotech, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Translate Biomarkers in Plain Language", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Results Section
        if (subTab == ScannerSubTab.MEDICINE_XRAY) {
            when (medicineState) {
                is AiLoadState.Loading -> {
                    item {
                        GlassCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(24.dp))
                                Text("Running Groq 20B + 120B Generic X-Ray & Safeguard...", color = TextPrimary)
                            }
                        }
                    }
                }
                is AiLoadState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CrimsonDim,
                            border = BorderStroke(1.dp, CrimsonCoral)
                        ) {
                            Text(
                                text = medicineState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                is AiLoadState.Success -> {
                    val med = medicineState.data

                    // Price-Gap X-Ray & Annual Savings Calculator
                    item {
                        GlassCard(borderColor = BioluminescentEmerald.copy(alpha = 0.45f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "GENERIC PRICE-GAP X-RAY",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = BioluminescentEmerald
                                    )
                                    Text(med.brandName, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                                    Text(med.saltComposition, style = MaterialTheme.typography.bodyMedium, color = ElectricCyan)
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = EmeraldDim,
                                    border = BorderStroke(1.dp, BioluminescentEmerald)
                                ) {
                                    Text(
                                        text = "-${med.savingsPercent()}% COST",
                                        style = TabularNumberStyle.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BioluminescentEmerald
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            PriceBarRow(
                                label = "Prescribed Brand (${med.manufacturer})",
                                pricePerTab = med.brandPricePerTab,
                                maxPrice = med.brandPricePerTab,
                                barColor = CrimsonCoral
                            )
                            Spacer(Modifier.height(8.dp))
                            PriceBarRow(
                                label = "Top Generic (${med.topGenericName})",
                                pricePerTab = med.topGenericPerTab,
                                maxPrice = med.brandPricePerTab,
                                barColor = ClinicalAmber
                            )
                            Spacer(Modifier.height(8.dp))
                            PriceBarRow(
                                label = med.janAushadhiName,
                                pricePerTab = med.janAushadhiPerTab,
                                maxPrice = med.brandPricePerTab,
                                barColor = BioluminescentEmerald
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = SubtleBorder)

                            val annualSavings = med.annualSavingsVsJanAushadhi(monthlyTabsCount).roundToInt()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("ANNUAL SAVINGS CALCULATOR", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text(
                                        text = "$monthlyTabsCount tablets / month",
                                        style = TabularNumberStyle.copy(fontSize = 13.sp, color = TextPrimary)
                                    )
                                }
                                Text(
                                    text = "₹$annualSavings / yr",
                                    style = TabularNumberStyle.copy(
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BioluminescentEmerald
                                    )
                                )
                            }
                            Slider(
                                value = monthlyTabsCount.toFloat(),
                                onValueChange = { onMonthlyTabsChange(it.roundToInt()) },
                                valueRange = 5f..90f,
                                colors = SliderDefaults.colors(
                                    thumbColor = BioluminescentEmerald,
                                    activeTrackColor = BioluminescentEmerald
                                )
                            )

                            // One-Tap Doctor Generic-Switch Card
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceGlass,
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "ONE-TAP DOCTOR GENERIC-SWITCH CARD",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ElectricCyan
                                    )
                                    Text(
                                        text = med.doctorSwitchCardText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("MedMesh Switch Card", med.doctorSwitchCardText))
                                                onNotify("Doctor Generic-Switch Card copied!")
                                            },
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Copy Card")
                                        }
                                        Button(
                                            onClick = {
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, med.doctorSwitchCardText)
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, "Send to Doctor"))
                                            },
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = BioluminescentEmerald,
                                                contentColor = ObsidianCanvas
                                            )
                                        ) {
                                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("WhatsApp / Share", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onAddScannedMedicine(med) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("scanner_add_medicine_button"),
                                        border = BorderStroke(1.dp, BioluminescentEmerald)
                                    ) {
                                        Icon(Icons.Filled.Medication, contentDescription = null, tint = BioluminescentEmerald, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Add '${med.brandName}' to My Medicines", color = BioluminescentEmerald, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Multilingual Usage & Safety Guardrails
                    item {
                        GlassCard {
                            Text(
                                text = "MULTILINGUAL SUMMARY • ${med.aiEngineLabel} (${med.latencyMs}ms)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ElectricCyan
                            )
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(AppLanguage.entries) { lang ->
                                    FilterChip(
                                        selected = selectedLanguage == lang,
                                        onClick = { onLanguageChange(lang) },
                                        label = { Text(lang.nativeName) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = med.explanationsByLang[selectedLanguage]
                                    ?: med.explanationsByLang[AppLanguage.ENGLISH].orEmpty(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )

                            med.duplicateSaltWarning?.let { dupWarn ->
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CrimsonDim,
                                    border = BorderStroke(1.dp, CrimsonCoral)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = CrimsonCoral)
                                        Text(dupWarn, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    }
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = SubtleBorder)

                            Text(
                                text = "SAFETY & INTERACTION GUARD (gpt-oss-120b)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ClinicalAmber
                            )
                            Spacer(Modifier.height(8.dp))
                            med.interactions.forEach { check ->
                                val color = when (check.severity) {
                                    AlertSeverity.DANGER -> CrimsonCoral
                                    AlertSeverity.CAUTION -> ClinicalAmber
                                    AlertSeverity.SAFE -> BioluminescentEmerald
                                }
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.Shield, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                                    Column {
                                        Text(check.title, style = MaterialTheme.typography.titleSmall, color = color)
                                        Text(check.detail, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            SafetyLine("Food & Alcohol", med.drugFoodAlcoholClash)
                            SafetyLine("Pregnancy & Lactation", med.pregnancyLactationNote)
                            SafetyLine("Pediatric Weight Rule", med.pediatricWeightRule)

                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = EmeraldDim,
                                border = BorderStroke(1.dp, BioluminescentEmerald)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = BioluminescentEmerald, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = med.safeguardBadge,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BioluminescentEmerald
                                    )
                                }
                            }
                        }
                    }
                }
                AiLoadState.Idle -> Unit
            }
        } else {
            // Lab Report & Discharge Translator Results
            when (labState) {
                is AiLoadState.Loading -> {
                    item {
                        GlassCard {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(24.dp))
                                Text("Translating biomarkers via Gemini 3.8 Flash...", color = TextPrimary)
                            }
                        }
                    }
                }
                is AiLoadState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CrimsonDim,
                            border = BorderStroke(1.dp, CrimsonCoral)
                        ) {
                            Text(labState.message, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.padding(14.dp))
                        }
                    }
                }
                is AiLoadState.Success -> {
                    val report = labState.data
                    item {
                        GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                            Text(report.reportTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = "${report.engineLabel} • ${report.latencyMs}ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(report.overallSummary, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                        }
                    }
                    items(report.markers) { marker ->
                        val statusColor = when (marker.status) {
                            MarkerStatus.CRITICAL, MarkerStatus.HIGH -> CrimsonCoral
                            MarkerStatus.LOW -> ClinicalAmber
                            MarkerStatus.NORMAL -> BioluminescentEmerald
                        }
                        GlassCard(borderColor = statusColor.copy(alpha = 0.45f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(marker.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("Ref: ${marker.referenceRange}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${marker.value} ${marker.unit}",
                                        style = TabularNumberStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = statusColor)
                                    )
                                    Text(marker.status.name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = statusColor)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(marker.plainNote, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                    item {
                        GlassCard {
                            Text("DOCTOR VISIT ACTION CHECKLIST", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BioluminescentEmerald)
                            Spacer(Modifier.height(6.dp))
                            report.actionChecklist.forEach { step ->
                                Text("• $step", style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }
                }
                AiLoadState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun ScannerTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ElectricCyan else ElevatedSurface,
        border = BorderStroke(1.dp, if (selected) ElectricCyan else SubtleBorder)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (selected) ObsidianCanvas else TextSecondary
            )
        }
    }
}

@Composable
private fun PriceBarRow(
    label: String,
    pricePerTab: Double,
    maxPrice: Double,
    barColor: Color
) {
    val fraction = if (maxPrice > 0) (pricePerTab / maxPrice).toFloat().coerceIn(0.08f, 1f) else 0.5f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.weight(1f))
            Text(
                text = "₹${String.format("%.2f", pricePerTab)}/tab",
                style = TabularNumberStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = barColor)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SurfaceGlass)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun SafetyLine(title: String, detail: String) {
    Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}
