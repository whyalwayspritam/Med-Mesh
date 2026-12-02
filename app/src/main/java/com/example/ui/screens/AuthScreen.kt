package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import java.security.MessageDigest
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.model.AuthLoginMode
import com.example.model.PendingAuthIntent
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "Auth"

@Composable
fun AuthScreen(
    externalErrorMessage: String? = null,
    isSyncingSession: Boolean = false,
    onPrepareAuthIntent: (PendingAuthIntent) -> Unit = {},
    onAuthSuccess: (PendingAuthIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var loginMode by remember { mutableStateOf(AuthLoginMode.USER_SIGN_IN) }
    var displayNameInput by remember { mutableStateOf("") }
    var preferredAccountMode by remember { mutableStateOf("PATIENT") }
    var adminReferenceInput by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var isAutoSigningIn by remember { mutableStateOf(externalErrorMessage == null) }
    var errorMessage by remember(externalErrorMessage) { mutableStateOf(externalErrorMessage) }

    LaunchedEffect(externalErrorMessage) {
        if (externalErrorMessage == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isAutoSigningIn = false
                    onAuthSuccess(PendingAuthIntent(mode = AuthLoginMode.USER_SIGN_IN))
                },
                onUnauthenticated = {
                    isAutoSigningIn = false
                },
                scope = scope
            )
        } else {
            isAutoSigningIn = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Art Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, BioluminescentEmerald.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_medmesh_hero),
                    contentDescription = "MedMesh Hyperlocal Network",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianCanvas.copy(alpha = 0.25f),
                                    ObsidianCanvas.copy(alpha = 0.94f)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldDim)
                                .border(1.dp, BioluminescentEmerald, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Hub,
                                contentDescription = "MedMesh",
                                tint = BioluminescentEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = "MedMesh",
                            style = MaterialTheme.typography.displaySmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Hyperlocal Community Health & Medicine Mesh",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan
                        )
                    }
                }
            }

            // 3-Mode Auth Selector: User Login | Create User | Administrator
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
                    AuthLoginMode.entries.forEach { mode ->
                        val selected = mode == loginMode
                        val activeBg = when {
                            selected && mode == AuthLoginMode.ADMIN_LOGIN -> ElderGold
                            selected && mode == AuthLoginMode.CREATE_USER -> ElectricCyan
                            selected -> BioluminescentEmerald
                            else -> Color.Transparent
                        }
                        val fgColor = if (selected) ObsidianCanvas else TextSecondary
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(activeBg)
                                .clickable {
                                    loginMode = mode
                                    errorMessage = null
                                }
                                .testTag("auth_mode_${mode.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Icon(
                                    imageVector = when (mode) {
                                        AuthLoginMode.USER_SIGN_IN -> Icons.Filled.Login
                                        AuthLoginMode.CREATE_USER -> Icons.Filled.PersonAdd
                                        AuthLoginMode.ADMIN_LOGIN -> Icons.Filled.AdminPanelSettings
                                    },
                                    contentDescription = mode.label,
                                    tint = fgColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = fgColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            val cardAccent = when (loginMode) {
                AuthLoginMode.USER_SIGN_IN -> BioluminescentEmerald
                AuthLoginMode.CREATE_USER -> ElectricCyan
                AuthLoginMode.ADMIN_LOGIN -> ElderGold
            }

            val diagText = remember(context) {
                val webReady = resolveDefaultWebClientId(context) != null
                val sha1 = getAppSigningSha1(context) ?: "Unavailable"
                "Config: ${if (webReady) "Ready" else "MISSING"} • SHA-1: $sha1"
            }

            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CrimsonDim,
                    border = BorderStroke(1.dp, CrimsonCoral),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = diagText,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElderGold
                        )
                    }
                }
            }

            GlassCard(borderColor = cardAccent.copy(alpha = 0.4f)) {
                Text(
                    text = when (loginMode) {
                        AuthLoginMode.USER_SIGN_IN -> "USER SIGN-IN"
                        AuthLoginMode.CREATE_USER -> "CREATE NEW USER ACCOUNT"
                        AuthLoginMode.ADMIN_LOGIN -> "ADMINISTRATOR PORTAL LOGIN"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = cardAccent
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = when (loginMode) {
                        AuthLoginMode.USER_SIGN_IN ->
                            "Sign in with your Google account to access MedMesh AI X-Ray, 5 km Chemist Radar, Elder Care & B2B tools."
                        AuthLoginMode.CREATE_USER ->
                            "Register a new MedMesh profile with Google. An Administrator can promote any user account to Administrator at any time."
                        AuthLoginMode.ADMIN_LOGIN ->
                            "Enter an Admin Reference code issued by an Administrator, or sign in directly with the root Administrator Google account."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                if (loginMode == AuthLoginMode.CREATE_USER) {
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = displayNameInput,
                        onValueChange = { displayNameInput = it },
                        label = { Text("Display Name (optional, 2–60 chars)") },
                        placeholder = { Text("e.g., Pritam Jana") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_user_name_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = SubtleBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "STARTING MODE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "PATIENT" to "Patient",
                            "ELDER_CARE" to "Elder Care",
                            "CHEMIST_B2B" to "Chemist B2B"
                        ).forEach { (modeKey, modeLabel) ->
                            val picked = preferredAccountMode == modeKey
                            FilterChip(
                                selected = picked,
                                onClick = { preferredAccountMode = modeKey },
                                label = { Text(modeLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanDim,
                                    selectedLabelColor = ElectricCyan
                                )
                            )
                        }
                    }
                }

                if (loginMode == AuthLoginMode.ADMIN_LOGIN) {
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = adminReferenceInput,
                        onValueChange = { adminReferenceInput = it },
                        label = { Text("Admin Reference Code") },
                        placeholder = { Text("e.g., MM-ADM-2026 (optional for root admin)") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Filled.VpnKey, contentDescription = null, tint = ElderGold)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_reference_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElderGold,
                            unfocusedBorderColor = SubtleBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberDim,
                        border = BorderStroke(1.dp, ElderGold.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = ElderGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Administrators can create Admin References inside the Admin Console to grant Administrator login to any user.",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = null,
                        tint = BioluminescentEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Google Verified Identity • Zero-PII Scrubbing Active",
                        style = MaterialTheme.typography.labelMedium,
                        color = BioluminescentEmerald
                    )
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        val trimmedName = displayNameInput.trim()
                        if (loginMode == AuthLoginMode.CREATE_USER && trimmedName.isNotEmpty() && trimmedName.length < 2) {
                            errorMessage = "Display Name must be at least 2 characters (or leave blank to use your Google name)."
                            return@Button
                        }
                        val trimmedRef = adminReferenceInput.trim()
                        if (loginMode == AuthLoginMode.ADMIN_LOGIN && trimmedRef.isNotEmpty() &&
                            (!Regex("^[a-zA-Z0-9_\\-]+$").matches(trimmedRef) || trimmedRef.length !in 4..40)
                        ) {
                            errorMessage = "Admin Reference must be 4–40 letters, digits, '-' or '_'."
                            return@Button
                        }

                        val intentPayload = PendingAuthIntent(
                            mode = loginMode,
                            displayName = trimmedName,
                            preferredAccountMode = preferredAccountMode,
                            adminReferenceCode = if (loginMode == AuthLoginMode.ADMIN_LOGIN) trimmedRef else ""
                        )

                        errorMessage = null
                        isLoading = true
                        onPrepareAuthIntent(intentPayload)
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess(intentPayload)
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = { reason ->
                                isLoading = false
                                errorMessage = reason
                            }
                        )
                    },
                    enabled = !isLoading && !isAutoSigningIn && !isSyncingSession,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("google_sign_in_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cardAccent,
                        contentColor = ObsidianCanvas
                    )
                ) {
                    if (isLoading || isAutoSigningIn || isSyncingSession) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = ObsidianCanvas,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = when {
                                isAutoSigningIn -> "Checking session..."
                                isSyncingSession -> "Verifying access..."
                                else -> "Signing in with Google..."
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    } else {
                        Icon(
                            imageVector = when (loginMode) {
                                AuthLoginMode.USER_SIGN_IN -> Icons.Filled.Login
                                AuthLoginMode.CREATE_USER -> Icons.Filled.PersonAdd
                                AuthLoginMode.ADMIN_LOGIN -> Icons.Filled.AdminPanelSettings
                            },
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = when (loginMode) {
                                AuthLoginMode.USER_SIGN_IN -> "Sign in with Google"
                                AuthLoginMode.CREATE_USER -> "Create User with Google"
                                AuthLoginMode.ADMIN_LOGIN -> "Sign in as Administrator"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Text(
                text = "Created By Pritam Jana 12 A",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Auth $diagText",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary.copy(alpha = 0.72f),
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun getAppSigningSha1(context: Context): String? = runCatching {
    val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_SIGNING_CERTIFICATES
        )
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_SIGNATURES
        )
    }
    val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        pkgInfo.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
    } else {
        @Suppress("DEPRECATION")
        pkgInfo.signatures?.firstOrNull()?.toByteArray()
    } ?: return null
    val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
    digest.joinToString(":") { "%02X".format(it) }
}.getOrNull()

private fun resolveDefaultWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier(
        "default_web_client_id",
        "string",
        context.packageName
    )
    if (resId == 0) return null
    return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(context, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: (String) -> Unit = {}
) {
    val activity = context.findActivity()
    if (activity == null) {
        onAuthError("Unable to launch Google Sign-In from current screen.")
        return
    }
    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null) {
        onAuthError("Google Sign-In configuration missing: add app/google-services.json before building the APK.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = try {
                credentialManager.getCredential(activity, primaryRequest).credential
            } catch (e: GetCredentialCancellationException) {
                throw e
            } catch (primaryErr: Exception) {
                Log.w(TAG, "Primary GetSignInWithGoogleOption failed (${primaryErr.javaClass.simpleName}), trying GetGoogleIdOption fallback", primaryErr)
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                credentialManager.getCredential(activity, fallbackRequest).credential
            }

            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type received.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
            val detail = e.message?.takeIf { it.isNotBlank() } ?: "cancelled by user or Play Services"
            onAuthCancelled("Google Sign-In did not complete: $detail")
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            onAuthError("${e.javaClass.simpleName}: ${e.localizedMessage ?: "Google Sign-In failed"}")
        }
    }
}

fun signOutFromGoogle(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onBeforeSignOut: suspend () -> Unit = {},
    onBeforeFirebaseSignOut: () -> Unit = {},
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                onBeforeSignOut()
            } catch (e: Exception) {
                Log.w(TAG, "Cleanup before sign-out warning: ${e.message}")
            }
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                onBeforeFirebaseSignOut()
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
