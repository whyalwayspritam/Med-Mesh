package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdminRepository
import com.example.model.AdminReference
import com.example.model.AppConfig
import com.example.model.UserProfile
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import kotlin.random.Random

enum class AdminSubTab(val label: String) {
    USERS("Users & Roles"),
    REFERENCES("Admin Refs"),
    APP_CONTROL("App Control")
}

@Composable
fun AdminConsoleScreen(
    currentUserId: String,
    users: List<UserProfile>,
    adminReferences: List<AdminReference>,
    appConfig: AppConfig,
    isAdminBusy: Boolean,
    onCreateUser: (name: String, email: String, role: String, mode: String) -> Unit,
    onToggleAdminRole: (user: UserProfile, makeAdmin: Boolean) -> Unit,
    onToggleUserStatus: (userId: String, active: Boolean) -> Unit,
    onDeleteUser: (userId: String) -> Unit,
    onCreateReference: (code: String, label: String) -> Unit,
    onToggleReference: (code: String, active: Boolean) -> Unit,
    onDeleteReference: (code: String) -> Unit,
    onSaveAppConfig: (AppConfig) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(AdminSubTab.USERS) }
    var showCreateUserDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Admin Power Header Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = AmberDim,
            border = BorderStroke(1.dp, ElderGold.copy(alpha = 0.6f))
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
                        contentDescription = "Administrator Console",
                        tint = ElderGold,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "ADMINISTRATOR COMMAND CONSOLE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElderGold
                        )
                        Text(
                            text = "Full control over users, admin roles, login references & app features",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
                if (isAdminBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = ElderGold,
                        strokeWidth = 2.dp
                    )
                }
            }
        }

        // Sub-Tab Switcher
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
                AdminSubTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) ElderGold else Color.Transparent)
                            .clickable { activeTab = tab }
                            .testTag("admin_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = if (selected) ObsidianCanvas else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        when (activeTab) {
            AdminSubTab.USERS -> UsersManagementTab(
                currentUserId = currentUserId,
                users = users,
                onOpenCreateUser = { showCreateUserDialog = true },
                onToggleAdminRole = onToggleAdminRole,
                onToggleUserStatus = onToggleUserStatus,
                onDeleteUser = onDeleteUser,
                modifier = Modifier.weight(1f)
            )
            AdminSubTab.REFERENCES -> AdminReferencesTab(
                references = adminReferences,
                onCreateReference = onCreateReference,
                onToggleReference = onToggleReference,
                onDeleteReference = onDeleteReference,
                onNotify = onNotify,
                modifier = Modifier.weight(1f)
            )
            AdminSubTab.APP_CONTROL -> AppControlTab(
                appConfig = appConfig,
                onSaveAppConfig = onSaveAppConfig,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showCreateUserDialog) {
        CreateUserDialog(
            onDismiss = { showCreateUserDialog = false },
            onConfirm = { name, email, role, mode ->
                showCreateUserDialog = false
                onCreateUser(name, email, role, mode)
            }
        )
    }
}

