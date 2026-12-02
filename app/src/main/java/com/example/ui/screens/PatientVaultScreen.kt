package com.example.ui.screens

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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MedMeshSeedData
import com.example.model.*
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun PatientVaultScreen(
    cabinetItems: List<CabinetItem>,
    vitals: List<VitalRecord>,
    selectedHerb: String,
    showDoctorPrep: Boolean,
    showEmergencyCard: Boolean,
    showPharmacistChat: Boolean,
    showLabBooking: Boolean,
    showAbhaSync: Boolean,
    onOpenAddMedicine: () -> Unit,
    onDeleteCustomMedicine: (String) -> Unit,
    onDonateItem: (String) -> Unit,
    onLogVital: (String, String, String) -> Unit,
    onSelectHerb: (String) -> Unit,
    onSetDoctorPrep: (Boolean) -> Unit,
    onSetEmergencyCard: (Boolean) -> Unit,
    onSetPharmacistChat: (Boolean) -> Unit,
    onSetLabBooking: (Boolean) -> Unit,
    onSetAbhaSync: (Boolean) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var bpInput by remember { mutableStateOf("126/80") }
    var sugarInput by remember { mutableStateOf("110") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Home First-Aid & Expiry Vault
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HOME CABINET & EXPIRY VAULT",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextSecondary
                    )
                    Text("CDSCO Recall Guard ON", style = MaterialTheme.typography.labelSmall, color = BioluminescentEmerald)
                }
                Button(
                    onClick = onOpenAddMedicine,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("vault_add_medicine_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BioluminescentEmerald,
                        contentColor = ObsidianCanvas
                    )
                ) {
                    Icon(Icons.Filled.Medication, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("+ Add Medicine to Cabinet & Schedule", fontWeight = FontWeight.Bold)
                }
            }
        }

        items(cabinetItems, key = { it.id }) { item ->
            val expiryWarning = item.daysToExpiry <= 30
            val borderColor = when {
                item.cdscoRecallAlert != null -> CrimsonCoral
                expiryWarning -> ClinicalAmber
                item.isCustom -> BioluminescentEmerald.copy(alpha = 0.6f)
                else -> SubtleBorder
            }

            GlassCard(borderColor = borderColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            if (item.isCustom) {
                                Text(
                                    text = "Added",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ElectricCyan
                                )
                            }
                        }
                        Text(
                            text = "${item.salt} • ${item.tabletsLeft}/${item.totalTablets} units left",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (expiryWarning) AmberDim else EmeraldDim
                        ) {
                            Text(
                                text = "${item.daysToExpiry}d to expiry",
                                style = TabularNumberStyle.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (expiryWarning) ClinicalAmber else BioluminescentEmerald
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        if (item.isCustom) {
                            IconButton(
                                onClick = { onDeleteCustomMedicine(item.id) },
                                modifier = Modifier.testTag("delete_med_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Remove Medicine",
                                    tint = CrimsonCoral
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(item.storageRule, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

                item.cdscoRecallAlert?.let { recall ->
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CrimsonDim,
                        border = BorderStroke(1.dp, CrimsonCoral)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.GppBad, contentDescription = null, tint = CrimsonCoral)
                            Text(recall, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }
                }

                if (item.ngoEligible) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { if (!item.donated) onDonateItem(item.id) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        enabled = !item.donated
                    ) {
                        Icon(Icons.Filled.VolunteerActivism, contentDescription = null, tint = BioluminescentEmerald, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (item.donated) "NGO Pickup Scheduled (Uday MedBank)" else "Donate Unused Strip to NGO",
                            color = BioluminescentEmerald
                        )
                    }
                }
            }
        }

        // Chronic Vitals & 1-Page Doctor Visit Prep
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CHRONIC VITALS & DOCTOR PREP", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ElectricCyan)
                        Text("BP, Fasting Sugar, Inhaler & Thyroid Timers", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                    Button(
                        onClick = { onSetDoctorPrep(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianCanvas)
                    ) {
                        Text("1-Page Prep", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(10.dp))
                vitals.take(4).forEach { v ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(v.label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Text(v.timestamp, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Text(
                            text = "${v.value} ${v.unit}",
                            style = TabularNumberStyle.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (v.status == AlertSeverity.CAUTION) ClinicalAmber else BioluminescentEmerald
                            )
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SubtleBorder)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = bpInput,
                        onValueChange = { bpInput = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("BP mmHg") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = sugarInput,
                        onValueChange = { sugarInput = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Sugar mg/dL") },
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            onLogVital("Blood Pressure", bpInput, "mmHg")
                            onLogVital("Fasting Sugar", sugarInput, "mg/dL")
                        },
                        modifier = Modifier.heightIn(min = 52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BioluminescentEmerald, contentColor = ObsidianCanvas)
                    ) {
                        Text("Log", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Ayurvedic Herb-Drug Interaction Checker
        item {
            val interaction = MedMeshSeedData.ayurvedicInteractions[selectedHerb]
            GlassCard {
                Text("AYURVEDIC HERB–DRUG INTERACTION CHECKER", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ClinicalAmber)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MedMeshSeedData.ayurvedicInteractions.keys.toList()) { herb ->
                        FilterChip(
                            selected = selectedHerb == herb,
                            onClick = { onSelectHerb(herb) },
                            label = { Text(herb) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                interaction?.let { check ->
                    val accent = when (check.severity) {
                        AlertSeverity.DANGER -> CrimsonCoral
                        AlertSeverity.CAUTION -> ClinicalAmber
                        AlertSeverity.SAFE -> BioluminescentEmerald
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceGlass,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(check.title, style = MaterialTheme.typography.titleSmall, color = accent)
                            Spacer(Modifier.height(4.dp))
                            Text(check.detail, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Ecosystem Connectors
        item {
            Text(
                text = "ECOSYSTEM CONNECTORS",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = TextSecondary
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EcosystemCard(
                        title = "2-Min Pharmacist",
                        subtitle = "Live Rx consult",
                        icon = Icons.Filled.Chat,
                        accent = BioluminescentEmerald,
                        onClick = { onSetPharmacistChat(true) },
                        modifier = Modifier.weight(1f)
                    )
                    EcosystemCard(
                        title = "Home Blood Test",
                        subtitle = "6:30 AM Phlebotomist",
                        icon = Icons.Filled.Bloodtype,
                        accent = ElectricCyan,
                        onClick = { onSetLabBooking(true) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EcosystemCard(
                        title = "ABHA Health ID",
                        subtitle = "14-digit Ayushman sync",
                        icon = Icons.Filled.QrCode2,
                        accent = ClinicalAmber,
                        onClick = { onSetAbhaSync(true) },
                        modifier = Modifier.weight(1f)
                    )
                    EcosystemCard(
                        title = "Emergency Card",
                        subtitle = "Lock-screen ICE profile",
                        icon = Icons.Filled.MedicalInformation,
                        accent = CrimsonCoral,
                        onClick = { onSetEmergencyCard(true) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showDoctorPrep) {
        AlertDialog(
            onDismissRequest = { onSetDoctorPrep(false) },
            containerColor = ElevatedSurface,
            title = { Text("1-Page Doctor Visit Prep", color = ElectricCyan) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Active Regimen: Telma 40, Glycomet 500, Ecosprin 75", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text("Latest Vitals: ${vitals.take(2).joinToString(" | ") { "${it.label}: ${it.value} ${it.unit}" }}", style = MaterialTheme.typography.bodyMedium, color = BioluminescentEmerald)
                    Text("Lab Flags: HbA1c 6.9% (High), LDL 144 mg/dL (High), Hb 11.2 g/dL (Low)", style = MaterialTheme.typography.bodyMedium, color = ClinicalAmber)
                    Text("Doctor Ask: Approve Jan Aushadhi Telmisartan 40 generic switch.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSetDoctorPrep(false)
                    onNotify("1-Page Doctor Summary ready to share!")
                }) { Text("Done") }
            }
        )
    }

    if (showEmergencyCard) {
        AlertDialog(
            onDismissRequest = { onSetEmergencyCard(false) },
            containerColor = ElevatedSurface,
            title = { Text("Emergency Lock-Screen Card", color = CrimsonCoral) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Blood Group: B+ Positive", style = MaterialTheme.typography.titleMedium, color = CrimsonCoral)
                    Text("Critical Allergy: Penicillin / Sulfa Rash", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text("Daily Meds: Telmisartan 40, Metformin 500, Aspirin 75", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text("ICE Contact: Aarav (Caregiver Mesh Linked)", style = MaterialTheme.typography.bodyMedium, color = ElectricCyan)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSetEmergencyCard(false)
                    onNotify("Lock-screen ICE Medical Card pinned!")
                }) { Text("Pin Card") }
            }
        )
    }

    if (showPharmacistChat) {
        AlertDialog(
            onDismissRequest = { onSetPharmacistChat(false) },
            containerColor = ElevatedSurface,
            title = { Text("2-Minute Pharmacist Connect", color = BioluminescentEmerald) },
            text = {
                Text("RPh. Kavita Sharma (Apollo MedPoint #400050) is online. Average connect time: 48 seconds for salt verification & missed-dose advice.", color = TextPrimary)
            },
            confirmButton = {
                Button(onClick = {
                    onSetPharmacistChat(false)
                    onNotify("Connected with RPh. Kavita Sharma!")
                }) { Text("Start Consult") }
            }
        )
    }

    if (showLabBooking) {
        AlertDialog(
            onDismissRequest = { onSetLabBooking(false) },
            containerColor = ElevatedSurface,
            title = { Text("Home Blood-Sample Booking", color = ElectricCyan) },
            text = {
                Text("NABL Certified Phlebotomist slot: Tomorrow 6:45 AM – 7:15 AM (Fasting HbA1c + Lipid + CBC • ₹599).", color = TextPrimary)
            },
            confirmButton = {
                Button(onClick = {
                    onSetLabBooking(false)
                    onNotify("6:45 AM home sample collection booked!")
                }) { Text("Confirm Slot") }
            }
        )
    }

    if (showAbhaSync) {
        AlertDialog(
            onDismissRequest = { onSetAbhaSync(false) },
            containerColor = ElevatedSurface,
            title = { Text("ABHA Health ID Sync", color = ClinicalAmber) },
            text = {
                Text("Linked ABHA Address: medmesh.user@abdm. Ready to pull verified hospital discharge summaries & prescriptions via Zero-PII encrypted vault.", color = TextPrimary)
            },
            confirmButton = {
                Button(onClick = {
                    onSetAbhaSync(false)
                    onNotify("ABHA records synced securely!")
                }) { Text("Sync Now") }
            }
        )
    }
}

@Composable
private fun EcosystemCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, borderColor = accent.copy(alpha = 0.4f), onClick = onClick) {
        Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
