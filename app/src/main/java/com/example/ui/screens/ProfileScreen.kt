package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.data.model.PostItem
import com.example.data.model.UserProfile
import com.example.ui.components.UserProfileScreen

@Composable
fun ProfileScreen(
    profile: UserProfile,
    ownPosts: List<PostItem>,
    savedPosts: List<PostItem>,
    likedPosts: List<PostItem>,
    verifiedEmail: String?,
    requestedTab: Int?,
    onConsumeRequestedTab: () -> Unit,
    onOpenActivityLog: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVerificationBilling: () -> Unit,
    onEditProfile: () -> Unit,
    onNewPost: () -> Unit,
    onOpenPost: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    UserProfileScreen(
        profile = profile,
        uploadedPosts = ownPosts,
        savedPosts = savedPosts,
        likedPosts = likedPosts,
        verifiedEmail = verifiedEmail,
        requestedTab = requestedTab,
        onConsumeRequestedTab = onConsumeRequestedTab,
        onOpenActivityLog = onOpenActivityLog,
        onOpenSettings = onOpenSettings,
        onOpenVerificationBilling = onOpenVerificationBilling,
        onEditProfile = onEditProfile,
        onNewPost = onNewPost,
        onOpenPost = onOpenPost,
        modifier = modifier
    )
}
