package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PillPeriod
import com.example.ui.theme.*

@Composable
fun AddMedicineDialog(
    initialName: String = "",
    initialSalt: String = "",
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        salt: String,
        dosage: String,
        period: PillPeriod,
        tabletsCount: Int,
        daysToExpiry: Int,
        storageRule: String,
        addToDailyGuard: Boolean
    ) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var salt by remember(initialSalt) { mutableStateOf(initialSalt) }
    var dosage by remember { mutableStateOf("1 tablet after meal") }
    var selectedPeriod by remember { mutableStateOf(PillPeriod.MORNING) }
    var tabletsInput by remember { mutableStateOf("15") }
    var expiryDaysInput by remember { mutableStateOf("180") }
    var coldChain by remember { mutableStateOf(false) }
    var addToDailyGuard by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Medication, contentDescription = null, tint = BioluminescentEmerald)
                Text("Add Medicine", color = TextPrimary, style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (errorText != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CrimsonDim,
                        border = BorderStroke(1.dp, CrimsonCoral)
                    ) {
                        Text(
                            text = errorText.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorText = null
                    },
                    label = { Text("Medicine Name *") },
                    placeholder = { Text("e.g., Dolo 650, Pan 40, Telma 40") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_med_name_input")
                )

                OutlinedTextField(
                    value = salt,
                    onValueChange = { salt = it },
                    label = { Text("Salt / Generic (optional)") },
                    placeholder = { Text("e.g., Paracetamol 650 mg") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_med_salt_input")
                )

                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("Dosage Instructions") },
                    placeholder = { Text("e.g., 1 tablet after breakfast") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tabletsInput,
                        onValueChange = { tabletsInput = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Tablets") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = expiryDaysInput,
                        onValueChange = { expiryDaysInput = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Days to Expiry") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "SCHEDULE SLOT",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ElectricCyan
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PillPeriod.entries.forEach { period ->
                        FilterChip(
                            selected = selectedPeriod == period,
                            onClick = { selectedPeriod = period },
                            label = {
                                Text(
                                    text = period.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Requires Fridge (2–8°C Cold-Chain)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = coldChain,
                        onCheckedChange = { coldChain = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianCanvas,
                            checkedTrackColor = ElectricCyan
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add to Daily Pill & Interaction Guard",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = addToDailyGuard,
                        onCheckedChange = { addToDailyGuard = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianCanvas,
                            checkedTrackColor = BioluminescentEmerald
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim()
                    if (cleanName.isBlank()) {
                        errorText = "Please enter a medicine name."
                        return@Button
                    }
                    val count = (tabletsInput.toIntOrNull() ?: 15).coerceIn(1, 1000)
                    val expiry = (expiryDaysInput.toIntOrNull() ?: 180).coerceIn(0, 3650)
                    val storage = if (coldChain) {
                        "Refrigerate at 2–8°C (Cold-Chain)"
                    } else {
                        "Store below 25°C in a dry place"
                    }
                    onConfirm(
                        cleanName,
                        salt.trim(),
                        dosage.trim().ifBlank { "1 tablet daily" },
                        selectedPeriod,
                        count,
                        expiry,
                        storage,
                        addToDailyGuard
                    )
                },
                modifier = Modifier.testTag("confirm_add_medicine_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BioluminescentEmerald,
                    contentColor = ObsidianCanvas
                )
            ) {
                Text("Save Medicine", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
