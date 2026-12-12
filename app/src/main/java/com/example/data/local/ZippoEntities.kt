package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val authorHandle: String,
    val authorName: String,
    val authorAvatarKey: String,
    val isVerified: Boolean,
    val isOwnPost: Boolean,
    val location: String,
    val mediaKeysSerialized: String,
    val filterName: String,
    val aspectRatioName: String,
    val caption: String,
    val categoryName: String,
    val likesCount: Int,
    val isLiked: Boolean,
    val isBookmarked: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: String,
    val authorHandle: String,
    val text: String,
    val createdAtMillis: Long
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val avatarKey: String,
    val mediaKey: String,
    val caption: String,
    val timestampLabel: String,
    val isOwnStory: Boolean,
    val isViewed: Boolean,
    val sortOrder: Int
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val handle: String,
    val displayName: String,
    val bio: String,
    val avatarKey: String,
    val followersCount: Int,
    val followingCount: Int,
    val isVerified: Boolean = false
)

@Entity(tableName = "creators")
data class CreatorEntity(
    @PrimaryKey val handle: String,
    val displayName: String,
    val bio: String,
    val avatarKey: String,
    val isVerified: Boolean,
    val followersCount: Int,
    val followingCount: Int,
    val isFollowing: Boolean
)

@Entity(tableName = "direct_messages")
data class DirectMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val peerHandle: String,
    val senderHandle: String,
    val text: String,
    val sharedMediaKey: String? = null,
    val createdAtMillis: Long
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val typeName: String,
    val actorHandle: String,
    val targetHandle: String,
    val summary: String,
    val detail: String = "",
    val mediaKey: String? = null,
    val postId: String? = null,
    val createdAtMillis: Long
)

