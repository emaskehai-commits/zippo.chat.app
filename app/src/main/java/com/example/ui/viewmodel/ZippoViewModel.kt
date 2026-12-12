package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.ZippoDatabase
import com.example.data.model.ActivityLogEntry
import com.example.data.model.AspectRatioOption
import com.example.data.model.CreatorProfile
import com.example.data.model.DirectThread
import com.example.data.model.ExploreCategory
import com.example.data.model.NotificationItem
import com.example.data.model.PhotoFilter
import com.example.data.model.PostItem
import com.example.data.model.StoryItem
import com.example.data.model.UserProfile
import com.example.data.preferences.ThemePreferences
import com.example.data.preferences.ZippoSettingsState
import com.example.data.repository.ZippoRepository
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ZippoTab(val route: String) {
    HOME("home"),
    EXPLORE("explore"),
    UPLOAD("upload"),
    SPOTLIGHT("spotlight"),
    PROFILE("profile")
}

data class UploadDraftState(
    val pickedUris: List<Uri> = emptyList(),
    val sampleDrawableKeys: List<String> = emptyList(),
    val filter: PhotoFilter = PhotoFilter.ORIGINAL,
    val aspectRatio: AspectRatioOption = AspectRatioOption.PORTRAIT_4_5,
    val caption: String = "",
    val location: String = "",
    val asStoryOnly: Boolean = false,
    val isPublishing: Boolean = false
) {
    val totalCount: Int get() = pickedUris.size + sampleDrawableKeys.size
    val hasMedia: Boolean get() = totalCount > 0
}

data class ZippoUiState(
    val activeTab: ZippoTab = ZippoTab.HOME,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val settingsState: ZippoSettingsState = ZippoSettingsState(),
    val posts: List<PostItem> = emptyList(),
    val stories: List<StoryItem> = emptyList(),
    val creators: List<CreatorProfile> = emptyList(),
    val directThreads: List<DirectThread> = emptyList(),
    val activityLogs: List<ActivityLogEntry> = emptyList(),
    val userProfile: UserProfile = UserProfile(
        handle = "alex.zippo",
        displayName = "Alex Rivera",
        bio = "Chasing light, neon reflections & quiet espresso mornings.",
        avatarKey = "drawable:cyber_studio",
        followersCount = 1284,
        followingCount = 318,
        isVerified = false
    ),
    val exploreQuery: String = "",
    val exploreCategory: ExploreCategory = ExploreCategory.FOR_YOU,
    val uploadDraft: UploadDraftState = UploadDraftState(),
    val activeStoryIndex: Int? = null,
    val activeCommentsPostId: String? = null,
    val selectedPostId: String? = null,
    val selectedCreatorHandle: String? = null,
    val showDirectInbox: Boolean = false,
    val activeDmPeerHandle: String? = null,
    val sharePostToDm: PostItem? = null,
    val showEditProfile: Boolean = false,
    val showActivitySheet: Boolean = false,
    val showActivityLogScreen: Boolean = false,
    val showSettingsScreen: Boolean = false,
    val showVerificationBilling: Boolean = false,
    val notifications: List<NotificationItem> = defaultNotifications()
) {
    val activeCommentsPost: PostItem?
        get() = activeCommentsPostId?.let { id -> posts.find { it.id == id } }

    val selectedPost: PostItem?
        get() = selectedPostId?.let { id -> posts.find { it.id == id } }

    val selectedCreator: CreatorProfile?
        get() = selectedCreatorHandle?.let { h -> creators.find { it.handle == h } }

    val activeDmThread: DirectThread?
        get() = activeDmPeerHandle?.let { h -> directThreads.find { it.peerHandle == h } }

    val savedPosts: List<PostItem>
        get() = posts.filter { it.isBookmarked }

    val likedPosts: List<PostItem>
        get() = posts.filter { it.isLiked }

    val ownPosts: List<PostItem>
        get() = posts.filter { it.isOwnPost }

    val filteredExplorePosts: List<PostItem>
        get() {
            val query = exploreQuery.trim().lowercase()
            return posts.filter { post ->
                val matchesCategory = exploreCategory == ExploreCategory.FOR_YOU || post.category == exploreCategory
                val matchesQuery = query.isEmpty() ||
                    post.authorHandle.lowercase().contains(query) ||
                    post.caption.lowercase().contains(query) ||
                    post.location.lowercase().contains(query)
                matchesCategory && matchesQuery
            }
        }
}

sealed interface ZippoEvent {
    data class ShowMessage(val message: String) : ZippoEvent
    data object ScrollFeedToTop : ZippoEvent
    data class NavigateTo(val tab: ZippoTab) : ZippoEvent
}

