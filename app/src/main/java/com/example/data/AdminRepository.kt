package com.example.data

import android.content.Context
import com.example.R
import com.example.model.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        val ROOT_ADMIN_EMAILS = setOf(
            "amitafamily99@gmail.com",
            "pritamjana101@gmail.com"
        )
        fun isRootAdminEmail(email: String?): Boolean =
            !email.isNullOrBlank() && ROOT_ADMIN_EMAILS.any { it.equals(email, ignoreCase = true) }
        private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google first.")

    fun buildFallbackProfileFromAuth(pendingIntent: PendingAuthIntent): UserProfile? {
        val user = auth.currentUser ?: return null
        val uid = user.uid
        val email = (user.email ?: "$uid@medmesh.local").take(120)
        val fallbackName = pendingIntent.displayName.trim()
            .ifBlank { user.displayName?.trim().orEmpty() }
            .ifBlank { email.substringBefore("@") }
            .take(60)
            .padEnd(2, '_')
        val isRoot = isRootAdminEmail(email) && user.isEmailVerified
        return UserProfile(
            id = uid,
            userId = uid,
            displayName = fallbackName,
            email = email,
            role = if (isRoot) "ADMIN" else "USER",
            accountMode = pendingIntent.preferredAccountMode.ifBlank { "PATIENT" },
            status = "ACTIVE"
        )
    }

    suspend fun bootstrapAndSyncSignedInUser(pendingIntent: PendingAuthIntent): Result<UserProfile> {
        var path = "users"
        return try {
            val user = auth.currentUser ?: error("User not authenticated.")
            val uid = user.uid
            val email = (user.email ?: "$uid@medmesh.local").take(120)
            val fallbackName = pendingIntent.displayName.trim()
                .ifBlank { user.displayName?.trim().orEmpty() }
                .ifBlank { email.substringBefore("@") }
                .take(60)
                .padEnd(2, '_')

            val isRootAdmin = isRootAdminEmail(email) && user.isEmailVerified

            // 1. Check / redeem Admin Reference if user attempted Admin Login with a code
            val refCode = pendingIntent.adminReferenceCode.trim()
            var grantedViaReference = false
            if (refCode.isNotBlank()) {
                require(VALID_ID_REGEX.matches(refCode) && refCode.length in 4..40) {
                    "Admin reference must be 4-40 alphanumeric/dash/underscore characters."
                }
                path = "adminReferences/$refCode"
                val refSnap = db.collection("adminReferences").document(refCode).get().await()
                val refActive = refSnap.exists() && (refSnap.getBoolean("active") == true)
                if (!refActive) {
                    return Result.failure(IllegalArgumentException("Invalid or inactive Admin Reference code: $refCode"))
                }
                path = "admins/$uid"
                val adminSnap = db.collection("admins").document(uid).get().await()
                if (!adminSnap.exists()) {
                    val grantPayload = mapOf(
                        "uid" to uid,
                        "email" to email,
                        "referenceCode" to refCode,
                        "grantedBy" to "reference:$refCode",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("admins").document(uid).set(grantPayload).await()
                }
                grantedViaReference = true
            }

            // 2. If root admin, ensure /admins/{uid} doc exists
            path = "admins/$uid"
            val adminDoc = db.collection("admins").document(uid).get().await()
            val hasAdminDoc = adminDoc.exists() || grantedViaReference
            if (isRootAdmin && !adminDoc.exists()) {
                val rootGrant = mapOf(
                    "uid" to uid,
                    "email" to email,
                    "grantedBy" to "root_bootstrap",
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("admins").document(uid).set(rootGrant).await()
            }

            val isAdmin = isRootAdmin || hasAdminDoc

            // 3. Ensure /users/{uid} exists and stays synced with role
            path = "users/$uid"
            val userDocRef = db.collection("users").document(uid)
            val existingUserSnap = userDocRef.get().await()

            if (!existingUserSnap.exists()) {
                if (!isAdmin) {
                    val cfgSnap = db.collection("appConfig").document("global").get().await()
                    val allowReg = cfgSnap.getBoolean("allowNewRegistrations") ?: true
                    if (!allowReg) {
                        return Result.failure(IllegalStateException("New user creation is currently disabled by Administrator."))
                    }
                }
                val createPayload = mapOf(
                    "userId" to uid,
                    "displayName" to fallbackName,
                    "email" to email,
                    "role" to if (isAdmin) "ADMIN" else "USER",
                    "accountMode" to pendingIntent.preferredAccountMode.ifBlank { "PATIENT" },
                    "status" to "ACTIVE",
                    "createdByAdmin" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDocRef.set(createPayload).await()
            } else {
                val currentRole = existingUserSnap.getString("role") ?: "USER"
                if (isAdmin && currentRole != "ADMIN") {
                    userDocRef.update(
                        mapOf(
                            "role" to "ADMIN",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else if (pendingIntent.mode == AuthLoginMode.CREATE_USER && pendingIntent.displayName.isNotBlank()) {
                    userDocRef.update(
                        mapOf(
                            "displayName" to fallbackName,
                            "accountMode" to pendingIntent.preferredAccountMode,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // 4. If Admin and /appConfig/global doesn't exist yet, initialize default config
            if (isAdmin) {
                path = "appConfig/global"
                val cfgRef = db.collection("appConfig").document("global")
                if (!cfgRef.get().await().exists()) {
                    val defaultCfg = mapOf(
                        "configId" to "global",
                        "maintenanceMode" to false,
                        "allowNewRegistrations" to true,
                        "enableGroqAi" to true,
                        "enableGeminiVision" to true,
                        "enableElderCareMode" to true,
                        "enableChemistB2BMode" to true,
                        "globalAnnouncement" to "",
                        "outbreakAlertText" to "Viral fever & dengue platelet-care demand up 28% in your area",
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    cfgRef.set(defaultCfg).await()
                }
            }

            if (pendingIntent.mode == AuthLoginMode.ADMIN_LOGIN && !isAdmin) {
                return Result.failure(
                    SecurityException("This Google account is not an Administrator yet. Enter a valid Admin Reference code or ask an Administrator to promote your account.")
                )
            }

            val finalProfile = userDocRef.get().await()
                .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(
                    id = uid,
                    userId = uid,
                    displayName = fallbackName,
                    email = email,
                    role = if (isAdmin) "ADMIN" else "USER",
                    accountMode = pendingIntent.preferredAccountMode,
                    status = "ACTIVE"
                )
            Result.success(finalProfile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    unwrapAndLog(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeAppConfig(): Flow<AppConfig> = flow {
        val uid = requireUserId()
        val path = "appConfig/global"
        emitAll(
            db.collection("appConfig").document("global")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(AppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: AppConfig()
                    } else {
                        AppConfig()
                    }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.role == "ADMIN" }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAdminReferences(): Flow<List<AdminReference>> = flow {
        val uid = requireUserId()
        val path = "adminReferences"
        emitAll(
            db.collection("adminReferences")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminReference::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createManagedUser(
        displayName: String,
        email: String,
        role: String,
        accountMode: String
    ): Result<Unit> {
        val cleanName = displayName.trim()
        val cleanEmail = email.trim()
        if (cleanName.length !in 2..60) return Result.failure(IllegalArgumentException("Name must be 2–60 characters."))
        if (cleanEmail.length !in 3..120 || !cleanEmail.contains("@")) return Result.failure(IllegalArgumentException("Enter a valid email."))

        val newId = "usr_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val path = "users/$newId"
        return try {
            val adminUid = requireUserId()
            val validRole = if (role == "ADMIN") "ADMIN" else "USER"
            val payload = mapOf(
                "userId" to newId,
                "displayName" to cleanName,
                "email" to cleanEmail,
                "role" to validRole,
                "accountMode" to accountMode,
                "status" to "ACTIVE",
                "createdByAdmin" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(newId).set(payload).await()
            if (validRole == "ADMIN") {
                db.collection("admins").document(newId).set(
                    mapOf(
                        "uid" to newId,
                        "email" to cleanEmail,
                        "grantedBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun setUserAdminRole(target: UserProfile, makeAdmin: Boolean): Result<Unit> {
        val targetUid = target.userId.ifBlank { target.id }
        val path = "users/$targetUid"
        return try {
            val adminUid = requireUserId()
            require(targetUid.isNotBlank()) { "Target user ID missing" }
            if (makeAdmin) {
                val adminRef = db.collection("admins").document(targetUid)
                if (!adminRef.get().await().exists()) {
                    adminRef.set(
                        mapOf(
                            "uid" to targetUid,
                            "email" to target.email,
                            "grantedBy" to adminUid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else {
                db.collection("admins").document(targetUid).delete().await()
            }
            db.collection("users").document(targetUid).update(
                mapOf(
                    "role" to if (makeAdmin) "ADMIN" else "USER",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setUserStatus(targetUid: String, active: Boolean): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireUserId()
            require(targetUid.isNotBlank()) { "User ID required" }
            db.collection("users").document(targetUid).update(
                mapOf(
                    "status" to if (active) "ACTIVE" else "SUSPENDED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUser(targetUid: String): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            val currentUid = requireUserId()
            if (targetUid == currentUid) {
                return Result.failure(IllegalStateException("Cannot delete your own active admin account."))
            }
            db.collection("admins").document(targetUid).delete().await()
            db.collection("users").document(targetUid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createAdminReference(rawCode: String, rawLabel: String): Result<Unit> {
        val code = rawCode.trim()
        val label = rawLabel.trim().ifBlank { "Delegated Admin Reference" }.take(80)
        if (!VALID_ID_REGEX.matches(code) || code.length !in 4..40) {
            return Result.failure(IllegalArgumentException("Reference code must be 4–40 letters, digits, '-' or '_'"))
        }
        val path = "adminReferences/$code"
        return try {
            val uid = requireUserId()
            val refDoc = db.collection("adminReferences").document(code)
            if (refDoc.get().await().exists()) {
                return Result.failure(IllegalStateException("Admin Reference '$code' already exists."))
            }
            val payload = mapOf(
                "code" to code,
                "label" to label,
                "active" to true,
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp()
            )
            refDoc.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleAdminReference(code: String, active: Boolean): Result<Unit> {
        val path = "adminReferences/$code"
        return try {
            requireUserId()
            db.collection("adminReferences").document(code).update("active", active).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminReference(code: String): Result<Unit> {
        val path = "adminReferences/$code"
        return try {
            requireUserId()
            db.collection("adminReferences").document(code).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAppConfig(config: AppConfig): Result<Unit> {
        val path = "appConfig/global"
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "configId" to "global",
                "maintenanceMode" to config.maintenanceMode,
                "allowNewRegistrations" to config.allowNewRegistrations,
                "enableGroqAi" to config.enableGroqAi,
                "enableGeminiVision" to config.enableGeminiVision,
                "enableElderCareMode" to config.enableElderCareMode,
                "enableChemistB2BMode" to config.enableChemistB2BMode,
                "globalAnnouncement" to config.globalAnnouncement.take(240),
                "outbreakAlertText" to config.outbreakAlertText.take(240),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("appConfig").document("global").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun unwrapAndLog(
        error: Throwable,
        op: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
