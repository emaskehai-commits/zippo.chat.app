package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.ActivityLogEntity
import com.example.data.local.CommentEntity
import com.example.data.local.CreatorEntity
import com.example.data.local.DirectMessageEntity
import com.example.data.local.PostEntity
import com.example.data.local.StoryEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.ZippoDao
import com.example.data.model.ActivityLogEntry
import com.example.data.model.ActivityType
import com.example.data.model.AspectRatioOption
import com.example.data.model.CommentItem
import com.example.data.model.CreatorProfile
import com.example.data.model.DirectMessageItem
import com.example.data.model.DirectThread
import com.example.data.model.ExploreCategory
import com.example.data.model.PhotoFilter
import com.example.data.model.PostItem
import com.example.data.model.StoryItem
import com.example.data.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ZippoRepository(
    private val context: Context,
    private val dao: ZippoDao
) {
    val userProfile: Flow<UserProfile> = dao.observeUserProfile().map { entity ->
        if (entity == null) {
            UserProfile(
                handle = "alex.zippo",
                displayName = "Alex Rivera",
                bio = "Chasing light, neon reflections & quiet espresso mornings.",
                avatarKey = "drawable:cyber_studio",
                followersCount = 1284,
                followingCount = 318,
                isVerified = false
            )
        } else {
            UserProfile(
                handle = entity.handle,
                displayName = entity.displayName,
                bio = entity.bio,
                avatarKey = entity.avatarKey,
                followersCount = entity.followersCount,
                followingCount = entity.followingCount,
                isVerified = entity.isVerified
            )
        }
    }

    val stories: Flow<List<StoryItem>> = dao.observeStories().map { list ->
        list.map {
            StoryItem(
                id = it.id,
                username = it.username,
                displayName = it.displayName,
                avatarKey = it.avatarKey,
                mediaKey = it.mediaKey,
                caption = it.caption,
                timestampLabel = it.timestampLabel,
                isOwnStory = it.isOwnStory,
                isViewed = it.isViewed
            )
        }
    }

    val creators: Flow<List<CreatorProfile>> = dao.observeCreators().map { list ->
        list.map {
            CreatorProfile(
                handle = it.handle,
                displayName = it.displayName,
                bio = it.bio,
                avatarKey = it.avatarKey,
                isVerified = it.isVerified,
                followersCount = it.followersCount,
                followingCount = it.followingCount,
                isFollowing = it.isFollowing
            )
        }
    }

    val directThreads: Flow<List<DirectThread>> = combine(
        dao.observeCreators(),
        dao.observeDirectMessages()
    ) { creators, messages ->
        val grouped = messages.groupBy { it.peerHandle }
        creators.map { creator ->
            DirectThread(
                peerHandle = creator.handle,
                peerName = creator.displayName,
                peerAvatarKey = creator.avatarKey,
                isVerified = creator.isVerified,
                messages = grouped[creator.handle].orEmpty().map { msg ->
                    DirectMessageItem(
                        id = msg.id,
                        peerHandle = msg.peerHandle,
                        senderHandle = msg.senderHandle,
                        text = msg.text,
                        sharedMediaKey = msg.sharedMediaKey,
                        createdAtMillis = msg.createdAtMillis
                    )
                }
            )
        }.sortedByDescending { it.lastMessage?.createdAtMillis ?: 0L }
    }

    val posts: Flow<List<PostItem>> = combine(
        dao.observePosts(),
        dao.observeComments()
    ) { postEntities, commentEntities ->
        val commentsByPost = commentEntities.groupBy { it.postId }
        postEntities.map { entity ->
            val keys = entity.mediaKeysSerialized
                .split("|")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            PostItem(
                id = entity.id,
                authorHandle = entity.authorHandle,
                authorName = entity.authorName,
                authorAvatarKey = entity.authorAvatarKey,
                isVerified = entity.isVerified,
                isOwnPost = entity.isOwnPost,
                location = entity.location,
                mediaKeys = keys,
                filter = runCatching { PhotoFilter.valueOf(entity.filterName) }.getOrDefault(PhotoFilter.ORIGINAL),
                aspectRatio = runCatching { AspectRatioOption.valueOf(entity.aspectRatioName) }.getOrDefault(AspectRatioOption.PORTRAIT_4_5),
                caption = entity.caption,
                category = runCatching { ExploreCategory.valueOf(entity.categoryName) }.getOrDefault(ExploreCategory.FOR_YOU),
                likesCount = entity.likesCount,
                isLiked = entity.isLiked,
                isBookmarked = entity.isBookmarked,
                createdAtMillis = entity.createdAtMillis,
                comments = commentsByPost[entity.id].orEmpty().map {
                    CommentItem(
                        id = it.id,
                        postId = it.postId,
                        authorHandle = it.authorHandle,
                        text = it.text,
                        createdAtMillis = it.createdAtMillis
                    )
                }
            )
        }
    }

    val activityLogs: Flow<List<ActivityLogEntry>> = dao.observeActivityLogs().map { entries ->
        entries.map { entity ->
            ActivityLogEntry(
                id = entity.id,
                type = runCatching { ActivityType.valueOf(entity.typeName) }.getOrDefault(ActivityType.LIKE),
                actorHandle = entity.actorHandle,
                targetHandle = entity.targetHandle,
                summary = entity.summary,
                detail = entity.detail,
                mediaKey = entity.mediaKey,
                postId = entity.postId,
                createdAtMillis = entity.createdAtMillis
            )
        }
    }

    suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        if (dao.getPostCount() > 0) return@withContext

        val now = System.currentTimeMillis()
        dao.upsertUserProfile(
            UserProfileEntity(
                id = 1,
                handle = "alex.zippo",
                displayName = "Alex Rivera",
                bio = "Chasing light, neon reflections & quiet espresso mornings.",
                avatarKey = "drawable:cyber_studio",
                followersCount = 1284,
                followingCount = 318,
                isVerified = false
            )
        )

        dao.insertCreators(
            listOf(
                CreatorEntity(
                    handle = "kenji.frames",
                    displayName = "Kenji Takahashi",
                    bio = "35mm Tokyo street stories & rain reflections.",
                    avatarKey = "drawable:neon_tokyo",
                    isVerified = true,
                    followersCount = 24800,
                    followingCount = 412,
                    isFollowing = true
                ),
                CreatorEntity(
                    handle = "elena.peaks",
                    displayName = "Elena Vance",
                    bio = "Alpine dawn chaser • Dolomites & Patagonia.",
                    avatarKey = "drawable:alpine_sunrise",
                    isVerified = true,
                    followersCount = 41200,
                    followingCount = 290,
                    isFollowing = true
                ),
                CreatorEntity(
                    handle = "milo.brew",
                    displayName = "Milo K.",
                    bio = "Specialty coffee, brass stationery & rangefinders.",
                    avatarKey = "drawable:artisan_coffee",
                    isVerified = false,
                    followersCount = 8650,
                    followingCount = 510,
                    isFollowing = false
                ),
                CreatorEntity(
                    handle = "nora.darkroom",
                    displayName = "Nora Lin",
                    bio = "Analog darkroom prints & tungsten portraits.",
                    avatarKey = "drawable:cyber_studio",
                    isVerified = true,
                    followersCount = 15400,
                    followingCount = 198,
                    isFollowing = false
                )
            )
        )

        dao.insertStories(
            listOf(
                StoryEntity(
                    id = "story_you",
                    username = "alex.zippo",
                    displayName = "Your Story",
                    avatarKey = "drawable:cyber_studio",
                    mediaKey = "drawable:cyber_studio",
                    caption = "Late night darkroom session",
                    timestampLabel = "2h",
                    isOwnStory = true,
                    isViewed = false,
                    sortOrder = 0
                ),
                StoryEntity(
                    id = "story_kenji",
                    username = "kenji.frames",
                    displayName = "kenji.frames",
                    avatarKey = "drawable:neon_tokyo",
                    mediaKey = "drawable:neon_tokyo",
                    caption = "Shinjuku rain hits different after midnight",
                    timestampLabel = "3h",
                    isOwnStory = false,
                    isViewed = false,
                    sortOrder = 1
                ),
                StoryEntity(
                    id = "story_elena",
                    username = "elena.peaks",
                    displayName = "elena.peaks",
                    avatarKey = "drawable:alpine_sunrise",
                    mediaKey = "drawable:alpine_sunrise",
                    caption = "First light above the cloud deck",
                    timestampLabel = "5h",
                    isOwnStory = false,
                    isViewed = false,
                    sortOrder = 2
                ),
                StoryEntity(
                    id = "story_milo",
                    username = "milo.brew",
                    displayName = "milo.brew",
                    avatarKey = "drawable:artisan_coffee",
                    mediaKey = "drawable:artisan_coffee",
                    caption = "Morning pour-over & 35mm roll",
                    timestampLabel = "7h",
                    isOwnStory = false,
                    isViewed = false,
                    sortOrder = 3
                ),
                StoryEntity(
                    id = "story_nora",
                    username = "nora.darkroom",
                    displayName = "nora.darkroom",
                    avatarKey = "drawable:cyber_studio",
                    mediaKey = "drawable:cyber_studio",
                    caption = "Testing tungsten rim lighting",
                    timestampLabel = "9h",
                    isOwnStory = false,
                    isViewed = true,
                    sortOrder = 4
                )
            )
        )

        val seedPosts = listOf(
            PostEntity(
                id = "post_1",
                authorHandle = "kenji.frames",
                authorName = "Kenji Takahashi",
                authorAvatarKey = "drawable:neon_tokyo",
                isVerified = true,
                isOwnPost = false,
                location = "Shinjuku, Tokyo",
                mediaKeysSerialized = "drawable:neon_tokyo|drawable:cyber_studio",
                filterName = PhotoFilter.TOKYO_NEON.name,
                aspectRatioName = AspectRatioOption.PORTRAIT_4_5.name,
                caption = "Midnight rain turns every cobblestone into liquid neon. Swipe for the darkroom contact print! #streetphoto #tokyo #nightvibes",
                categoryName = ExploreCategory.STREET.name,
                likesCount = 1482,
                isLiked = false,
                isBookmarked = true,
                createdAtMillis = now - 35 * 60_000L
            ),
            PostEntity(
                id = "post_2",
                authorHandle = "elena.peaks",
                authorName = "Elena Vance",
                authorAvatarKey = "drawable:alpine_sunrise",
                isVerified = true,
                isOwnPost = false,
                location = "Dolomites, Italy",
                mediaKeysSerialized = "drawable:alpine_sunrise",
                filterName = PhotoFilter.WARM_GOLD.name,
                aspectRatioName = AspectRatioOption.PORTRAIT_4_5.name,
                caption = "Woke up at 4:15 AM for this ridge line above the clouds. Silence and amber granite as far as the eye can see. #alpine #goldenhour",
                categoryName = ExploreCategory.NATURE.name,
                likesCount = 2940,
                isLiked = true,
                isBookmarked = false,
                createdAtMillis = now - 3 * 3600_000L
            ),
            PostEntity(
                id = "post_3",
                authorHandle = "milo.brew",
                authorName = "Milo K.",
                authorAvatarKey = "drawable:artisan_coffee",
                isVerified = false,
                isOwnPost = false,
                location = "Copenhagen, Denmark",
                mediaKeysSerialized = "drawable:artisan_coffee",
                filterName = PhotoFilter.ORIGINAL.name,
                aspectRatioName = AspectRatioOption.SQUARE_1_1.name,
                caption = "Slow mornings start with oat cortados, brass pens, and a freshly loaded rangefinder. #minimal #coffee #analog",
                categoryName = ExploreCategory.MINIMAL.name,
                likesCount = 876,
                isLiked = false,
                isBookmarked = false,
                createdAtMillis = now - 8 * 3600_000L
            ),
            PostEntity(
                id = "post_4",
                authorHandle = "alex.zippo",
                authorName = "Alex Rivera",
                authorAvatarKey = "drawable:cyber_studio",
                isVerified = false,
                isOwnPost = true,
                location = "Brooklyn Darkroom, NY",
                mediaKeysSerialized = "drawable:cyber_studio",
                filterName = PhotoFilter.VELVET.name,
                aspectRatioName = AspectRatioOption.PORTRAIT_4_5.name,
                caption = "Printing fresh contact sheets under warm tungsten light. Nothing beats watching an image appear in the developer tray. #darkroom #film",
                categoryName = ExploreCategory.STUDIO.name,
                likesCount = 614,
                isLiked = false,
                isBookmarked = true,
                createdAtMillis = now - 18 * 3600_000L
            )
        )
        dao.insertPosts(seedPosts)

        dao.insertComments(
            listOf(
                CommentEntity(
                    postId = "post_1",
                    authorHandle = "elena.peaks",
                    text = "Those magenta reflections on the wet stone are unreal!",
                    createdAtMillis = now - 25 * 60_000L
                ),
                CommentEntity(
                    postId = "post_1",
                    authorHandle = "milo.brew",
                    text = "Pure cinema. Which film stock did you load?",
                    createdAtMillis = now - 14 * 60_000L
                ),
                CommentEntity(
                    postId = "post_2",
                    authorHandle = "alex.zippo",
                    text = "Worth every step of that 4 AM hike!",
                    createdAtMillis = now - 2 * 3600_000L
                ),
                CommentEntity(
                    postId = "post_4",
                    authorHandle = "kenji.frames",
                    text = "Love the tungsten + violet rim contrast here.",
                    createdAtMillis = now - 12 * 3600_000L
                )
            )
        )

        dao.insertDirectMessages(
            listOf(
                DirectMessageEntity(
                    peerHandle = "kenji.frames",
                    senderHandle = "kenji.frames",
                    text = "Hey Alex! Loved your latest darkroom print on Zippo.",
                    createdAtMillis = now - 90 * 60_000L
                ),
                DirectMessageEntity(
                    peerHandle = "kenji.frames",
                    senderHandle = "alex.zippo",
                    text = "Appreciate it Kenji! That Shinjuku rain shot is wild.",
                    createdAtMillis = now - 70 * 60_000L
                ),
                DirectMessageEntity(
                    peerHandle = "elena.peaks",
                    senderHandle = "elena.peaks",
                    text = "Just uploaded a new Dolomites sunrise frame—let me know what you think!",
                    sharedMediaKey = "drawable:alpine_sunrise",
                    createdAtMillis = now - 4 * 3600_000L
                ),
                DirectMessageEntity(
                    peerHandle = "milo.brew",
                    senderHandle = "milo.brew",
                    text = "Coffee walk in Brooklyn next weekend?",
                    createdAtMillis = now - 12 * 3600_000L
                )
            )
        )

        dao.insertActivityLogs(
            listOf(
                ActivityLogEntity(
                    typeName = ActivityType.LIKE.name,
                    actorHandle = "alex.zippo",
                    targetHandle = "elena.peaks",
                    summary = "Liked @elena.peaks's photo",
                    detail = "Woke up at 4:15 AM for this ridge line above the clouds.",
                    mediaKey = "drawable:alpine_sunrise",
                    postId = "post_2",
                    createdAtMillis = now - 2 * 3600_000L
                ),
                ActivityLogEntity(
                    typeName = ActivityType.COMMENT.name,
                    actorHandle = "alex.zippo",
                    targetHandle = "elena.peaks",
                    summary = "Commented on @elena.peaks's photo",
                    detail = "Worth every step of that 4 AM hike!",
                    mediaKey = "drawable:alpine_sunrise",
                    postId = "post_2",
                    createdAtMillis = now - 2 * 3600_000L + 60_000L
                ),
                ActivityLogEntity(
                    typeName = ActivityType.FOLLOW.name,
                    actorHandle = "alex.zippo",
                    targetHandle = "kenji.frames",
                    summary = "Started following @kenji.frames",
                    detail = "Kenji Takahashi • Tokyo street stories",
                    mediaKey = "drawable:neon_tokyo",
                    createdAtMillis = now - 6 * 3600_000L
                ),
                ActivityLogEntity(
                    typeName = ActivityType.BOOKMARK.name,
                    actorHandle = "alex.zippo",
                    targetHandle = "kenji.frames",
                    summary = "Saved @kenji.frames's photo",
                    detail = "Shinjuku, Tokyo",
                    mediaKey = "drawable:neon_tokyo",
                    postId = "post_1",
                    createdAtMillis = now - 9 * 3600_000L
                ),
                ActivityLogEntity(
                    typeName = ActivityType.UPLOAD.name,
                    actorHandle = "alex.zippo",
                    targetHandle = "alex.zippo",
                    summary = "Uploaded a new photo to Zippo",
                    detail = "Printing fresh contact sheets under warm tungsten light.",
                    mediaKey = "drawable:cyber_studio",
                    postId = "post_4",
                    createdAtMillis = now - 18 * 3600_000L
                )
            )
        )
    }

    suspend fun toggleLike(post: PostItem, actorHandle: String = "you") = withContext(Dispatchers.IO) {
        val nextLiked = !post.isLiked
        val nextCount = if (nextLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
        dao.updateLike(post.id, nextLiked, nextCount)
        if (nextLiked) {
            dao.insertActivityLog(
                ActivityLogEntity(
                    typeName = ActivityType.LIKE.name,
                    actorHandle = actorHandle,
                    targetHandle = post.authorHandle,
                    summary = "Liked @${post.authorHandle}'s photo",
                    detail = post.caption.lineSequence().firstOrNull()?.take(80).orEmpty(),
                    mediaKey = post.mediaKey.ifBlank { null },
                    postId = post.id,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun ensureLiked(post: PostItem, actorHandle: String = "you") = withContext(Dispatchers.IO) {
        if (!post.isLiked) {
            dao.updateLike(post.id, true, post.likesCount + 1)
            dao.insertActivityLog(
                ActivityLogEntity(
                    typeName = ActivityType.LIKE.name,
                    actorHandle = actorHandle,
                    targetHandle = post.authorHandle,
                    summary = "Liked @${post.authorHandle}'s photo",
                    detail = post.caption.lineSequence().firstOrNull()?.take(80).orEmpty(),
                    mediaKey = post.mediaKey.ifBlank { null },
                    postId = post.id,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun toggleBookmark(post: PostItem, actorHandle: String = "you") = withContext(Dispatchers.IO) {
        val nextBookmarked = !post.isBookmarked
        dao.updateBookmark(post.id, nextBookmarked)
        if (nextBookmarked) {
            dao.insertActivityLog(
                ActivityLogEntity(
                    typeName = ActivityType.BOOKMARK.name,
                    actorHandle = actorHandle,
                    targetHandle = post.authorHandle,
                    summary = "Saved @${post.authorHandle}'s photo",
                    detail = post.location.ifBlank { post.caption.take(70) },
                    mediaKey = post.mediaKey.ifBlank { null },
                    postId = post.id,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun addCaptionToPost(post: PostItem, newCaption: String, actorHandle: String = "you") = withContext(Dispatchers.IO) {
        val trimmed = newCaption.trim()
        if (trimmed.isEmpty()) return@withContext
        val updated = if (post.caption.isBlank()) trimmed else "${post.caption}\n$trimmed"
        dao.updateCaption(post.id, updated)
        dao.insertActivityLog(
            ActivityLogEntity(
                typeName = ActivityType.COMMENT.name,
                actorHandle = actorHandle,
                targetHandle = post.authorHandle,
                summary = "Added caption on @${post.authorHandle}'s photo",
                detail = trimmed.take(90),
                mediaKey = post.mediaKey.ifBlank { null },
                postId = post.id,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun addComment(postId: String, authorHandle: String, text: String) = withContext(Dispatchers.IO) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return@withContext
        val now = System.currentTimeMillis()
        dao.insertComment(
            CommentEntity(
                postId = postId,
                authorHandle = authorHandle,
                text = trimmed,
                createdAtMillis = now
            )
        )
        val postEntity = dao.getPostById(postId)
        val targetHandle = postEntity?.authorHandle ?: authorHandle
        val firstMedia = postEntity?.mediaKeysSerialized?.split("|")?.firstOrNull()?.trim()?.takeIf { it.isNotEmpty() }
        dao.insertActivityLog(
            ActivityLogEntity(
                typeName = ActivityType.COMMENT.name,
                actorHandle = authorHandle,
                targetHandle = targetHandle,
                summary = "Commented on @$targetHandle's photo",
                detail = trimmed.take(90),
                mediaKey = firstMedia,
                postId = postId,
                createdAtMillis = now
            )
        )
    }

    suspend fun markStoryViewed(storyId: String) = withContext(Dispatchers.IO) {
        dao.markStoryViewed(storyId)
    }

    suspend fun deletePost(postId: String) = withContext(Dispatchers.IO) {
        dao.deleteCommentsForPost(postId)
        dao.deletePost(postId)
    }

    suspend fun deleteActivityLog(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteActivityLog(id)
    }

    suspend fun clearActivityLogs() = withContext(Dispatchers.IO) {
        dao.clearActivityLogs()
    }

    suspend fun toggleCreatorFollow(creator: CreatorProfile, currentUser: UserProfile) = withContext(Dispatchers.IO) {
        val nextFollowing = !creator.isFollowing
        val nextFollowers = if (nextFollowing) creator.followersCount + 1 else (creator.followersCount - 1).coerceAtLeast(0)
        dao.updateCreatorFollow(creator.handle, nextFollowing, nextFollowers)

        val nextUserFollowing = if (nextFollowing) currentUser.followingCount + 1 else (currentUser.followingCount - 1).coerceAtLeast(0)
        dao.upsertUserProfile(
            UserProfileEntity(
                id = 1,
                handle = currentUser.handle,
                displayName = currentUser.displayName,
                bio = currentUser.bio,
                avatarKey = currentUser.avatarKey,
                followersCount = currentUser.followersCount,
                followingCount = nextUserFollowing,
                isVerified = currentUser.isVerified
            )
        )
        dao.insertActivityLog(
            ActivityLogEntity(
                typeName = ActivityType.FOLLOW.name,
                actorHandle = currentUser.handle,
                targetHandle = creator.handle,
                summary = if (nextFollowing) {
                    "Started following @${creator.handle}"
                } else {
                    "Unfollowed @${creator.handle}"
                },
                detail = creator.displayName,
                mediaKey = creator.avatarKey,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun sendDirectMessage(
        peerHandle: String,
        senderHandle: String,
        text: String,
        sharedMediaKey: String? = null
    ) = withContext(Dispatchers.IO) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() && sharedMediaKey == null) return@withContext
        dao.insertDirectMessage(
            DirectMessageEntity(
                peerHandle = peerHandle,
                senderHandle = senderHandle,
                text = trimmed,
                sharedMediaKey = sharedMediaKey,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateProfile(
        displayName: String,
        handle: String,
        bio: String,
        pickedAvatarUri: Uri?,
        currentAvatarKey: String,
        followersCount: Int,
        followingCount: Int,
        isVerified: Boolean
    ): String = withContext(Dispatchers.IO) {
        val avatarKey = if (pickedAvatarUri != null) {
            persistUriToInternalFile(pickedAvatarUri) ?: currentAvatarKey
        } else {
            currentAvatarKey
        }
        dao.upsertUserProfile(
            UserProfileEntity(
                id = 1,
                handle = handle.trim().lowercase().replace(" ", "_").ifBlank { "alex.zippo" },
                displayName = displayName.trim().ifBlank { "Alex Rivera" },
                bio = bio.trim(),
                avatarKey = avatarKey,
                followersCount = followersCount,
                followingCount = followingCount,
                isVerified = isVerified
            )
        )
        avatarKey
    }

    suspend fun setOwnVerificationStatus(verified: Boolean) = withContext(Dispatchers.IO) {
        dao.updateUserVerified(verified)
        dao.updateOwnPostsVerification(verified)
    }

    suspend fun syncAccountIdentity(
        displayName: String,
        handle: String,
        bio: String,
        avatarKey: String,
        isVerified: Boolean
    ) = withContext(Dispatchers.IO) {
        dao.upsertUserProfile(
            UserProfileEntity(
                id = 1,
                handle = handle.trim().lowercase().ifBlank { "alex.zippo" },
                displayName = displayName.trim().ifBlank { "Zippo Creator" },
                bio = bio.trim(),
                avatarKey = avatarKey.ifBlank { "drawable:cyber_studio" },
                followersCount = 1284,
                followingCount = 318,
                isVerified = isVerified
            )
        )
        dao.updateOwnPostsVerification(isVerified)
    }

    suspend fun publishPost(
        pickedUris: List<Uri>,
        sampleDrawableKeys: List<String>,
        caption: String,
        location: String,
        filter: PhotoFilter,
        aspectRatio: AspectRatioOption,
        profile: UserProfile,
        asStoryOnly: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        val persistedPicked = pickedUris.mapNotNull { persistUriToInternalFile(it) }
        val allMediaKeys = persistedPicked + sampleDrawableKeys
        if (allMediaKeys.isEmpty()) return@withContext false

        val firstMedia = allMediaKeys.first()
        val now = System.currentTimeMillis()
        var createdPostId: String? = null

        if (!asStoryOnly) {
            val postId = "post_${UUID.randomUUID()}"
            createdPostId = postId
            dao.insertPost(
                PostEntity(
                    id = postId,
                    authorHandle = profile.handle,
                    authorName = profile.displayName,
                    authorAvatarKey = profile.avatarKey,
                    isVerified = profile.isVerified,
                    isOwnPost = true,
                    location = location.trim(),
                    mediaKeysSerialized = allMediaKeys.joinToString("|"),
                    filterName = filter.name,
                    aspectRatioName = aspectRatio.name,
                    caption = caption.trim(),
                    categoryName = ExploreCategory.FOR_YOU.name,
                    likesCount = 1,
                    isLiked = true,
                    isBookmarked = false,
                    createdAtMillis = now
                )
            )
        }

        // Update user's active story
        dao.insertStory(
            StoryEntity(
                id = "story_you",
                username = profile.handle,
                displayName = "Your Story",
                avatarKey = profile.avatarKey,
                mediaKey = firstMedia,
                caption = caption.trim().ifBlank { "Fresh drop on Zippo" },
                timestampLabel = "Just now",
                isOwnStory = true,
                isViewed = false,
                sortOrder = 0
            )
        )

        val countLabel = if (allMediaKeys.size > 1) "${allMediaKeys.size} photos" else "a photo"
        dao.insertActivityLog(
            ActivityLogEntity(
                typeName = ActivityType.UPLOAD.name,
                actorHandle = profile.handle,
                targetHandle = profile.handle,
                summary = if (asStoryOnly) {
                    "Added $countLabel to Your Story"
                } else {
                    "Uploaded $countLabel to Zippo"
                },
                detail = caption.trim().ifBlank { location.trim() },
                mediaKey = firstMedia,
                postId = createdPostId,
                createdAtMillis = now
            )
        )
        true
    }

    fun createCameraCaptureUri(): Uri {
        val captureDir = File(context.cacheDir, "camera_captures").apply { mkdirs() }
        val file = File(captureDir, "capture_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private fun persistUriToInternalFile(uri: Uri): String? {
        return runCatching {
            val uploadsDir = File(context.filesDir, "uploads").apply { mkdirs() }
            val destFile = File(uploadsDir, "zippo_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            destFile.absolutePath
        }.getOrNull()
    }
}
