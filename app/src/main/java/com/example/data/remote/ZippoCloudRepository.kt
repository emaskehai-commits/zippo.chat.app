package com.example.data.remote

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ZippoCloudRepository(
    context: Context
) {
    private val db: FirebaseFirestore = zippoFirestore(context.applicationContext)

    fun observeUserAccount(uid: String): Flow<UserAccountDoc?> = callbackFlow {
        val docRef = db.collection("users").document(uid)
        val registration = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("ZippoCloudRepo", "Failed to observe user account at users/$uid", error)
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                val doc = snapshot.toObject(
                    UserAccountDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                trySend(doc)
            } else {
                trySend(null)
            }
        }
        awaitClose { registration.remove() }
    }

    suspend fun upsertUserAccountAfterGoogleConfirm(
        uid: String,
        displayName: String,
        email: String,
        accountMode: String,
        birthYear: Int,
        verifiedBadgeActive: Boolean = false,
        verificationPlan: String = "none",
        defaultBio: String = "Chasing light, neon reflections & quiet espresso mornings.",
        defaultAvatarKey: String = "drawable:cyber_studio"
    ): Result<UserAccountDoc> {
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val sanitizedName = displayName.trim().ifBlank { "Zippo Creator" }.take(80)
            val sanitizedEmail = email.trim().lowercase().take(160)
            val sanitizedMode = if (accountMode == "returning_user") "returning_user" else "new_user"
            val sanitizedBirthYear = birthYear.coerceAtLeast(1900)
            val sanitizedPlan = verificationPlan.trim().ifBlank { "none" }.take(64)

            if (!existing.exists()) {
                val derivedHandle = sanitizedName
                    .lowercase()
                    .replace(Regex("[^a-z0-9._]"), ".")
                    .replace(Regex("\\.+"), ".")
                    .trim('.')
                    .ifBlank { "zippo.user" }
                    .take(32)

                val data = hashMapOf(
                    "uid" to uid,
                    "displayName" to sanitizedName,
                    "handle" to derivedHandle,
                    "email" to sanitizedEmail,
                    "bio" to defaultBio.take(240),
                    "avatarKey" to defaultAvatarKey.take(500),
                    "accountMode" to sanitizedMode,
                    "securityVerified" to true,
                    "ageVerified" to true,
                    "birthYear" to sanitizedBirthYear,
                    "verifiedBadgeActive" to verifiedBadgeActive,
                    "verificationPlan" to sanitizedPlan,
                    "termsAccepted" to true,
                    "termsVersion" to TERMS_VERSION,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(data).await()
                Result.success(
                    UserAccountDoc(
                        uid = uid,
                        displayName = sanitizedName,
                        handle = derivedHandle,
                        email = sanitizedEmail,
                        bio = defaultBio.take(240),
                        avatarKey = defaultAvatarKey.take(500),
                        accountMode = sanitizedMode,
                        securityVerified = true,
                        ageVerified = true,
                        birthYear = sanitizedBirthYear,
                        verifiedBadgeActive = verifiedBadgeActive,
                        verificationPlan = sanitizedPlan,
                        termsAccepted = true,
                        termsVersion = TERMS_VERSION
                    )
                )
            } else {
                val existingVerified = existing.getBoolean("verifiedBadgeActive") ?: false
                val existingPlan = existing.getString("verificationPlan") ?: "none"
                val finalVerified = existingVerified || verifiedBadgeActive
                val finalPlan = if (verifiedBadgeActive) sanitizedPlan else existingPlan

                val updates = hashMapOf<String, Any>(
                    "displayName" to sanitizedName,
                    "email" to sanitizedEmail,
                    "accountMode" to sanitizedMode,
                    "securityVerified" to true,
                    "ageVerified" to true,
                    "birthYear" to sanitizedBirthYear,
                    "verifiedBadgeActive" to finalVerified,
                    "verificationPlan" to finalPlan,
                    "termsAccepted" to true,
                    "termsVersion" to TERMS_VERSION,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
                val updatedSnap = docRef.get().await()
                val doc = updatedSnap.toObject(
                    UserAccountDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserAccountDoc(
                    uid = uid,
                    displayName = sanitizedName,
                    email = sanitizedEmail,
                    accountMode = sanitizedMode,
                    ageVerified = true,
                    birthYear = sanitizedBirthYear,
                    verifiedBadgeActive = finalVerified,
                    verificationPlan = finalPlan
                )
                Result.success(doc)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("ZippoCloudRepo", "Failed to upsert user account", e)
            runCatching { handleFirestoreError(e, OperationType.WRITE, path) }
            Result.failure(e)
        }
    }

    suspend fun updateAgeVerification(uid: String, birthYear: Int): Result<Unit> {
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    hashMapOf<String, Any>(
                        "ageVerified" to true,
                        "birthYear" to birthYear,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("ZippoCloudRepo", "Failed to update age verification", e)
            runCatching { handleFirestoreError(e, OperationType.UPDATE, path) }
            Result.failure(e)
        }
    }

    suspend fun updateVerificationSubscription(
        uid: String,
        active: Boolean,
        planId: String
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    hashMapOf<String, Any>(
                        "verifiedBadgeActive" to active,
                        "verificationPlan" to planId.ifBlank { "none" }.take(64),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("ZippoCloudRepo", "Failed to update verification subscription", e)
            runCatching { handleFirestoreError(e, OperationType.UPDATE, path) }
            Result.failure(e)
        }
    }

    suspend fun syncProfileMetadata(
        uid: String,
        displayName: String,
        handle: String,
        bio: String,
        avatarKey: String
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val updates = hashMapOf<String, Any>(
                "displayName" to displayName.trim().ifBlank { "Zippo Creator" }.take(80),
                "handle" to handle.trim().lowercase().ifBlank { "zippo.user" }.take(40),
                "bio" to bio.trim().take(240),
                "avatarKey" to avatarKey.take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("ZippoCloudRepo", "Failed to sync profile metadata", e)
            runCatching { handleFirestoreError(e, OperationType.UPDATE, path) }
            Result.failure(e)
        }
    }

    fun observeSupportTickets(uid: String): Flow<List<SupportTicketDoc>> = callbackFlow {
        val query = db.collection("users")
            .document(uid)
            .collection("support_tickets")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(25)

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("ZippoCloudRepo", "Failed to observe support tickets", error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(
                    SupportTicketDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }.orEmpty()
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    suspend fun submitSupportTicket(
        uid: String,
        category: String,
        subject: String,
        description: String,
        contactEmail: String
    ): Result<String> {
        val ticketId = "ticket_${UUID.randomUUID()}"
        val path = "users/$uid/support_tickets/$ticketId"
        return try {
            val payload = hashMapOf(
                "userId" to uid,
                "category" to category.trim().ifBlank { "Account & Security" }.take(50),
                "subject" to subject.trim().take(120),
                "description" to description.trim().take(1500),
                "contactEmail" to contactEmail.trim().lowercase().take(160),
                "status" to "open",
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("users")
                .document(uid)
                .collection("support_tickets")
                .document(ticketId)
                .set(payload)
                .await()
            Result.success(ticketId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("ZippoCloudRepo", "Failed to submit support ticket", e)
            runCatching { handleFirestoreError(e, OperationType.CREATE, path) }
            Result.failure(e)
        }
    }

    companion object {
        const val TERMS_VERSION = "2026.1"
    }
}