class ZippoViewModel(application: Application) : AndroidViewModel(application) {
    private val database = ZippoDatabase.getInstance(application)
    private val repository = ZippoRepository(application, database.zippoDao())
    private val themePreferences = ThemePreferences(application)

    private val _localState = MutableStateFlow(LocalUiControls())
    private val _events = MutableSharedFlow<ZippoEvent>()
    val events: SharedFlow<ZippoEvent> = _events.asSharedFlow()

    val uiState: StateFlow<ZippoUiState> = combine(
        combine(
            themePreferences.themeMode,
            themePreferences.settingsState,
            repository.posts,
            repository.stories,
            repository.creators
        ) { themeMode, settingsState, posts, stories, creators ->
            CoreData(themeMode, settingsState, posts, stories, creators)
        },
        repository.directThreads,
        repository.userProfile,
        repository.activityLogs,
        _localState
    ) { core, threads, profile, activityLogs, controls ->
        ZippoUiState(
            activeTab = controls.activeTab,
            themeMode = core.themeMode,
            settingsState = core.settingsState,
            posts = core.posts,
            stories = core.stories,
            creators = core.creators,
            directThreads = threads,
            activityLogs = activityLogs,
            userProfile = profile,
            exploreQuery = controls.exploreQuery,
            exploreCategory = controls.exploreCategory,
            uploadDraft = controls.uploadDraft,
            activeStoryIndex = controls.activeStoryIndex,
            activeCommentsPostId = controls.activeCommentsPostId,
            selectedPostId = controls.selectedPostId,
            selectedCreatorHandle = controls.selectedCreatorHandle,
            showDirectInbox = controls.showDirectInbox,
            activeDmPeerHandle = controls.activeDmPeerHandle,
            sharePostToDm = controls.sharePostToDm,
            showEditProfile = controls.showEditProfile,
            showActivitySheet = controls.showActivitySheet,
            showActivityLogScreen = controls.showActivityLogScreen,
            showSettingsScreen = controls.showSettingsScreen,
            showVerificationBilling = controls.showVerificationBilling,
            notifications = controls.notifications
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ZippoUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedIfNeeded()
        }
    }

    fun selectTab(tab: ZippoTab) {
        _localState.update { it.copy(activeTab = tab) }
        viewModelScope.launch { _events.emit(ZippoEvent.NavigateTo(tab)) }
    }

    fun cycleThemeMode() {
        val next = when (uiState.value.themeMode) {
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.SYSTEM
            ThemeMode.SYSTEM -> ThemeMode.DARK
        }
        setThemeMode(next)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { themePreferences.setThemeMode(mode) }
    }

