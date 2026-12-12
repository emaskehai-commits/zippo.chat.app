package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AspectRatioOption
import com.example.data.model.ExploreCategory
import com.example.data.model.PhotoFilter
import com.example.data.model.PostItem
import com.example.data.model.UserProfile
import com.example.ui.theme.LocalZippoColors
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ZippoTheme
import com.example.ui.theme.ZippoVerifiedBlue

/**
 * Reusable User Profile screen component displaying the user's avatar, bio,
 * follower/post stats, Instagram-style Settings menu, paid verification CTA,
 * and a 3-column grid gallery of uploaded photos.
 */
@Composable
fun UserProfileScreen(
    profile: UserProfile,
    uploadedPosts: List<PostItem>,
    savedPosts: List<PostItem> = emptyList(),
    likedPosts: List<PostItem> = emptyList(),
    verifiedEmail: String? = null,
    requestedTab: Int? = null,
    onConsumeRequestedTab: () -> Unit = {},
    onOpenActivityLog: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    onOpenVerificationBilling: (() -> Unit)? = null,
    onEditProfile: () -> Unit,
    onNewPost: () -> Unit,
    onOpenPost: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val zippoColors = LocalZippoColors.current
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(requestedTab) {
        if (requestedTab != null) {
            selectedTab = requestedTab.coerceIn(0, 2)
            onConsumeRequestedTab()
        }
    }

    val displayedPosts = when (selectedTab) {
        0 -> uploadedPosts
        1 -> savedPosts
        else -> likedPosts
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .widthIn(max = 680.dp)
            .testTag("user_profile_screen"),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item(span = { GridItemSpan(3) }) {
            UserProfileHeader(
                profile = profile,
                postsCount = uploadedPosts.size,
                verifiedEmail = verifiedEmail,
                onOpenActivityLog = onOpenActivityLog,
                onOpenSettings = onOpenSettings,
                onOpenVerificationBilling = onOpenVerificationBilling,
                onEditProfile = onEditProfile,
                onNewPost = onNewPost
            )
        }

        item(span = { GridItemSpan(3) }) {
            Column {
                HorizontalDivider(thickness = 0.5.dp, color = zippoColors.subtleDivider)
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.GridOn,
                                contentDescription = stringResource(R.string.profile_tab_posts)
                            )
                        },
                        modifier = Modifier.testTag("profile_tab_posts")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == 1) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(R.string.profile_tab_saved)
                            )
                        },
                        modifier = Modifier.testTag("profile_tab_saved")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == 2) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(R.string.profile_tab_liked)
                            )
                        },
                        modifier = Modifier.testTag("profile_tab_liked")
                    )
                }
            }
        }

        if (displayedPosts.isEmpty()) {
            item(span = { GridItemSpan(3) }) {
                val emptyText = when (selectedTab) {
                    0 -> stringResource(R.string.profile_empty_posts)
                    1 -> stringResource(R.string.profile_empty_saved)
                    else -> stringResource(R.string.profile_empty_liked)
                }
                EmptyGalleryState(
                    message = emptyText,
                    showUploadCta = selectedTab == 0,
                    onNewPost = onNewPost
                )
            }
        } else {
            items(
                items = displayedPosts,
                key = { "${selectedTab}_${it.id}" }
            ) { post ->
                ProfilePhotoGridTile(
                    post = post,
                    onClick = { onOpenPost(post.id) }
                )
            }
        }
    }
}

