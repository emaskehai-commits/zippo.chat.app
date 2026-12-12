package com.example.ui

import android.content.Intent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.billing.BillingUiState
import com.example.ui.screens.ActivityBottomSheet
import com.example.ui.screens.ActivityLogScreen
import com.example.ui.screens.CommentsBottomSheet
import com.example.ui.screens.CreatorProfileOverlay
import com.example.ui.screens.DirectChatOverlay
import com.example.ui.screens.DirectInboxOverlay
import com.example.ui.screens.EditProfileBottomSheet
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.InstagramSettingsScreen
import com.example.ui.screens.PostDetailOverlay
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ShareToDmBottomSheet
import com.example.ui.screens.SpotlightScreen
import com.example.ui.screens.StoryViewerOverlay
import com.example.ui.screens.SupportAndLegalOverlay
import com.example.ui.screens.UploadComposerScreen
import com.example.ui.screens.VerificationBillingScreen
import com.example.ui.theme.LocalZippoColors
import com.example.ui.theme.ZippoAmber
import com.example.ui.theme.ZippoCoral
import com.example.ui.viewmodel.AuthUiState
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.ZippoEvent
import com.example.ui.viewmodel.ZippoTab
import com.example.ui.viewmodel.ZippoUiState
import com.example.ui.viewmodel.ZippoViewModel
import kotlinx.coroutines.flow.collectLatest

