package com.example.data

import android.content.Context
import com.example.R
import com.example.model.UserMedicineRecord
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class MedicineRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    fun observeUserMedicines(userId: String): Flow<List<UserMedicineRecord>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/medicines"
        emitAll(
            db.collection("users").document(userId).collection("medicines")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        val name = doc.getString("name") ?: return@mapNotNull null
                        UserMedicineRecord(
                            id = doc.getString("id") ?: doc.id,
                            userId = doc.getString("userId") ?: userId,
                            name = name,
                            salt = doc.getString("salt").orEmpty(),
                            dosage = doc.getString("dosage") ?: "1 tab daily",
                            period = doc.getString("period") ?: "MORNING",
                            tabletsLeft = (doc.getLong("tabletsLeft") ?: 10L).toInt(),
                            totalTablets = (doc.getLong("totalTablets") ?: 10L).toInt(),
                            daysToExpiry = (doc.getLong("daysToExpiry") ?: 180L).toInt(),
                            storageRule = doc.getString("storageRule") ?: "Store below 25°C in a dry place",
                            addToDailyGuard = doc.getBoolean("addToDailyGuard") ?: true
                        )
                    }
                }
                .catch { error ->
                    if (error is CancellationException) throw error
                    if (error is Exception) {
                        handleFirestoreError(error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveUserMedicine(record: UserMedicineRecord): Result<UserMedicineRecord> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val medId = record.id.ifBlank {
            "med_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        }
        val cleanName = record.name.trim().take(100)
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Medicine name cannot be empty"))
        }
        val finalRecord = record.copy(
            id = medId,
            userId = uid,
            name = cleanName,
            salt = record.salt.trim().take(120),
            dosage = record.dosage.trim().ifBlank { "1 tab daily" }.take(80),
            tabletsLeft = record.tabletsLeft.coerceIn(0, 1000),
            totalTablets = record.totalTablets.coerceIn(1, 1000).coerceAtLeast(record.tabletsLeft.coerceIn(1, 1000)),
            daysToExpiry = record.daysToExpiry.coerceIn(0, 3650),
            storageRule = record.storageRule.trim().ifBlank { "Store below 25°C in a dry place" }.take(120)
        )
        val path = "users/$uid/medicines/$medId"
        return try {
            val payload = mapOf(
                "id" to finalRecord.id,
                "userId" to uid,
                "name" to finalRecord.name,
                "salt" to finalRecord.salt,
                "dosage" to finalRecord.dosage,
                "period" to finalRecord.period,
                "tabletsLeft" to finalRecord.tabletsLeft,
                "totalTablets" to finalRecord.totalTablets,
                "daysToExpiry" to finalRecord.daysToExpiry,
                "storageRule" to finalRecord.storageRule,
                "addToDailyGuard" to finalRecord.addToDailyGuard,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("medicines").document(medId)
                .set(payload)
                .await()
            Result.success(finalRecord)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUserMedicine(medId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/medicines/$medId"
        return try {
            db.collection("users").document(uid).collection("medicines").document(medId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