    fun setPrivateAccount(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setPrivateAccount(enabled) }
    }

    fun setShowActivityStatus(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setShowActivityStatus(enabled) }
    }

    fun setAllowCommentsFromEveryone(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setAllowCommentsFromEveryone(enabled) }
    }

    fun setAllowTagsAndMentions(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setAllowTagsAndMentions(enabled) }
    }

    fun setHighQualityUploads(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setHighQualityUploads(enabled) }
    }

    fun setPushLikesEnabled(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setPushLikesEnabled(enabled) }
    }

    fun setPushCommentsEnabled(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setPushCommentsEnabled(enabled) }
    }

    fun setPushDmEnabled(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setPushDmEnabled(enabled) }
    }

    fun setSecurityAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setSecurityAlertsEnabled(enabled) }
    }

    fun toggleLike(post: PostItem) {
        val handle = uiState.value.userProfile.handle
        viewModelScope.launch { repository.toggleLike(post, handle) }
    }

    fun doubleTapLike(post: PostItem) {
        val handle = uiState.value.userProfile.handle
        viewModelScope.launch { repository.ensureLiked(post, handle) }
    }

    fun toggleBookmark(post: PostItem) {
        val handle = uiState.value.userProfile.handle
        viewModelScope.launch { repository.toggleBookmark(post, handle) }
    }

    fun addCaptionToPost(post: PostItem, captionText: String) {
        if (captionText.isBlank()) return
        val handle = uiState.value.userProfile.handle
        viewModelScope.launch {
            repository.addCaptionToPost(post, captionText, handle)
            _events.emit(ZippoEvent.ShowMessage("Caption added"))
        }
    }

    fun addComment(postId: String, text: String) {
        val handle = uiState.value.userProfile.handle
        viewModelScope.launch { repository.addComment(postId, handle, text) }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
            _localState.update { state ->
                state.copy(
                    selectedPostId = if (state.selectedPostId == postId) null else state.selectedPostId,
                    activeCommentsPostId = if (state.activeCommentsPostId == postId) null else state.activeCommentsPostId
                )
            }
            _events.emit(ZippoEvent.ShowMessage("Post removed"))
        }
    }

    fun openComments(postId: String) {
        _localState.update { it.copy(activeCommentsPostId = postId) }
    }

    fun closeComments() {
        _localState.update { it.copy(activeCommentsPostId = null) }
    }

    fun openPostDetail(postId: String) {
        _localState.update { it.copy(selectedPostId = postId) }
    }

    fun closePostDetail() {
        _localState.update { it.copy(selectedPostId = null) }
    }

    fun openCreatorProfile(handle: String) {
        if (handle == uiState.value.userProfile.handle) {
            _localState.update {
                it.copy(
                    activeTab = ZippoTab.PROFILE,
                    selectedPostId = null,
                    selectedCreatorHandle = null
                )
            }
            viewModelScope.launch { _events.emit(ZippoEvent.NavigateTo(ZippoTab.PROFILE)) }
        } else {
            _localState.update { it.copy(selectedCreatorHandle = handle) }
        }
    }

    fun closeCreatorProfile() {
        _localState.update { it.copy(selectedCreatorHandle = null) }
    }

    fun toggleFollowCreator(creator: CreatorProfile) {
        val user = uiState.value.userProfile
        viewModelScope.launch {
            repository.toggleCreatorFollow(creator, user)
        }
    }

    fun openDirectInbox(open: Boolean) {
        _localState.update {
            it.copy(
                showDirectInbox = open,
                activeDmPeerHandle = if (!open) null else it.activeDmPeerHandle
            )
        }
    }

    fun openDmThread(peerHandle: String) {
        _localState.update {
            it.copy(
                showDirectInbox = true,
                activeDmPeerHandle = peerHandle,
                selectedCreatorHandle = null
            )
        }
    }

    fun closeDmThread() {
        _localState.update { it.copy(activeDmPeerHandle = null) }
    }

    fun sendDirectMessage(peerHandle: String, text: String, sharedMediaKey: String? = null) {
        val sender = uiState.value.userProfile.handle
        viewModelScope.launch {
            repository.sendDirectMessage(peerHandle, sender, text, sharedMediaKey)
        }
    }

    fun openShareToDm(post: PostItem?) {
        _localState.update { it.copy(sharePostToDm = post) }
    }

    fun sharePostToCreator(peerHandle: String, post: PostItem) {
        val sender = uiState.value.userProfile.handle
        viewModelScope.launch {
            repository.sendDirectMessage(
                peerHandle = peerHandle,
                senderHandle = sender,
                text = "Shared @${post.authorHandle}'s photo",
                sharedMediaKey = post.mediaKey
            )
            _localState.update { it.copy(sharePostToDm = null) }
            _events.emit(ZippoEvent.ShowMessage("Sent to @$peerHandle"))
        }
    }

    fun openStory(index: Int) {
        val story = uiState.value.stories.getOrNull(index) ?: return
        _localState.update { it.copy(activeStoryIndex = index) }
        viewModelScope.launch {
            repository.markStoryViewed(story.id)
        }
    }

    fun stepStory(delta: Int) {
        val stories = uiState.value.stories
        val current = _localState.value.activeStoryIndex ?: return
        val next = current + delta
        if (next in stories.indices) {
            _localState.update { it.copy(activeStoryIndex = next) }
            viewModelScope.launch {
                repository.markStoryViewed(stories[next].id)
            }
        } else {
            closeStory()
        }
    }

    fun closeStory() {
        _localState.update { it.copy(activeStoryIndex = null) }
    }

    fun replyToStory(story: StoryItem, message: String) {
        if (message.isBlank()) return
        val sender = uiState.value.userProfile.handle
        viewModelScope.launch {
            repository.sendDirectMessage(
                peerHandle = story.username,
                senderHandle = sender,
                text = "Replied to story: $message",
                sharedMediaKey = story.mediaKey
            )
            _events.emit(ZippoEvent.ShowMessage("Reply sent to @${story.username}"))
        }
    }

    fun setExploreQuery(query: String) {
        _localState.update { it.copy(exploreQuery = query) }
    }

    fun setExploreCategory(category: ExploreCategory) {
        _localState.update { it.copy(exploreCategory = category) }
    }

    fun openEditProfile(open: Boolean) {
        _localState.update { it.copy(showEditProfile = open) }
    }

    fun openActivitySheet(open: Boolean) {
        _localState.update { it.copy(showActivitySheet = open) }
    }

    fun openActivityLogScreen(open: Boolean) {
        _localState.update { it.copy(showActivityLogScreen = open, showActivitySheet = false) }
    }

    fun deleteActivityLog(id: Long) {
        viewModelScope.launch { repository.deleteActivityLog(id) }
    }

    fun clearActivityLogs() {
        viewModelScope.launch {
            repository.clearActivityLogs()
            _events.emit(ZippoEvent.ShowMessage("Activity log cleared"))
        }
    }

    fun openSettingsScreen(open: Boolean) {
        _localState.update { it.copy(showSettingsScreen = open) }
    }

    fun openVerificationBilling(open: Boolean) {
        _localState.update { it.copy(showVerificationBilling = open) }
    }

    fun setOwnVerificationStatus(verified: Boolean) {
        viewModelScope.launch {
            repository.setOwnVerificationStatus(verified)
        }
    }

    fun syncAccountIdentity(
        displayName: String,
        handle: String,
        bio: String,
        avatarKey: String,
        isVerified: Boolean
    ) {
        viewModelScope.launch {
            repository.syncAccountIdentity(displayName, handle, bio, avatarKey, isVerified)
        }
    }

    fun saveProfile(
        displayName: String,
        handle: String,
        bio: String,
        pickedAvatarUri: Uri?,
        onSavedAvatarKey: ((String) -> Unit)? = null
    ) {
        val current = uiState.value.userProfile
        viewModelScope.launch {
            val savedKey = repository.updateProfile(
                displayName = displayName,
                handle = handle,
                bio = bio,
                pickedAvatarUri = pickedAvatarUri,
                currentAvatarKey = current.avatarKey,
                followersCount = current.followersCount,
                followingCount = current.followingCount,
                isVerified = current.isVerified
            )
            onSavedAvatarKey?.invoke(savedKey)
            _localState.update { it.copy(showEditProfile = false) }
            _events.emit(ZippoEvent.ShowMessage("Profile updated"))
        }
    }

    // Upload Studio Controls
    fun openUploadAsStory(asStory: Boolean) {
        _localState.update {
            it.copy(
                activeTab = ZippoTab.UPLOAD,
                uploadDraft = it.uploadDraft.copy(asStoryOnly = asStory)
            )
        }
        viewModelScope.launch { _events.emit(ZippoEvent.NavigateTo(ZippoTab.UPLOAD)) }
    }

    fun setUploadModeStory(asStory: Boolean) {
        _localState.update {
            it.copy(uploadDraft = it.uploadDraft.copy(asStoryOnly = asStory))
        }
    }

    fun createCameraCaptureUri(): Uri = repository.createCameraCaptureUri()

    fun addUploadPickedUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        _localState.update { state ->
            val merged = (state.uploadDraft.pickedUris + uris).distinct().take(10)
            state.copy(
                activeTab = ZippoTab.UPLOAD,
                uploadDraft = state.uploadDraft.copy(pickedUris = merged)
            )
        }
        viewModelScope.launch { _events.emit(ZippoEvent.NavigateTo(ZippoTab.UPLOAD)) }
    }

    fun toggleSampleDrawable(drawableKey: String) {
        _localState.update { state ->
            val current = state.uploadDraft.sampleDrawableKeys
            val next = if (drawableKey in current) {
                current - drawableKey
            } else {
                (current + drawableKey).take(10)
            }
            state.copy(uploadDraft = state.uploadDraft.copy(sampleDrawableKeys = next))
        }
    }

    fun addAllSamples(allKeys: List<String>) {
        _localState.update { state ->
            val next = (state.uploadDraft.sampleDrawableKeys + allKeys).distinct().take(10)
            state.copy(uploadDraft = state.uploadDraft.copy(sampleDrawableKeys = next))
        }
    }

    fun removePickedUriAt(index: Int) {
        _localState.update { state ->
            val list = state.uploadDraft.pickedUris.toMutableList()
            if (index in list.indices) list.removeAt(index)
            state.copy(uploadDraft = state.uploadDraft.copy(pickedUris = list))
        }
    }

    fun removeSampleKey(key: String) {
        _localState.update { state ->
            state.copy(
                uploadDraft = state.uploadDraft.copy(
                    sampleDrawableKeys = state.uploadDraft.sampleDrawableKeys - key
                )
            )
        }
    }

    fun setUploadFilter(filter: PhotoFilter) {
        _localState.update { it.copy(uploadDraft = it.uploadDraft.copy(filter = filter)) }
    }

    fun setUploadAspectRatio(ratio: AspectRatioOption) {
        _localState.update { it.copy(uploadDraft = it.uploadDraft.copy(aspectRatio = ratio)) }
    }

    fun setUploadCaption(caption: String) {
        _localState.update { it.copy(uploadDraft = it.uploadDraft.copy(caption = caption)) }
    }

    fun setUploadLocation(location: String) {
        _localState.update { it.copy(uploadDraft = it.uploadDraft.copy(location = location)) }
    }

    fun clearUploadDraft() {
        _localState.update { it.copy(uploadDraft = UploadDraftState()) }
    }

    fun publishDraft() {
        val draft = _localState.value.uploadDraft
        if (!draft.hasMedia || draft.isPublishing) return

        val profile = uiState.value.userProfile
        _localState.update { it.copy(uploadDraft = draft.copy(isPublishing = true)) }

        viewModelScope.launch {
            val success = repository.publishPost(
                pickedUris = draft.pickedUris,
                sampleDrawableKeys = draft.sampleDrawableKeys,
                caption = draft.caption,
                location = draft.location,
                filter = draft.filter,
                aspectRatio = draft.aspectRatio,
                profile = profile,
                asStoryOnly = draft.asStoryOnly
            )

            if (success) {
                val msg = if (draft.asStoryOnly) {
                    "Added to Your Story!"
                } else {
                    getApplication<Application>().getString(R.string.upload_success)
                }
                val notification = NotificationItem(
                    id = "notif_${System.currentTimeMillis()}",
                    actorHandle = profile.handle,
                    actorAvatarKey = profile.avatarKey,
                    message = if (draft.asStoryOnly) "updated their story" else "shared a new photo to Zippo",
                    timeAgo = "Just now",
                    postMediaKey = draft.sampleDrawableKeys.firstOrNull()
                )
                _localState.update {
                    it.copy(
                        activeTab = ZippoTab.HOME,
                        uploadDraft = UploadDraftState(),
                        notifications = listOf(notification) + it.notifications
                    )
                }
                _events.emit(ZippoEvent.NavigateTo(ZippoTab.HOME))
                _events.emit(ZippoEvent.ScrollFeedToTop)
                _events.emit(ZippoEvent.ShowMessage(msg))
            } else {
                _localState.update { it.copy(uploadDraft = it.uploadDraft.copy(isPublishing = false)) }
                _events.emit(ZippoEvent.ShowMessage("Could not read selected photo"))
            }
        }
    }

    fun notifyMessage(message: String) {
        viewModelScope.launch { _events.emit(ZippoEvent.ShowMessage(message)) }
    }

    private data class CoreData(
        val themeMode: ThemeMode,
        val settingsState: ZippoSettingsState,
        val posts: List<PostItem>,
        val stories: List<StoryItem>,
        val creators: List<CreatorProfile>
    )

    private data class LocalUiControls(
        val activeTab: ZippoTab = ZippoTab.HOME,
        val exploreQuery: String = "",
        val exploreCategory: ExploreCategory = ExploreCategory.FOR_YOU,
        val uploadDraft: UploadDraftState = UploadDraftState(),
        val activeStoryIndex: Int? = null,
        val activeCommentsPostId: String? = null,
        val selectedPostId: String? = null,
        val selectedCreatorHandle: String? = null,
        val showDirectInbox: Boolean = false,
        val activeDmPeerHandle: String? = null,
        val sharePostToDm: PostItem? = null,
        val showEditProfile: Boolean = false,
        val showActivitySheet: Boolean = false,
        val showActivityLogScreen: Boolean = false,
        val showSettingsScreen: Boolean = false,
        val showVerificationBilling: Boolean = false,
        val notifications: List<NotificationItem> = defaultNotifications()
    )
}

private fun defaultNotifications(): List<NotificationItem> = listOf(
    NotificationItem(
        id = "n1",
        actorHandle = "kenji.frames",
        actorAvatarKey = "drawable:neon_tokyo",
        message = "liked your darkroom print",
        timeAgo = "12m",
        postMediaKey = "drawable:cyber_studio"
    ),
    NotificationItem(
        id = "n2",
        actorHandle = "elena.peaks",
        actorAvatarKey = "drawable:alpine_sunrise",
        message = "commented: \"Pure analog magic!\"",
        timeAgo = "48m",
        postMediaKey = "drawable:cyber_studio"
    ),
    NotificationItem(
        id = "n3",
        actorHandle = "milo.brew",
        actorAvatarKey = "drawable:artisan_coffee",
        message = "started following your Zippo feed",
        timeAgo = "3h",
        postMediaKey = null
    )
)