private data class NavDestination(
    val tab: ZippoTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navDestinations = listOf(
    NavDestination(ZippoTab.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(ZippoTab.EXPLORE, R.string.nav_explore, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_explore"),
    NavDestination(ZippoTab.UPLOAD, R.string.nav_upload, Icons.Filled.AddBox, Icons.Outlined.AddBox, "nav_upload"),
    NavDestination(ZippoTab.SPOTLIGHT, R.string.nav_spotlight, Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle, "nav_spotlight"),
    NavDestination(ZippoTab.PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
)

private fun NavHostController.navigateToZippoTab(tab: ZippoTab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun ZippoApp(
    uiState: ZippoUiState,
    viewModel: ZippoViewModel,
    authUiState: AuthUiState,
    billingState: BillingUiState,
    authViewModel: AuthViewModel,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val feedListState = rememberLazyListState()
    val zippoColors = LocalZippoColors.current
    var requestedProfileTab by remember { mutableStateOf<Int?>(null) }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ZippoTab.HOME.route

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is ZippoEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                ZippoEvent.ScrollFeedToTop -> feedListState.animateScrollToItem(0)
                is ZippoEvent.NavigateTo -> navController.navigateToZippoTab(event.tab)
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isWideLayout) {
                    Column {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = zippoColors.subtleDivider
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.background,
                            tonalElevation = 0.dp,
                            windowInsets = NavigationBarDefaults.windowInsets
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = currentRoute == dest.tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navController.navigateToZippoTab(dest.tab) },
                                    icon = {
                                        if (dest.tab == ZippoTab.UPLOAD) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (selected) {
                                                            Brush.linearGradient(listOf(ZippoCoral, ZippoAmber))
                                                        } else {
                                                            Brush.linearGradient(
                                                                listOf(
                                                                    zippoColors.elevatedSurface,
                                                                    zippoColors.elevatedSurface
                                                                )
                                                            )
                                                        }
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = stringResource(dest.labelRes),
                                                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onBackground,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    alwaysShowLabel = false,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideLayout) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        navDestinations.forEach { dest ->
                            val selected = currentRoute == dest.tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navController.navigateToZippoTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ZippoTab.HOME.route,
                        enterTransition = { EnterTransition.None },
                        exitTransition = { ExitTransition.None },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(ZippoTab.HOME.route) {
                            HomeFeedScreen(
                                posts = uiState.posts,
                                stories = uiState.stories,
                                themeMode = uiState.themeMode,
                                listState = feedListState,
                                onCycleTheme = viewModel::cycleThemeMode,
                                onOpenNotifications = { viewModel.openActivitySheet(true) },
                                onOpenDirectInbox = { viewModel.openDirectInbox(true) },
                                onAddStoryClick = { viewModel.openUploadAsStory(true) },
                                onOpenStory = viewModel::openStory,
                                onOpenCreator = viewModel::openCreatorProfile,
                                onToggleLike = viewModel::toggleLike,
                                onDoubleTapLike = viewModel::doubleTapLike,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOpenComments = viewModel::openComments,
                                onAddCaption = viewModel::addCaptionToPost,
                                onShareToDm = { post -> viewModel.openShareToDm(post) },
                                onDeletePost = viewModel::deletePost,
                                onNotify = viewModel::notifyMessage
                            )
                        }

                        composable(ZippoTab.EXPLORE.route) {
                            ExploreScreen(
                                query = uiState.exploreQuery,
                                selectedCategory = uiState.exploreCategory,
                                posts = uiState.filteredExplorePosts,
                                onQueryChange = viewModel::setExploreQuery,
                                onCategorySelected = viewModel::setExploreCategory,
                                onOpenPost = viewModel::openPostDetail
                            )
                        }

                        composable(ZippoTab.UPLOAD.route) {
                            UploadComposerScreen(
                                draft = uiState.uploadDraft,
                                createCameraUri = viewModel::createCameraCaptureUri,
                                onAddPickedUris = viewModel::addUploadPickedUris,
                                onToggleSample = viewModel::toggleSampleDrawable,
                                onAddAllSamples = viewModel::addAllSamples,
                                onRemovePickedAt = viewModel::removePickedUriAt,
                                onRemoveSampleKey = viewModel::removeSampleKey,
                                onSetStoryMode = viewModel::setUploadModeStory,
                                onFilterSelected = viewModel::setUploadFilter,
                                onAspectRatioSelected = viewModel::setUploadAspectRatio,
                                onCaptionChanged = viewModel::setUploadCaption,
                                onLocationChanged = viewModel::setUploadLocation,
                                onClearDraft = viewModel::clearUploadDraft,
                                onPublish = viewModel::publishDraft
                            )
                        }

                        composable(ZippoTab.SPOTLIGHT.route) {
                            SpotlightScreen(
                                posts = uiState.posts,
                                onOpenCreator = viewModel::openCreatorProfile,
                                onToggleLike = viewModel::toggleLike,
                                onDoubleTapLike = viewModel::doubleTapLike,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOpenComments = viewModel::openComments,
                                onShareToDm = { post -> viewModel.openShareToDm(post) },
                                onUploadClick = { viewModel.openUploadAsStory(false) }
                            )
                        }

                        composable(ZippoTab.PROFILE.route) {
                            ProfileScreen(
                                profile = uiState.userProfile,
                                ownPosts = uiState.ownPosts,
                                savedPosts = uiState.savedPosts,
                                likedPosts = uiState.likedPosts,
                                verifiedEmail = authUiState.currentUser?.email ?: authUiState.accountDoc?.email,
                                requestedTab = requestedProfileTab,
                                onConsumeRequestedTab = { requestedProfileTab = null },
                                onOpenActivityLog = { viewModel.openActivityLogScreen(true) },
                                onOpenSettings = { viewModel.openSettingsScreen(true) },
                                onOpenVerificationBilling = { viewModel.openVerificationBilling(true) },
                                onEditProfile = { viewModel.openEditProfile(true) },
                                onNewPost = { viewModel.openUploadAsStory(false) },
                                onOpenPost = viewModel::openPostDetail
                            )
                        }
                    }
                }
            }
        }

        // Full-Screen Activity Log Overlay (placed beneath Creator/Post detail so tapping entries drills down smoothly)
        if (uiState.showActivityLogScreen) {
            ActivityLogScreen(
                entries = uiState.activityLogs,
                onClose = { viewModel.openActivityLogScreen(false) },
                onOpenPost = viewModel::openPostDetail,
                onOpenCreator = viewModel::openCreatorProfile,
                onDeleteEntry = viewModel::deleteActivityLog,
                onClearAll = viewModel::clearActivityLogs
            )
        }

        // Full-Screen Creator Profile Overlay
        uiState.selectedCreator?.let { creator ->
            val creatorPosts = uiState.posts.filter { it.authorHandle == creator.handle }
            CreatorProfileOverlay(
                creator = creator,
                creatorPosts = creatorPosts,
                onBack = viewModel::closeCreatorProfile,
                onToggleFollow = { viewModel.toggleFollowCreator(creator) },
                onMessageCreator = { viewModel.openDmThread(creator.handle) },
                onOpenPost = viewModel::openPostDetail
            )
        }

        // Full-Screen Post Detail Overlay
        uiState.selectedPost?.let { post ->
            PostDetailOverlay(
                post = post,
                onBack = viewModel::closePostDetail,
                onOpenCreator = { viewModel.openCreatorProfile(post.authorHandle) },
                onToggleLike = { viewModel.toggleLike(post) },
                onDoubleTapLike = { viewModel.doubleTapLike(post) },
                onToggleBookmark = { viewModel.toggleBookmark(post) },
                onOpenComments = { viewModel.openComments(post.id) },
                onAddCaption = { caption -> viewModel.addCaptionToPost(post, caption) },
                onShareToDm = { viewModel.openShareToDm(post) },
                onDeletePost = { viewModel.deletePost(post.id) },
                onNotify = viewModel::notifyMessage
            )
        }

        // Direct Messages Inbox & Chat Thread Overlays
        if (uiState.showDirectInbox) {
            val activeThread = uiState.activeDmThread
            if (activeThread != null) {
                DirectChatOverlay(
                    thread = activeThread,
                    ownHandle = uiState.userProfile.handle,
                    onBack = viewModel::closeDmThread,
                    onOpenCreator = {
                        viewModel.openDirectInbox(false)
                        viewModel.openCreatorProfile(activeThread.peerHandle)
                    },
                    onSendMessage = { text ->
                        viewModel.sendDirectMessage(activeThread.peerHandle, text)
                    }
                )
            } else {
                DirectInboxOverlay(
                    threads = uiState.directThreads,
                    ownHandle = uiState.userProfile.handle,
                    onBack = { viewModel.openDirectInbox(false) },
                    onOpenThread = viewModel::openDmThread
                )
            }
        }

        // Full-Screen Immersive Story Viewer
        uiState.activeStoryIndex?.let { index ->
            StoryViewerOverlay(
                stories = uiState.stories,
                currentIndex = index,
                onStep = viewModel::stepStory,
                onReplyStory = viewModel::replyToStory,
                onClose = viewModel::closeStory
            )
        }

        // Share Post to DM Sheet
        uiState.sharePostToDm?.let { post ->
            ShareToDmBottomSheet(
                post = post,
                threads = uiState.directThreads,
                onDismiss = { viewModel.openShareToDm(null) },
                onSendToCreator = { handle -> viewModel.sharePostToCreator(handle, post) },
                onSystemShare = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "${post.authorHandle} on Zippo: ${post.caption}"
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share via Zippo"))
                }
            )
        }

        // Comments Modal Sheet
        uiState.activeCommentsPost?.let { post ->
            CommentsBottomSheet(
                post = post,
                onDismiss = viewModel::closeComments,
                onAddComment = { text -> viewModel.addComment(post.id, text) }
            )
        }

        // Edit Profile Modal Sheet
        if (uiState.showEditProfile) {
            EditProfileBottomSheet(
                profile = uiState.userProfile,
                onDismiss = { viewModel.openEditProfile(false) },
                onSave = { displayName, handle, bio, avatarUri ->
                    viewModel.saveProfile(
                        displayName = displayName,
                        handle = handle,
                        bio = bio,
                        pickedAvatarUri = avatarUri,
                        onSavedAvatarKey = { savedAvatarKey ->
                            authViewModel.syncProfileToCloud(
                                displayName = displayName,
                                handle = handle,
                                bio = bio,
                                avatarKey = savedAvatarKey
                            )
                        }
                    )
                }
            )
        }

        // Activity / Notifications Modal Sheet
        if (uiState.showActivitySheet) {
            ActivityBottomSheet(
                notifications = uiState.notifications,
                onOpenFullActivityLog = { viewModel.openActivityLogScreen(true) },
                onDismiss = { viewModel.openActivitySheet(false) }
            )
        }

        // Instagram-style Settings and activity Screen
        if (uiState.showSettingsScreen) {
            InstagramSettingsScreen(
                profile = uiState.userProfile,
                verifiedEmail = authUiState.currentUser?.email ?: authUiState.accountDoc?.email,
                themeMode = uiState.themeMode,
                settingsState = uiState.settingsState,
                onClose = { viewModel.openSettingsScreen(false) },
                onEditProfile = { viewModel.openEditProfile(true) },
                onOpenSavedPosts = {
                    requestedProfileTab = 1
                    navController.navigateToZippoTab(ZippoTab.PROFILE)
                },
                onOpenActivity = { viewModel.openActivityLogScreen(true) },
                onOpenVerificationBilling = { viewModel.openVerificationBilling(true) },
                onSelectThemeMode = viewModel::setThemeMode,
                onTogglePrivateAccount = viewModel::setPrivateAccount,
                onToggleActivityStatus = viewModel::setShowActivityStatus,
                onToggleCommentsFromEveryone = viewModel::setAllowCommentsFromEveryone,
                onToggleTagsAndMentions = viewModel::setAllowTagsAndMentions,
                onToggleHighQualityUploads = viewModel::setHighQualityUploads,
                onTogglePushLikes = viewModel::setPushLikesEnabled,
                onTogglePushComments = viewModel::setPushCommentsEnabled,
                onTogglePushDm = viewModel::setPushDmEnabled,
                onToggleSecurityAlerts = viewModel::setSecurityAlertsEnabled,
                onOpenInfo = { section -> authViewModel.openInfoSection(section) },
                onSignOut = onSignOut
            )
        }

        // Zippo Verified Paid Billing Screen (Google Play Billing)
        if (uiState.showVerificationBilling) {
            VerificationBillingScreen(
                profile = uiState.userProfile,
                billingState = billingState,
                onSubscribe = authViewModel::launchVerificationPurchase,
                onRefreshPurchases = authViewModel::refreshBillingPurchases,
                onClearStatus = authViewModel::clearBillingStatus,
                onClose = { viewModel.openVerificationBilling(false) }
            )
        }

        // Support, Help Center, Terms & Privacy Overlay
        authUiState.activeInfoSection?.let { section ->
            SupportAndLegalOverlay(
                initialSection = section,
                userEmail = authUiState.currentUser?.email ?: authUiState.accountDoc?.email.orEmpty(),
                isSignedIn = authUiState.currentUser != null,
                tickets = authUiState.supportTickets,
                isSubmittingTicket = authUiState.isSubmittingTicket,
                ticketStatusMessage = authUiState.ticketStatusMessage,
                onSelectSection = { authViewModel.openInfoSection(it) },
                onSubmitTicket = authViewModel::submitSupportTicket,
                onClearTicketStatus = authViewModel::clearTicketStatus,
                onClose = { authViewModel.openInfoSection(null) }
            )
        }
    }
}
