package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import com.example.viewmodel.ElderSheetType
import java.util.Locale

@Composable
fun ElderCareScreen(
    selectedLanguage: AppLanguage,
    pillSlots: List<ElderPillSlot>,
    caregiverSync: CaregiverSyncState,
    activeSheet: ElderSheetType,
    stripScanResult: String,
    onLanguageChange: (AppLanguage) -> Unit,
    onOpenSheet: (ElderSheetType) -> Unit,
    onTogglePillTaken: (String) -> Unit,
    onSimulateStripScan: (ElderPillSlot) -> Unit,
    onTriggerAutoRefill: (String) -> Unit,
    onOpenAddMedicine: () -> Unit = {},
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
            }
        }
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakText(text: String) {
        if (ttsReady) {
            val locale = Locale.forLanguageTag(selectedLanguage.localeCode)
            tts.language = locale
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "medmesh_elder_tts")
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High-Visibility Language Bar (72dp touch height)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ELDER CARE • VOICE-FIRST MODE",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                    color = ElderGold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AppLanguage.entries) { lang ->
                        val selected = selectedLanguage == lang
                        Surface(
                            onClick = { onLanguageChange(lang) },
                            modifier = Modifier.heightIn(min = 56.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) ElderGold else ElevatedSurface,
                            border = BorderStroke(2.dp, if (selected) ElderGold else SubtleBorder)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            ) {
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                                    color = if (selected) ObsidianCanvas else TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Giant Tile 1: Point & Speak Strip Reader
        item {
            ElderGiantTile(
                title = "1. Point & Speak Strip Reader",
                subtitle = "Reads strip aloud in ${selectedLanguage.nativeName}",
                icon = Icons.Filled.RecordVoiceOver,
                accentColor = ElderGold,
                testTag = "elder_tile_strip_reader",
                onClick = {
                    onOpenSheet(ElderSheetType.STRIP_READER)
                    speakText(stripScanResult)
                }
            )
        }

        // Giant Tile 2: Visual Sun-and-Moon Pill Schedule
        item {
            val takenCount = pillSlots.count { it.taken }
            ElderGiantTile(
                title = "2. Sun & Moon Pill Chart",
                subtitle = "$takenCount of ${pillSlots.size} pills taken today • Tap to mark",
                icon = Icons.Filled.WbSunny,
                accentColor = BioluminescentEmerald,
                testTag = "elder_tile_pill_chart",
                onClick = { onOpenSheet(ElderSheetType.PILL_SCHEDULE) }
            )
        }

        // Giant Tile 3: Caregiver Remote Sync & Split-Bill Wallet
        item {
            val lowStockSlot = pillSlots.firstOrNull { it.tabletsRemaining < 3 }
            ElderGiantTile(
                title = "3. Family Caregiver & Wallet",
                subtitle = "${caregiverSync.caregiverName} • ₹${caregiverSync.sharedWalletBalanceRs} Balance" +
                    if (lowStockSlot != null) " • LOW: ${lowStockSlot.pillName}" else "",
                icon = Icons.Filled.FamilyRestroom,
                accentColor = ElectricCyan,
                testTag = "elder_tile_caregiver",
                onClick = { onOpenSheet(ElderSheetType.CAREGIVER_SYNC) }
            )
        }

        // Giant Tile 4: One-Tap SOS & Pharmacist Call
        item {
            ElderGiantTile(
                title = "4. ONE-TAP SOS & CALL",
                subtitle = "Emergency alert to Family + 24x7 Pharmacist",
                icon = Icons.Filled.Emergency,
                accentColor = CrimsonCoral,
                containerColor = CrimsonDim,
                testTag = "elder_tile_sos",
                onClick = { onOpenSheet(ElderSheetType.SOS_CALL) }
            )
        }

        // Giant Tile 5: Add Medicine to Daily Pill Chart
        item {
            ElderGiantTile(
                title = "5. + Add Medicine to Chart",
                subtitle = "Add a new pill to Morning, Afternoon, Evening or Night",
                icon = Icons.Filled.Medication,
                accentColor = BioluminescentEmerald,
                testTag = "elder_tile_add_medicine",
                onClick = onOpenAddMedicine
            )
        }
    }

    // Interactive Giant Sheet for the 4 Tiles
    if (activeSheet != ElderSheetType.NONE) {
        @OptIn(ExperimentalMaterial3Api::class)
        ModalBottomSheet(
            onDismissRequest = { onOpenSheet(ElderSheetType.NONE) },
            containerColor = ElevatedSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeSheet) {
                    ElderSheetType.STRIP_READER -> {
                        Text("Point & Speak Strip Reader", style = MaterialTheme.typography.headlineSmall, color = ElderGold)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceGlass,
                            border = BorderStroke(2.dp, ElderGold)
                        ) {
                            Text(
                                text = stripScanResult,
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp, lineHeight = 28.sp),
                                color = TextPrimary,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                        Text("Tap a strip below to scan & speak:", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                        pillSlots.forEach { slot ->
                            Button(
                                onClick = {
                                    onSimulateStripScan(slot)
                                    val spoken = slot.instructionsByLang[selectedLanguage]
                                        ?: slot.instructionsByLang[AppLanguage.ENGLISH].orEmpty()
                                    speakText(spoken)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 72.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElderGold, contentColor = ObsidianCanvas)
                            ) {
                                Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(slot.pillName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    ElderSheetType.PILL_SCHEDULE -> {
                        Text("Sun & Moon Pill Schedule", style = MaterialTheme.typography.headlineSmall, color = BioluminescentEmerald)
                        pillSlots.forEach { slot ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SurfaceGlass,
                                border = BorderStroke(
                                    2.dp,
                                    if (slot.taken) BioluminescentEmerald else if (slot.tabletsRemaining < 3) CrimsonCoral else ElderGold.copy(alpha = 0.5f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    PillShapeGraphic(color = Color(slot.pillColorHex), shape = slot.pillShape)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${slot.period.label} • ${slot.period.timeHint}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ElderGold
                                        )
                                        Text(slot.pillName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(
                                            text = "${slot.dosage} • ${slot.tabletsRemaining} left",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (slot.tabletsRemaining < 3) CrimsonCoral else TextSecondary
                                        )
                                    }
                                    Button(
                                        onClick = { onTogglePillTaken(slot.id) },
                                        modifier = Modifier.heightIn(min = 72.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (slot.taken) EmeraldDim else BioluminescentEmerald,
                                            contentColor = if (slot.taken) BioluminescentEmerald else ObsidianCanvas
                                        )
                                    ) {
                                        Text(
                                            text = if (slot.taken) "TAKEN ✓" else "MARK TAKEN",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    ElderSheetType.CAREGIVER_SYNC -> {
                        Text("Caregiver Sync & Sibling Wallet", style = MaterialTheme.typography.headlineSmall, color = ElectricCyan)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceGlass,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(caregiverSync.caregiverName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(caregiverSync.lastSyncedText, style = MaterialTheme.typography.bodyMedium, color = BioluminescentEmerald)
                                Text(
                                    text = "Missed-Dose Escalation: ${if (caregiverSync.missedDoseEscalationActive) "ACTIVE (Alerts Aarav after 30m)" else "Paused"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ElderGold
                                )
                                Text(
                                    text = "Shared Wallet: ₹${caregiverSync.sharedWalletBalanceRs}",
                                    style = TabularNumberStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                                )
                                Text(caregiverSync.siblingSplitSummary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }

                        val lowPill = pillSlots.firstOrNull { it.tabletsRemaining < 3 }
                        if (lowPill != null) {
                            Button(
                                onClick = {
                                    onTriggerAutoRefill(lowPill.pillName)
                                    onOpenSheet(ElderSheetType.NONE)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 72.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElderGold, contentColor = ObsidianCanvas)
                            ) {
                                Text(
                                    text = "AUTO-REFILL ${lowPill.pillName.uppercase()} (${lowPill.tabletsRemaining} LEFT)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }

                    ElderSheetType.SOS_CALL -> {
                        Text("EMERGENCY SOS & PHARMACIST", style = MaterialTheme.typography.headlineSmall, color = CrimsonCoral)
                        Text(
                            text = "Tap below to send your GPS & Emergency Medical Card to Aarav & Priya and dial 108 / 24x7 Apollo Pharmacist.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                        Button(
                            onClick = {
                                onNotify("SOS Alert sent to Family Caregivers & Apollo 24x7!")
                                onOpenSheet(ElderSheetType.NONE)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 72.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonCoral, contentColor = TextPrimary)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("TRIGGER FAMILY SOS ALERT", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))
                                context.startActivity(dial)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 72.dp),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(2.dp, ElderGold)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, tint = ElderGold, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("DIAL EMERGENCY / PHARMACIST", color = ElderGold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    ElderSheetType.NONE -> Unit
                }
            }
        }
    }
}

@Composable
private fun ElderGiantTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    containerColor: Color = ElevatedSurface,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(2.dp, accentColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(16.dp),
                color = accentColor.copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(36.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                    color = accentColor
                )
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = accentColor, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
private fun PillShapeGraphic(color: Color, shape: PillShape) {
    Canvas(modifier = Modifier.size(44.dp)) {
        val w = size.width
        val h = size.height
        when (shape) {
            PillShape.ROUND -> drawCircle(color = color, radius = w * 0.36f)
            PillShape.HALF_TAB -> {
                drawCircle(color = color, radius = w * 0.34f)
                drawLine(
                    color = ObsidianCanvas,
                    start = Offset(w * 0.2f, h * 0.5f),
                    end = Offset(w * 0.8f, h * 0.5f),
                    strokeWidth = 4f
                )
            }
            PillShape.OVAL -> drawRoundRect(
                color = color,
                topLeft = Offset(w * 0.1f, h * 0.26f),
                size = Size(w * 0.8f, h * 0.48f),
                cornerRadius = CornerRadius(h * 0.24f, h * 0.24f)
            )
            PillShape.CAPSULE -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.12f, h * 0.25f),
                    size = Size(w * 0.76f, h * 0.5f),
                    cornerRadius = CornerRadius(h * 0.25f, h * 0.25f)
                )
                drawRoundRect(
                    color = TextPrimary.copy(alpha = 0.85f),
                    topLeft = Offset(w * 0.5f, h * 0.25f),
                    size = Size(w * 0.38f, h * 0.5f),
                    cornerRadius = CornerRadius(h * 0.25f, h * 0.25f)
                )
            }
        }
    }
}
