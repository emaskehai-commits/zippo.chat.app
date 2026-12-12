package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import com.example.R

enum class PhotoFilter(val displayName: String) {
    ORIGINAL("Original"),
    CLARENDON("Clarendon"),
    WARM_GOLD("Golden"),
    TOKYO_NEON("Neon"),
    VELVET("Velvet"),
    FADE("Fade"),
    NOIR("Noir");

    fun toColorFilter(): ColorFilter? {
        val matrix = when (this) {
            ORIGINAL -> return null
            CLARENDON -> ColorMatrix(
                floatArrayOf(
                    1.15f, 0f, 0f, 0f, 6f,
                    0f, 1.12f, 0f, 0f, 4f,
                    0f, 0f, 1.22f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            WARM_GOLD -> ColorMatrix(
                floatArrayOf(
                    1.18f, 0.06f, 0f, 0f, 12f,
                    0.02f, 1.08f, 0f, 0f, 6f,
                    0f, 0f, 0.86f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            TOKYO_NEON -> ColorMatrix(
                floatArrayOf(
                    1.12f, 0f, 0.12f, 0f, 4f,
                    0f, 0.96f, 0.08f, 0f, 0f,
                    0.08f, 0.05f, 1.28f, 0f, 14f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            VELVET -> ColorMatrix(
                floatArrayOf(
                    1.08f, 0.04f, 0.04f, 0f, -8f,
                    0f, 0.98f, 0.04f, 0f, -6f,
                    0.05f, 0f, 1.10f, 0f, 4f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            FADE -> ColorMatrix(
                floatArrayOf(
                    0.90f, 0.05f, 0.05f, 0f, 18f,
                    0.03f, 0.92f, 0.05f, 0f, 16f,
                    0.04f, 0.04f, 0.94f, 0f, 20f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            NOIR -> ColorMatrix().apply { setToSaturation(0f) }
        }
        return ColorFilter.colorMatrix(matrix)
    }
}

enum class AspectRatioOption(val label: String, val ratio: Float) {
    SQUARE_1_1("1:1", 1f),
    PORTRAIT_4_5("4:5", 0.8f),
    LANDSCAPE_16_9("16:9", 1.77f)
}

enum class ExploreCategory(val label: String) {
    FOR_YOU("For You"),
    STREET("Street"),
    NATURE("Nature"),
    MINIMAL("Minimal"),
    STUDIO("Studio")
}

sealed class MediaSource {
    data class Drawable(@DrawableRes val resId: Int) : MediaSource()
    data class LocalFile(val path: String) : MediaSource()

    companion object {
        fun fromKey(key: String): MediaSource {
            return if (key.startsWith("drawable:")) {
                val id = when (key.removePrefix("drawable:")) {
                    "neon_tokyo" -> R.drawable.img_post_neon_tokyo_1796055301312
                    "alpine_sunrise" -> R.drawable.img_post_alpine_sunrise_1796055301823
                    "artisan_coffee" -> R.drawable.img_post_artisan_coffee_1796055301871
                    "cyber_studio" -> R.drawable.img_post_cyber_studio_1796055302051
                    else -> R.drawable.img_post_neon_tokyo_1796055301312
                }
                Drawable(id)
            } else {
                LocalFile(key)
            }
        }
    }
}

data class UserProfile(
    val handle: String,
    val displayName: String,
    val bio: String,
    val avatarKey: String,
    val followersCount: Int,
    val followingCount: Int,
    val isVerified: Boolean = false
)

data class CreatorProfile(
    val handle: String,
    val displayName: String,
    val bio: String,
    val avatarKey: String,
    val isVerified: Boolean,
    val followersCount: Int,
    val followingCount: Int,
    val isFollowing: Boolean
)

data class StoryItem(
    val id: String,
    val username: String,
    val displayName: String,
    val avatarKey: String,
    val mediaKey: String,
    val caption: String,
    val timestampLabel: String,
    val isOwnStory: Boolean = false,
    val isViewed: Boolean = false
)

data class CommentItem(
    val id: Long,
    val postId: String,
    val authorHandle: String,
    val text: String,
    val createdAtMillis: Long
)

data class PostItem(
    val id: String,
    val authorHandle: String,
    val authorName: String,
    val authorAvatarKey: String,
    val isVerified: Boolean,
    val isOwnPost: Boolean,
    val location: String,
    val mediaKeys: List<String>,
    val filter: PhotoFilter,
    val aspectRatio: AspectRatioOption,
    val caption: String,
    val category: ExploreCategory,
    val likesCount: Int,
    val isLiked: Boolean,
    val isBookmarked: Boolean,
    val createdAtMillis: Long,
    val comments: List<CommentItem> = emptyList()
) {
    val mediaKey: String get() = mediaKeys.firstOrNull().orEmpty()
    val isCarousel: Boolean get() = mediaKeys.size > 1
}

data class NotificationItem(
    val id: String,
    val actorHandle: String,
    val actorAvatarKey: String,
    val message: String,
    val timeAgo: String,
    val postMediaKey: String? = null
)

data class DirectMessageItem(
    val id: Long,
    val peerHandle: String,
    val senderHandle: String,
    val text: String,
    val sharedMediaKey: String? = null,
    val createdAtMillis: Long
)

data class DirectThread(
    val peerHandle: String,
    val peerName: String,
    val peerAvatarKey: String,
    val isVerified: Boolean,
    val messages: List<DirectMessageItem>
) {
    val lastMessage: DirectMessageItem? get() = messages.lastOrNull()
}

enum class ActivityType(val label: String) {
    LIKE("Likes"),
    FOLLOW("Follows"),
    UPLOAD("Uploads"),
    COMMENT("Comments"),
    BOOKMARK("Saved")
}

data class ActivityLogEntry(
    val id: Long,
    val type: ActivityType,
    val actorHandle: String,
    val targetHandle: String,
    val summary: String,
    val detail: String = "",
    val mediaKey: String? = null,
    val postId: String? = null,
    val createdAtMillis: Long
)