@Composable
fun UserProfileHeader(
    profile: UserProfile,
    postsCount: Int,
    verifiedEmail: String? = null,
    onOpenActivityLog: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    onOpenVerificationBilling: (() -> Unit)? = null,
    onEditProfile: () -> Unit,
    onNewPost: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Instagram-style Top Handle Bar (+ New Post, Activity Log & Settings Hamburger)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "@${profile.handle}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("profile_handle_text")
                )
                if (profile.isVerified) {
                    Spacer(modifier = Modifier.width(6.dp))
                    VerifiedBadge(modifier = Modifier.size(18.dp))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onNewPost,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("profile_new_post_pill")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddBox,
                        contentDescription = stringResource(R.string.profile_new_post),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                if (onOpenActivityLog != null) {
                    IconButton(
                        onClick = onOpenActivityLog,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_activity_log_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = stringResource(R.string.cd_activity_log),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                if (onOpenSettings != null) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = stringResource(R.string.cd_settings_menu),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Avatar & Counters
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StoryAvatar(
                avatarKey = profile.avatarKey,
                username = profile.handle,
                size = 86.dp,
                hasUnseenStory = true,
                onClick = onEditProfile,
                modifier = Modifier.testTag("profile_avatar")
            )
            Spacer(modifier = Modifier.width(20.dp))
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ProfileStatCounter(
                    count = postsCount.toString(),
                    label = stringResource(R.string.profile_posts)
                )
                ProfileStatCounter(
                    count = formatCompactCount(profile.followersCount),
                    label = stringResource(R.string.profile_followers)
                )
                ProfileStatCounter(
                    count = profile.followingCount.toString(),
                    label = stringResource(R.string.profile_following)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Display Name & Bio
        Text(
            text = profile.displayName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.testTag("profile_display_name")
        )
        if (profile.bio.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = profile.bio,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("profile_bio_text")
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Action Buttons (Edit Profile, New Post, and Get Verified / Verified Status)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onEditProfile,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("edit_profile_button")
            ) {
                Text(stringResource(R.string.profile_edit), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = onNewPost,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("profile_upload_button")
            ) {
                Text(stringResource(R.string.profile_new_post), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (onOpenVerificationBilling != null) {
                Button(
                    onClick = onOpenVerificationBilling,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (profile.isVerified) {
                            ZippoVerifiedBlue.copy(alpha = 0.18f)
                        } else {
                            ZippoVerifiedBlue
                        },
                        contentColor = if (profile.isVerified) ZippoVerifiedBlue else Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("profile_get_verified_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (profile.isVerified) {
                            stringResource(R.string.profile_verified_member)
                        } else {
                            stringResource(R.string.profile_get_verified)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (!verifiedEmail.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Google-Confirmed • 14+ Eligible",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = verifiedEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfilePhotoGridTile(
    post: PostItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .testTag("profile_grid_item_${post.id}")
    ) {
        ZippoMediaImage(
            mediaKey = post.mediaKey,
            contentDescription = "Uploaded photo by ${post.authorHandle}",
            filter = post.filter,
            modifier = Modifier.fillMaxSize()
        )
        if (post.isCarousel) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.6f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Collections,
                    contentDescription = "Carousel post",
                    tint = Color.White,
                    modifier = Modifier
                        .padding(4.dp)
                        .size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyGalleryState(
    message: String,
    showUploadCta: Boolean,
    onNewPost: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 44.dp, horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.PhotoCamera,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(42.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (showUploadCta) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onNewPost,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    )
                ) {
                    Text(stringResource(R.string.upload_select_photo_btn))
                }
            }
        }
    }
}

@Composable
private fun ProfileStatCounter(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun UserProfileScreenDarkPreview() {
    val sampleProfile = UserProfile(
        handle = "alex.zippo",
        displayName = "Alex Rivera",
        bio = "Chasing light, neon reflections & quiet espresso mornings.",
        avatarKey = "drawable:cyber_studio",
        followersCount = 1284,
        followingCount = 318
    )
    val samplePosts = listOf(
        PostItem(
            id = "p1",
            authorHandle = "alex.zippo",
            authorName = "Alex Rivera",
            authorAvatarKey = "drawable:cyber_studio",
            isVerified = true,
            isOwnPost = true,
            location = "Brooklyn, NY",
            mediaKeys = listOf("drawable:cyber_studio", "drawable:neon_tokyo"),
            filter = PhotoFilter.VELVET,
            aspectRatio = AspectRatioOption.PORTRAIT_4_5,
            caption = "Darkroom sessions",
            category = ExploreCategory.STUDIO,
            likesCount = 240,
            isLiked = true,
            isBookmarked = false,
            createdAtMillis = 0L
        )
    )
    ZippoTheme(themeMode = ThemeMode.DARK) {
        UserProfileScreen(
            profile = sampleProfile,
            uploadedPosts = samplePosts,
            onEditProfile = {},
            onNewPost = {},
            onOpenPost = {}
        )
    }
}
