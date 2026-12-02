package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ApiTelemetry
import com.example.model.AppRole
import com.example.model.PharmacyNode
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SubtleBorder,
    containerColor: Color = ElevatedSurface,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun MedMeshTopHeader(
    activeRole: AppRole,
    availableRoles: List<AppRole> = AppRole.entries.filter { it != AppRole.ADMIN },
    telemetry: ApiTelemetry,
    onSelectRole: (AppRole) -> Unit,
    onOpenApiDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianCanvas.copy(alpha = 0.96f))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(BioluminescentEmerald.copy(alpha = 0.22f), ElectricCyan.copy(alpha = 0.22f))
                            )
                        )
                        .border(1.dp, BioluminescentEmerald.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Hub,
                        contentDescription = "MedMesh Network Logo",
                        tint = BioluminescentEmerald,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "MedMesh",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(BioluminescentEmerald.copy(alpha = pulseAlpha))
                        )
                    }
                    Text(
                        text = "PIN 400050 • 5 km Hyperlocal Mesh",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            // API & Cache Status Pill
            Surface(
                onClick = onOpenApiDrawer,
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("api_status_button"),
                shape = RoundedCornerShape(50),
                color = SurfaceGlass,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = "API & Cache Telemetry",
                        tint = ElectricCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${telemetry.lastLatencyMs}ms • Zero-PII",
                        style = TabularNumberStyle.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    )
                }
            }
        }

        // Prominent Role Switcher Pill (includes Admin when user has ADMIN role)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = ElevatedSurface,
            border = BorderStroke(1.dp, SubtleBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                availableRoles.forEach { role ->
                    val selected = role == activeRole
                    val bgColor by animateColorAsState(
                        targetValue = when {
                            selected && role == AppRole.ADMIN -> ElderGold
                            selected && role == AppRole.ELDER_CARE -> ElderGold
                            selected && role == AppRole.CHEMIST_B2B -> ElectricCyan
                            selected -> BioluminescentEmerald
                            else -> Color.Transparent
                        },
                        label = "roleBg"
                    )
                    val contentColor = if (selected) ObsidianCanvas else TextSecondary

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .clickable { onSelectRole(role) }
                            .testTag("role_pill_${role.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = when (role) {
                                    AppRole.PATIENT -> Icons.Filled.Person
                                    AppRole.ELDER_CARE -> Icons.Filled.AccessibilityNew
                                    AppRole.CHEMIST_B2B -> Icons.Filled.Storefront
                                    AppRole.ADMIN -> Icons.Filled.AdminPanelSettings
                                },
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = role.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RadarPulseCanvas(
    pharmacies: List<PharmacyNode>,
    selectedId: String?,
    onSelectPharmacy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweepAngle"
    )
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0B1F24), ObsidianCanvas)
                )
            )
            .border(1.dp, BioluminescentEmerald.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = minOf(size.width, size.height) * 0.44f

            // Concentric 1km, 3km, 5km rings
            listOf(0.33f, 0.66f, 1.0f).forEach { frac ->
                drawCircle(
                    color = ElectricCyan.copy(alpha = 0.22f),
                    radius = maxR * frac,
                    center = center,
                    style = Stroke(width = 1.5f)
                )
            }

            // Expanding pulse wave
            drawCircle(
                color = BioluminescentEmerald.copy(alpha = (1f - pulseRadius) * 0.45f),
                radius = maxR * pulseRadius,
                center = center,
                style = Stroke(width = 3f)
            )

            // Rotating radar sweep
            rotate(degrees = sweepAngle, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to Color.Transparent,
                        0.75f to Color.Transparent,
                        1.0f to BioluminescentEmerald.copy(alpha = 0.38f),
                        center = center
                    ),
                    startAngle = 0f,
                    sweepAngle = 70f,
                    useCenter = true,
                    topLeft = Offset(center.x - maxR, center.y - maxR),
                    size = androidx.compose.ui.geometry.Size(maxR * 2f, maxR * 2f)
                )
            }

            // Center user node
            drawCircle(
                color = ElectricCyan,
                radius = 9f,
                center = center
            )

            // Pharmacy nodes
            pharmacies.forEach { ph ->
                val rad = Math.toRadians(ph.angleDeg.toDouble())
                val r = maxR * ph.ringFraction
                val nodeOffset = Offset(
                    x = center.x + (r * cos(rad)).toFloat(),
                    y = center.y + (r * sin(rad)).toFloat()
                )
                val nodeColor = when {
                    ph.isLockedByUser -> BioluminescentEmerald
                    ph.id == selectedId -> ElderGold
                    ph.coldChainVerified -> ElectricCyan
                    else -> ClinicalAmber
                }
                drawCircle(
                    color = nodeColor.copy(alpha = 0.28f),
                    radius = if (ph.id == selectedId) 20f else 13f,
                    center = nodeOffset
                )
                drawCircle(
                    color = nodeColor,
                    radius = if (ph.id == selectedId) 9f else 6.5f,
                    center = nodeOffset
                )
            }
        }

        // Distance labels
        Text(
            text = "5 km RADIUS • LIVE CHEMIST PING",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = BioluminescentEmerald,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        )

        // Interactive quick-tap chips at bottom of radar
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            pharmacies.take(3).forEach { ph ->
                val active = ph.id == selectedId
                Surface(
                    onClick = { onSelectPharmacy(ph.id) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) BioluminescentEmerald.copy(alpha = 0.2f) else ElevatedSurface.copy(alpha = 0.88f),
                    border = BorderStroke(
                        1.dp,
                        if (active) BioluminescentEmerald else SubtleBorder
                    )
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        Text(
                            text = ph.name.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${ph.distanceKm} km • ₹${ph.quoteTotalRs}",
                            style = TabularNumberStyle.copy(fontSize = 10.sp, color = BioluminescentEmerald)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiStatusBottomSheet(
    telemetry: ApiTelemetry,
    userEmail: String?,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Memory, contentDescription = null, tint = ElectricCyan)
                    Text(
                        text = "Hybrid AI & Cache Status Drawer",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldDim,
                    border = BorderStroke(1.dp, BioluminescentEmerald)
                ) {
                    Text(
                        text = "ZERO-PII ON",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = BioluminescentEmerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (!userEmail.isNullOrBlank()) {
                GlassCard(containerColor = SurfaceGlass, borderColor = BioluminescentEmerald.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SIGNED IN VIA GOOGLE", style = MaterialTheme.typography.labelSmall, color = BioluminescentEmerald)
                            Text(userEmail, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("sign_out_button"),
                            border = BorderStroke(1.dp, CrimsonCoral)
                        ) {
                            Text("Sign Out", color = CrimsonCoral)
                        }
                    }
                }
            }

            GlassCard(containerColor = SurfaceGlass) {
                Text("ACTIVE MODEL PIPELINE", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                Spacer(Modifier.height(6.dp))
                TelemetryRow("Groq Fast Strip/Multilingual", telemetry.fastModelName, "${telemetry.lastLatencyMs} ms")
                TelemetryRow("Groq Deep Generic X-Ray", telemetry.deepModelName, if (telemetry.groqKeyConfigured) "Live API" else "Fallback Ready")
                TelemetryRow("Groq Voice ASR", telemetry.voiceModelName, if (telemetry.groqKeyConfigured) "Live WAV" else "Fallback Ready")
                TelemetryRow("Groq Safety Guardrail", telemetry.safeguardModelName, "Active")
                TelemetryRow("Gemini Multimodal Vision", telemetry.visionModelName, "Firebase AI Logic")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChipCard("Live API", "${telemetry.liveCallsCount}", BioluminescentEmerald, Modifier.weight(1f))
                StatChipCard("Cached", "${telemetry.cachedCallsCount}", ElectricCyan, Modifier.weight(1f))
                StatChipCard("PII Scrubbed", "${telemetry.piiItemsScrubbed}", ClinicalAmber, Modifier.weight(1f))
            }

            if (!telemetry.groqKeyConfigured) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberDim,
                    border = BorderStroke(1.dp, ClinicalAmber.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "GROQ_API_KEY is currently unset — running seamless clinical fallback for Groq text/voice while Gemini 3.8 Flash Vision handles live photo scans. Add GROQ_API_KEY in AI Studio Secrets for live 1,000 tok/s Groq inference.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Text(
                    text = "Last engine: ${telemetry.lastEngineUsed}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BioluminescentEmerald
                )
            }
        }
    }
}

@Composable
private fun TelemetryRow(label: String, model: String, status: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(model, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Text(
            text = status,
            style = TabularNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
            color = BioluminescentEmerald
        )
    }
}

@Composable
private fun StatChipCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceGlass,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = TabularNumberStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
