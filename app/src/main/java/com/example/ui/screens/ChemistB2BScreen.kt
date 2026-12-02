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
import com.example.model.*
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import com.example.viewmodel.ChemistSubTab

@Composable
fun ChemistB2BScreen(
    subTab: ChemistSubTab,
    incomingPings: List<IncomingStockPing>,
    deadStockListings: List<DeadStockListing>,
    seasonalForecasts: List<SeasonalForecast>,
    complianceLogs: List<ComplianceLogEntry>,
    counterAiResult: String?,
    isCounterAiLoading: Boolean,
    khataPendingRs: Int,
    bidQuoteSubmitted: Boolean,
    onSelectSubTab: (ChemistSubTab) -> Unit,
    onConfirmAndLockPing: (String) -> Unit,
    onClaimDeadStock: (String) -> Unit,
    onAddDeadStock: (String, String, Int, Int) -> Unit,
    onSubmitReverseBidQuote: () -> Unit,
    onRunCounterAi: (String) -> Unit,
    onAddComplianceLog: (String, String, String, String) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var surplusMedName by remember { mutableStateOf("") }
    var surplusDiscount by remember { mutableStateOf("40") }
    var rxMedName by remember { mutableStateOf("") }
    var rxCode by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // B2B Sub-Navigation Pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val tabs = listOf(
                    ChemistSubTab.LIVE_PINGS to "SOS Queue (${incomingPings.size})",
                    ChemistSubTab.DEAD_STOCK to "Dead-Stock B2B",
                    ChemistSubTab.BIDS_FORECAST to "Bids & Demand AI",
                    ChemistSubTab.COMPLIANCE_LEDGER to "Schedule H/H1 & Khata"
                )
                items(tabs) { (tab, label) ->
                    FilterChip(
                        selected = subTab == tab,
                        onClick = { onSelectSubTab(tab) },
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanDim,
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }
            }
        }

        when (subTab) {
            ChemistSubTab.LIVE_PINGS -> {
                item {
                    Text(
                        text = "LIVE INCOMING PATIENT SOS PINGS",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan
                    )
                }
                items(incomingPings, key = { it.id }) { ping ->
                    val mins = ping.lockSecondsLeft / 60
                    val secs = ping.lockSecondsLeft % 60
                    val timerText = String.format("%02d:%02d", mins, secs)
                    val borderColor = when {
                        ping.lockedByChemist -> BioluminescentEmerald
                        ping.urgency == AlertSeverity.DANGER -> CrimsonCoral
                        else -> ClinicalAmber
                    }

                    GlassCard(borderColor = borderColor) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ping.patientToken, style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                            Text(
                                text = "${ping.distanceKm} km away",
                                style = TabularNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(ping.medicineQuery, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(ping.quantityText, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        if (ping.coldChainRequired) {
                            Spacer(Modifier.height(6.dp))
                            Text("❄ Requires 2–8°C Cold-Chain Gel Pack", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onConfirmAndLockPing(ping.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("b2b_lock_ping_${ping.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (ping.lockedByChemist) EmeraldDim else BioluminescentEmerald,
                                contentColor = if (ping.lockedByChemist) BioluminescentEmerald else ObsidianCanvas
                            ),
                            border = if (ping.lockedByChemist) BorderStroke(1.dp, BioluminescentEmerald) else null
                        ) {
                            Icon(
                                imageVector = if (ping.lockedByChemist) Icons.Filled.LockClock else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (ping.lockedByChemist)
                                    "Stock Locked • $timerText remaining"
                                else
                                    "Confirm Stock & Lock 30m",
                                style = TabularNumberStyle.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            ChemistSubTab.DEAD_STOCK -> {
                item {
                    GlassCard(borderColor = ClinicalAmber.copy(alpha = 0.5f)) {
                        Text(
                            text = "LIST SHORT-EXPIRY SURPLUS (3–6 MO LEFT)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ClinicalAmber
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = surplusMedName,
                                onValueChange = { surplusMedName = it },
                                modifier = Modifier.weight(2f),
                                label = { Text("Medicine & Batch") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = surplusDiscount,
                                onValueChange = { surplusDiscount = it.filter { ch -> ch.isDigit() } },
                                modifier = Modifier.weight(1f),
                                label = { Text("% Off") },
                                singleLine = true
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                onAddDeadStock(surplusMedName, "B2B-NEW", 4, surplusDiscount.toIntOrNull() ?: 40)
                                surplusMedName = ""
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ClinicalAmber, contentColor = ObsidianCanvas)
                        ) {
                            Text("Publish to Neighboring Chemists", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                items(deadStockListings, key = { it.id }) { listing ->
                    GlassCard(borderColor = if (listing.claimed) BioluminescentEmerald else SubtleBorder) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(listing.medicineName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    text = "${listing.sellerPharmacy} • Batch ${listing.batchNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = AmberDim) {
                                Text(
                                    text = "${listing.wholesaleDiscountPct}% OFF",
                                    style = TabularNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ClinicalAmber),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${listing.boxesAvailable} boxes • ${listing.monthsToExpiry} mo expiry left • MRP ₹${listing.mrpPerBoxRs}/box",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onClaimDeadStock(listing.id) },
                            enabled = !listing.claimed,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text(if (listing.claimed) "Claimed on B2B Khata ✓" else "Claim Wholesale Lot")
                        }
                    }
                }
            }

            ChemistSubTab.BIDS_FORECAST -> {
                item {
                    GlassCard(borderColor = ElectricCyan.copy(alpha = 0.5f)) {
                        Text(
                            text = "PATIENT MONTHLY REVERSE-BID INBOX",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Patient #MM-309 • Monthly Basket: Telma 40 (30), Glycomet 500 (60), Ecosprin 75 (30)",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onSubmitReverseBidQuote,
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (bidQuoteSubmitted) EmeraldDim else BioluminescentEmerald,
                                    contentColor = if (bidQuoteSubmitted) BioluminescentEmerald else ObsidianCanvas
                                )
                            ) {
                                Text(if (bidQuoteSubmitted) "Quote Sent ✓" else "Submit 32% Quote", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onRunCounterAi("Telma 40, Glycomet 500, Ecosprin 75") },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text("Counter AI (120B)")
                            }
                        }
                        if (isCounterAiLoading) {
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = ElectricCyan)
                        }
                        counterAiResult?.let { aiText ->
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceGlass,
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                            ) {
                                Text(aiText, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "AI SEASONAL DEMAND FORECASTS (7-DAY)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextSecondary
                    )
                }

                items(seasonalForecasts, key = { it.id }) { fc ->
                    GlassCard(borderColor = BioluminescentEmerald.copy(alpha = 0.4f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(fc.category, style = MaterialTheme.typography.titleSmall, color = TextPrimary, modifier = Modifier.weight(1f))
                            Text(
                                text = "+${fc.spikePercent}%",
                                style = TabularNumberStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ClinicalAmber)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(fc.reason, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        Text(fc.suggestedRestock, style = MaterialTheme.typography.labelLarge, color = BioluminescentEmerald)
                    }
                }
            }

            ChemistSubTab.COMPLIANCE_LEDGER -> {
                item {
                    GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("B2B KHATA CREDIT TRACKER", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                Text(
                                    text = "₹$khataPendingRs",
                                    style = TabularNumberStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BioluminescentEmerald)
                                )
                                Text("Distributor Restock Line • Net-15 Active", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            Button(
                                onClick = { onNotify("Distributor bulk PO sent to Cipla & Sun Pharma Stockist!") },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianCanvas)
                            ) {
                                Text("Auto Restock", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    GlassCard {
                        Text("LOG SCHEDULE H / H1 DISPENSING", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CrimsonCoral)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = rxMedName,
                                onValueChange = { rxMedName = it },
                                modifier = Modifier.weight(1.4f),
                                label = { Text("Drug Name") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = rxCode,
                                onValueChange = { rxCode = it },
                                modifier = Modifier.weight(1f),
                                label = { Text("Rx ID") },
                                singleLine = true
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                onAddComplianceLog("Schedule H1", rxMedName, rxCode, "10 tabs")
                                rxMedName = ""
                                rxCode = ""
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text("Append to CDSCO Digital Register")
                        }
                    }
                }

                items(complianceLogs, key = { it.id }) { log ->
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${log.scheduleTag} • ${log.medicineName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("${log.rxCode} • ${log.quantityDispensed}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                            Text(log.timestamp, style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        }
                    }
                }
            }
        }
    }
}
