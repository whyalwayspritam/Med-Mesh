package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PharmacyNode
import com.example.model.ReverseBidOffer
import com.example.model.SmartCartSplit
import com.example.ui.components.GlassCard
import com.example.ui.components.RadarPulseCanvas
import com.example.ui.theme.*

@Composable
fun PatientMeshScreen(
    sosQuery: String,
    only24x7: Boolean,
    onlyColdChain: Boolean,
    pharmacies: List<PharmacyNode>,
    selectedPharmacyId: String?,
    smartCartSplit: SmartCartSplit,
    reverseBids: List<ReverseBidOffer>,
    showGstDialog: Boolean,
    onSosQueryChange: (String) -> Unit,
    onBroadcastSos: () -> Unit,
    onToggle24x7: () -> Unit,
    onToggleColdChain: () -> Unit,
    onSelectPharmacy: (String) -> Unit,
    onLockShop: (String) -> Unit,
    onToggleDiscreet: () -> Unit,
    onAcceptBid: (String) -> Unit,
    onSetGstDialog: (Boolean) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredPharmacies = pharmacies.filter { ph ->
        (!only24x7 || ph.is24x7) && (!onlyColdChain || ph.coldChainVerified)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live 5 km Stock-Ping Radar
        item {
            RadarPulseCanvas(
                pharmacies = filteredPharmacies,
                selectedId = selectedPharmacyId,
                onSelectPharmacy = onSelectPharmacy
            )
        }

        // SOS Ping Input + Filters
        item {
            GlassCard(borderColor = BioluminescentEmerald.copy(alpha = 0.4f)) {
                Text(
                    text = "5 KM SOS STOCK-PING BROADCAST",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = BioluminescentEmerald
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = sosQuery,
                        onValueChange = onSosQueryChange,
                        modifier = Modifier.weight(1f),
                        label = { Text("Urgent medicine / O2 / insulin") },
                        singleLine = true
                    )
                    Button(
                        onClick = onBroadcastSos,
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("broadcast_sos_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BioluminescentEmerald,
                            contentColor = ObsidianCanvas
                        )
                    ) {
                        Icon(Icons.Filled.CellTower, contentDescription = "Ping Chemists")
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = only24x7,
                        onClick = onToggle24x7,
                        label = { Text("24x7 Night Pharmacy") },
                        leadingIcon = { Icon(Icons.Filled.NightsStay, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = onlyColdChain,
                        onClick = onToggleColdChain,
                        label = { Text("Cold-Chain 2–8°C") },
                        leadingIcon = { Icon(Icons.Filled.AcUnit, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }

        // Responding Chemists with 30-Min Lock
        item {
            Text(
                text = "RESPONDING CHEMISTS (${filteredPharmacies.size} IN 5 KM)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = TextSecondary
            )
        }

        items(filteredPharmacies, key = { it.id }) { ph ->
            GlassCard(
                borderColor = if (ph.isLockedByUser) BioluminescentEmerald else if (ph.id == selectedPharmacyId) ElectricCyan else SubtleBorder,
                onClick = { onSelectPharmacy(ph.id) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ph.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = "${ph.distanceKm} km • ETA ${ph.etaMinutes} min • ${ph.stockScore}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = "₹${ph.quoteTotalRs}",
                        style = TabularNumberStyle.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = BioluminescentEmerald
                        )
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (ph.coldChainVerified) {
                        MeshBadge("Cold-Chain Verified", ElectricCyan)
                    }
                    if (ph.is24x7) {
                        MeshBadge("24x7 Open", ClinicalAmber)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "In stock: ${ph.itemsInStock.joinToString(", ")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = { onLockShop(ph.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("lock_shop_${ph.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (ph.isLockedByUser) EmeraldDim else BioluminescentEmerald,
                        contentColor = if (ph.isLockedByUser) BioluminescentEmerald else ObsidianCanvas
                    ),
                    border = if (ph.isLockedByUser) BorderStroke(1.dp, BioluminescentEmerald) else null
                ) {
                    Icon(
                        imageVector = if (ph.isLockedByUser) Icons.Filled.Lock else Icons.Filled.LockOpen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (ph.isLockedByUser)
                            "30m Inventory Locked (${ph.lockMinutesRemaining}m left)"
                        else
                            "Confirm & Lock Stock 30m",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Multi-Shop Smart Cart Splitter
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "MULTI-SHOP SMART CART SPLITTER",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan
                        )
                        Text("1 Rider • 2 Stops • Optimal Price + Cold-Chain", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyanDim
                    ) {
                        Text(
                            text = "OTP ${smartCartSplit.otpCode}",
                            style = TabularNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ElectricCyan),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                SplitStopRow("Stop 1 • ${smartCartSplit.stop1Shop}", smartCartSplit.stop1Items.joinToString(" + "), smartCartSplit.stop1Subtotal)
                Spacer(Modifier.height(6.dp))
                SplitStopRow("Stop 2 • ${smartCartSplit.stop2Shop}", smartCartSplit.stop2Items.joinToString(" + "), smartCartSplit.stop2Subtotal)
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SubtleBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Switch(
                            checked = smartCartSplit.discreetPackaging,
                            onCheckedChange = { onToggleDiscreet() }
                        )
                        Text("Discreet Sealed Pack", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                    Text(
                        text = "₹${smartCartSplit.stop1Subtotal + smartCartSplit.stop2Subtotal}",
                        style = TabularNumberStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = BioluminescentEmerald)
                    )
                }
                Text(
                    text = "Assigned: ${smartCartSplit.riderName} • ETA ${smartCartSplit.totalEtaMin} min",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
        }

        // Monthly Prescription Reverse Bidding & GST Invoice
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MONTHLY RX REVERSE BIDDING",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ClinicalAmber
                        )
                        Text("Chronic Refill Bids + 3-Month Price Lock", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                    TextButton(onClick = { onSetGstDialog(true) }) {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp), tint = ElectricCyan)
                        Spacer(Modifier.width(4.dp))
                        Text("GST Invoice", color = ElectricCyan)
                    }
                }
                Spacer(Modifier.height(8.dp))
                reverseBids.forEach { bid ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceGlass,
                        border = BorderStroke(1.dp, if (bid.accepted) BioluminescentEmerald else SubtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bid.pharmacyName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    text = "${bid.discountPercent}% OFF • ${if (bid.threeMonthPriceLock) "3-Mo Price Lock" else "Spot Rate"} • ${bid.deliveryEta}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Button(
                                onClick = { onAcceptBid(bid.id) },
                                modifier = Modifier.heightIn(min = 42.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (bid.accepted) EmeraldDim else BioluminescentEmerald,
                                    contentColor = if (bid.accepted) BioluminescentEmerald else ObsidianCanvas
                                )
                            ) {
                                Text(
                                    text = if (bid.accepted) "Locked ₹${bid.monthlyQuoteRs}" else "Accept ₹${bid.monthlyQuoteRs}",
                                    style = TabularNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGstDialog) {
        AlertDialog(
            onDismissRequest = { onSetGstDialog(false) },
            containerColor = ElevatedSurface,
            title = { Text("OPD Insurance GST Invoice", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("GSTIN: 27AAACM9821K1Z5 • MedMesh Partner Pharmacy", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                    Text("Patient Regimen: Telmisartan 40, Metformin 500, Insulin Glargine", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text("Taxable Value: ₹725.00 | CGST 6%: ₹43.50 | SGST 6%: ₹43.50", style = TabularNumberStyle.copy(fontSize = 13.sp, color = TextSecondary))
                    Text("Total Claimable OPD Bill: ₹812.00", style = TabularNumberStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = BioluminescentEmerald))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetGstDialog(false)
                        onNotify("GST OPD Invoice #MM-GST-4092 ready for insurance upload!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BioluminescentEmerald, contentColor = ObsidianCanvas)
                ) {
                    Text("Export PDF")
                }
            },
            dismissButton = {
                TextButton(onClick = { onSetGstDialog(false) }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun MeshBadge(text: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun SplitStopRow(stopTitle: String, items: String, amountRs: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stopTitle, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            Text(items, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Text(
            text = "₹$amountRs",
            style = TabularNumberStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
        )
    }
}
