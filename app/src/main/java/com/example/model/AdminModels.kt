package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AuthLoginMode(val label: String) {
    USER_SIGN_IN("User Login"),
    CREATE_USER("Create User"),
    ADMIN_LOGIN("Administrator")
}

data class PendingAuthIntent(
    val mode: AuthLoginMode = AuthLoginMode.USER_SIGN_IN,
    val displayName: String = "",
    val preferredAccountMode: String = "PATIENT",
    val adminReferenceCode: String = ""
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = "USER",
    val accountMode: String = "PATIENT",
    val status: String = "ACTIVE",
    val createdByAdmin: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminGrant(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val referenceCode: String? = null,
    val grantedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminReference(
    @DocumentId val id: String = "",
    val code: String = "",
    val label: String = "",
    val active: Boolean = true,
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "",
    val configId: String = "global",
    val maintenanceMode: Boolean = false,
    val allowNewRegistrations: Boolean = true,
    val enableGroqAi: Boolean = true,
    val enableGeminiVision: Boolean = true,
    val enableElderCareMode: Boolean = true,
    val enableChemistB2BMode: Boolean = true,
    val globalAnnouncement: String = "",
    val outbreakAlertText: String = "Viral fever & dengue platelet-care demand up 28% in your area",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)
