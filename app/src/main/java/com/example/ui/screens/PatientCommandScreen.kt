package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MedMeshSeedData
import com.example.model.AlertSeverity
import com.example.model.MedicineAnalysis
import com.example.model.OutbreakAlert
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun PatientCommandScreen(
    activePills: List<String>,
    outbreakAlerts: List<OutbreakAlert>,
    globalAnnouncement: String = "",
    isAdmin: Boolean = false,
    onOpenAdminConsole: () -> Unit = {},
    onOpenAddMedicine: () -> Unit = {},
    onOpenScanner: () -> Unit,
    onOpenMesh: () -> Unit,
    onOpenVoiceAsk: () -> Unit,
    onSwitchToElderCare: () -> Unit,
    onSelectPreset: (MedicineAnalysis) -> Unit,
    onOpenDoctorPrep: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (globalAnnouncement.isNotBlank()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = AmberDim,
                    border = BorderStroke(1.dp, ElderGold.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = "Admin Announcement",
                            tint = ElderGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "ADMIN BROADCAST",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ElderGold
                            )
                            Text(
                                text = globalAnnouncement,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Hero Command Banner with custom radar mesh art
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_medmesh_hero),
                    contentDescription = "MedMesh Hyperlocal Health Mesh Radar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianCanvas.copy(alpha = 0.28f),
                                    ObsidianCanvas.copy(alpha = 0.92f)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldDim.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, BioluminescentEmerald)
                        ) {
                            Text(
                                text = "5 CHEMISTS ACTIVE • 30M LOCK READY",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BioluminescentEmerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "Community Health & Medicine Mesh",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Instant generic price X-ray, live 5 km SOS stock-pings & zero-PII clinical safety.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                Surface(
                    onClick = onOpenAdminConsole,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_admin_console_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = AmberDim,
                    border = BorderStroke(1.dp, ElderGold.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Admin Console",
                                tint = ElderGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "ADMIN CONSOLE • ADD & MANAGE USERS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ElderGold
                                )
                                Text(
                                    text = "Tap to create users, manage Admin Refs & app controls",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = ElderGold)
                    }
                }
            }
        }

        // 4 Quick-Action Hero Tiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "COMMAND ACTIONS",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Scan Strip / Rx",
                        subtitle = "Gemini Vision + X-Ray",
                        icon = Icons.Filled.DocumentScanner,
                        accent = ElectricCyan,
                        testTag = "cmd_scan_button",
                        onClick = onOpenScanner,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = "5 km SOS Ping",
                        subtitle = "30m Chemist Lock",
                        icon = Icons.Filled.Radar,
                        accent = BioluminescentEmerald,
                        testTag = "cmd_sos_ping_button",
                        onClick = onOpenMesh,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Voice Ask (Groq)",
                        subtitle = "Whisper + 20B Fast",
                        icon = Icons.Filled.Mic,
                        accent = ClinicalAmber,
                        testTag = "cmd_voice_ask_button",
                        onClick = onOpenVoiceAsk,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = "Care Mode",
                        subtitle = "72dp Voice-First UI",
                        icon = Icons.Filled.AccessibilityNew,
                        accent = ElderGold,
                        testTag = "cmd_care_mode_button",
                        onClick = onSwitchToElderCare,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Live Neighborhood Outbreak Radar Banner
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LIVE NEIGHBORHOOD OUTBREAK RADAR",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextSecondary
                    )
                    Text(
                        text = "Anonymized Pin-Code Mesh",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(outbreakAlerts, key = { it.id }) { alert ->
                        val accent = when (alert.severity) {
                            AlertSeverity.DANGER -> CrimsonCoral
                            AlertSeverity.CAUTION -> ClinicalAmber
                            AlertSeverity.SAFE -> BioluminescentEmerald
                        }
                        Surface(
                            modifier = Modifier.width(296.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = ElevatedSurface,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = when (alert.severity) {
                                            AlertSeverity.SAFE -> Icons.Filled.VolunteerActivism
                                            else -> Icons.Filled.WarningAmber
                                        },
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${alert.tag} • ${alert.pinCode}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                }
                                Text(
                                    text = alert.headline,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = alert.detail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Instant Generic Price-Gap X-Ray Presets
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "INSTANT GENERIC X-RAY PRESETS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan
                        )
                        Text(
                            text = "Compare Brand vs. Jan Aushadhi ₹/tablet",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricCyan)
                }
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MedMeshSeedData.presetMedicines.forEach { med ->
                        Surface(
                            onClick = { onSelectPreset(med) },
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceGlass,
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(med.brandName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        med.saltComposition,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Save ${med.savingsPercent()}%",
                                        style = TabularNumberStyle.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BioluminescentEmerald
                                        )
                                    )
                                    Text(
                                        text = "₹${med.brandPricePerTab} → ₹${med.janAushadhiPerTab}/tab",
                                        style = TabularNumberStyle.copy(fontSize = 11.sp, color = TextSecondary)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Daily Pill Profile + Add Medicine + 1-Page Doctor Prep
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ACTIVE INTERACTION GUARD PROFILE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BioluminescentEmerald
                            )
                            Text(
                                text = activePills.joinToString(" • "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenAddMedicine,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("home_add_medicine_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BioluminescentEmerald,
                                contentColor = ObsidianCanvas
                            )
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Medicine", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenDoctorPrep,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ElectricCyan)
                        ) {
                            Text("1-Page Prep", color = ElectricCyan)
                        }
                    }
                }
            }
        }

        // Home Page Author Footer
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                shape = RoundedCornerShape(14.dp),
                color = SurfaceGlass,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Text(
                    text = "Created By Pritam Jana 12 A",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ElectricCyan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 96.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = ElevatedSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
