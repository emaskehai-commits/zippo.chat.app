package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccountDoc(
    val uid: String = "",
    val displayName: String = "",
    val handle: String = "",
    val email: String = "",
    val bio: String = "",
    val avatarKey: String = "drawable:cyber_studio",
    val accountMode: String = "new_user",
    val securityVerified: Boolean = true,
    val ageVerified: Boolean = false,
    val birthYear: Int = 2000,
    val verifiedBadgeActive: Boolean = false,
    val verificationPlan: String = "none",
    val termsAccepted: Boolean = true,
    val termsVersion: String = "2026.1",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicketDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "Account & Security",
    val subject: String = "",
    val description: String = "",
    val contactEmail: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null
)