@Composable
private fun UsersManagementTab(
    currentUserId: String,
    users: List<UserProfile>,
    onOpenCreateUser: () -> Unit,
    onToggleAdminRole: (UserProfile, Boolean) -> Unit,
    onToggleUserStatus: (String, Boolean) -> Unit,
    onDeleteUser: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(users, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) users else users.filter {
            it.displayName.lowercase().contains(q) ||
                it.email.lowercase().contains(q) ||
                it.role.lowercase().contains(q)
        }
    }
    val adminCount = users.count { it.role == "ADMIN" }
    val suspendedCount = users.count { it.status == "SUSPENDED" }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricBox("Total Users", "${users.size}", ElectricCyan, Modifier.weight(1f))
                MetricBox("Admins", "$adminCount", ElderGold, Modifier.weight(1f))
                MetricBox("Suspended", "$suspendedCount", CrimsonCoral, Modifier.weight(1f))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search user name or email...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElderGold,
                        unfocusedBorderColor = SubtleBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Button(
                    onClick = onOpenCreateUser,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("admin_create_user_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BioluminescentEmerald,
                        contentColor = ObsidianCanvas
                    )
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = "Create User", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Create", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        text = "No matching users found yet. New Google logins and created users appear here in real time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(filtered, key = { it.userId.ifBlank { it.id } }) { user ->
                val uid = user.userId.ifBlank { user.id }
                val isSelf = uid == currentUserId
                val isRoot = AdminRepository.isRootAdminEmail(user.email)
                val isUserAdmin = user.role == "ADMIN"
                val isSuspended = user.status == "SUSPENDED"

                GlassCard(
                    borderColor = when {
                        isSuspended -> CrimsonCoral.copy(alpha = 0.6f)
                        isUserAdmin -> ElderGold.copy(alpha = 0.6f)
                        else -> SubtleBorder
                    }
                ) {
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
                                Text(
                                    text = user.displayName.ifBlank { "MedMesh User" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isSelf) {
                                    Text(
                                        text = "(You)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan
                                    )
                                }
                            }
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                RoleBadge(
                                    text = if (isUserAdmin) "ADMIN" else "USER",
                                    color = if (isUserAdmin) ElderGold else ElectricCyan
                                )
                                RoleBadge(
                                    text = user.status,
                                    color = if (isSuspended) CrimsonCoral else BioluminescentEmerald
                                )
                                RoleBadge(
                                    text = user.accountMode,
                                    color = TextSecondary
                                )
                            }
                        }
                        if (!isSelf && !isRoot) {
                            IconButton(
                                onClick = { onDeleteUser(uid) },
                                modifier = Modifier.testTag("delete_user_$uid")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete User",
                                    tint = CrimsonCoral
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onToggleAdminRole(user, !isUserAdmin) },
                            enabled = !isRoot && !(isSelf && isUserAdmin),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("toggle_admin_$uid"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isUserAdmin) ClinicalAmber else ElderGold
                            )
                        ) {
                            Icon(
                                imageVector = if (isUserAdmin) Icons.Filled.RemoveModerator else Icons.Filled.AddModerator,
                                contentDescription = null,
                                tint = if (isUserAdmin) ClinicalAmber else ElderGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isUserAdmin) "Revoke Admin" else "Make Admin",
                                color = if (isUserAdmin) ClinicalAmber else ElderGold,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = { onToggleUserStatus(uid, isSuspended) },
                            enabled = !isSelf && !isRoot,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("toggle_status_$uid"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSuspended) BioluminescentEmerald else CrimsonCoral
                            )
                        ) {
                            Icon(
                                imageVector = if (isSuspended) Icons.Filled.CheckCircle else Icons.Filled.Block,
                                contentDescription = null,
                                tint = if (isSuspended) BioluminescentEmerald else CrimsonCoral,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isSuspended) "Activate" else "Suspend",
                                color = if (isSuspended) BioluminescentEmerald else CrimsonCoral,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReferencesTab(
    references: List<AdminReference>,
    onCreateReference: (code: String, label: String) -> Unit,
    onToggleReference: (code: String, active: Boolean) -> Unit,
    onDeleteReference: (code: String) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var refCodeInput by remember { mutableStateOf(generateReferenceCode()) }
    var refLabelInput by remember { mutableStateOf("Delegated Admin Access") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            GlassCard(borderColor = ElderGold.copy(alpha = 0.5f)) {
                Text(
                    text = "CREATE ADMIN LOGIN REFERENCE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ElderGold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Anyone logging into the Administrator tab with an active Admin Reference code is granted Administrator privileges automatically.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = refCodeInput,
                        onValueChange = { refCodeInput = it.uppercase() },
                        label = { Text("Reference Code") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_admin_ref_code_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElderGold,
                            unfocusedBorderColor = SubtleBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    OutlinedButton(
                        onClick = { refCodeInput = generateReferenceCode() },
                        modifier = Modifier.heightIn(min = 52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ElectricCyan)
                    ) {
                        Icon(Icons.Filled.Casino, contentDescription = "Generate Code", tint = ElectricCyan)
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = refLabelInput,
                    onValueChange = { refLabelInput = it },
                    label = { Text("Purpose / Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElderGold,
                        unfocusedBorderColor = SubtleBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        onCreateReference(refCodeInput, refLabelInput)
                        refCodeInput = generateReferenceCode()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("create_admin_reference_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElderGold,
                        contentColor = ObsidianCanvas
                    )
                ) {
                    Icon(Icons.Filled.VpnKey, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Create Active Admin Reference", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (references.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        text = "No Admin References created yet. Create one above to let invited operators sign in via Administrator Login.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(references, key = { it.code.ifBlank { it.id } }) { ref ->
                val code = ref.code.ifBlank { ref.id }
                GlassCard(
                    borderColor = if (ref.active) BioluminescentEmerald.copy(alpha = 0.5f) else SubtleBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = code,
                                style = TabularNumberStyle.copy(
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (ref.active) ElderGold else TextSecondary
                                )
                            )
                            Text(
                                text = ref.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(code))
                                    onNotify("Copied Admin Reference: $code")
                                }
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Code", tint = ElectricCyan)
                            }
                            Switch(
                                checked = ref.active,
                                onCheckedChange = { onToggleReference(code, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianCanvas,
                                    checkedTrackColor = BioluminescentEmerald
                                )
                            )
                            IconButton(onClick = { onDeleteReference(code) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Reference", tint = CrimsonCoral)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppControlTab(
    appConfig: AppConfig,
    onSaveAppConfig: (AppConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember(appConfig) { mutableStateOf(appConfig) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            GlassCard(borderColor = CrimsonCoral.copy(alpha = 0.4f)) {
                Text(
                    text = "GLOBAL ACCESS & SAFETY CONTROLS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ElderGold
                )
                Spacer(Modifier.height(8.dp))
                ConfigToggleRow(
                    title = "Maintenance Mode",
                    subtitle = "Lock out non-admin users while keeping Admin access active",
                    checked = draft.maintenanceMode,
                    accent = CrimsonCoral,
                    onCheckedChange = { draft = draft.copy(maintenanceMode = it) }
                )
                HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(vertical = 6.dp))
                ConfigToggleRow(
                    title = "Allow New User Registrations",
                    subtitle = "Permit new Google accounts to self-register as Users",
                    checked = draft.allowNewRegistrations,
                    accent = BioluminescentEmerald,
                    onCheckedChange = { draft = draft.copy(allowNewRegistrations = it) }
                )
            }
        }

        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.4f)) {
                Text(
                    text = "AI ENGINES & ROLE MODULES",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ElectricCyan
                )
                Spacer(Modifier.height(8.dp))
                ConfigToggleRow(
                    title = "Groq Fast AI (gpt-oss-20b / 120b / Whisper)",
                    subtitle = "Toggle fast AI text & voice inference app-wide",
                    checked = draft.enableGroqAi,
                    accent = ElectricCyan,
                    onCheckedChange = { draft = draft.copy(enableGroqAi = it) }
                )
                HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(vertical = 6.dp))
                ConfigToggleRow(
                    title = "Gemini 3.8 Flash Vision",
                    subtitle = "Toggle multimodal prescription & lab report photo scans",
                    checked = draft.enableGeminiVision,
                    accent = ElectricCyan,
                    onCheckedChange = { draft = draft.copy(enableGeminiVision = it) }
                )
                HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(vertical = 6.dp))
                ConfigToggleRow(
                    title = "Elder Care Mode",
                    subtitle = "Show 72dp Care Mode role tab for patients",
                    checked = draft.enableElderCareMode,
                    accent = ElderGold,
                    onCheckedChange = { draft = draft.copy(enableElderCareMode = it) }
                )
                HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(vertical = 6.dp))
                ConfigToggleRow(
                    title = "Chemist B2B Mode",
                    subtitle = "Show Chemist B2B portal tab in top role switcher",
                    checked = draft.enableChemistB2BMode,
                    accent = BioluminescentEmerald,
                    onCheckedChange = { draft = draft.copy(enableChemistB2BMode = it) }
                )
            }
        }

        item {
            GlassCard {
                Text(
                    text = "BROADCAST & OUTBREAK RADAR TEXT",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = BioluminescentEmerald
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = draft.globalAnnouncement,
                    onValueChange = { draft = draft.copy(globalAnnouncement = it.take(240)) },
                    label = { Text("Global Announcement Banner (shown on Home)") },
                    placeholder = { Text("Leave blank to hide banner...") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElderGold,
                        unfocusedBorderColor = SubtleBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = draft.outbreakAlertText,
                    onValueChange = { draft = draft.copy(outbreakAlertText = it.take(240)) },
                    label = { Text("Neighborhood Outbreak Radar Headline") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BioluminescentEmerald,
                        unfocusedBorderColor = SubtleBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { onSaveAppConfig(draft) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("save_app_config_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BioluminescentEmerald,
                        contentColor = ObsidianCanvas
                    )
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Apply & Save Global App Settings", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CreateUserDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, email: String, role: String, mode: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("USER") }
    var mode by remember { mutableStateOf("PATIENT") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = {
            Text("Create New User", color = TextPrimary, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Google Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("ROLE", style = MaterialTheme.typography.labelSmall, color = ElderGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("USER", "ADMIN").forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("MODE", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PATIENT" to "Patient", "ELDER_CARE" to "Elder", "CHEMIST_B2B" to "Chemist").forEach { (k, lbl) ->
                        FilterChip(
                            selected = mode == k,
                            onClick = { mode = k },
                            label = { Text(lbl, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, email, role, mode) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BioluminescentEmerald,
                    contentColor = ObsidianCanvas
                )
            ) {
                Text("Create User", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun ConfigToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianCanvas,
                checkedTrackColor = accent
            )
        )
    }
}

@Composable
private fun MetricBox(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ElevatedSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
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

@Composable
private fun RoleBadge(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

private fun generateReferenceCode(): String {
    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    val suffix = (1..6).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    return "MM-ADM-$suffix"
}
