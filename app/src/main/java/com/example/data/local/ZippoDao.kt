package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ZippoDao {
    @Query("SELECT * FROM posts ORDER BY createdAtMillis DESC")
    fun observePosts(): Flow<List<PostEntity>>

    @Query("SELECT COUNT(*) FROM posts")
    suspend fun getPostCount(): Int

    @Query("SELECT * FROM posts WHERE id = :postId LIMIT 1")
    suspend fun getPostById(postId: String): PostEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    @Query("UPDATE posts SET isLiked = :liked, likesCount = :likesCount WHERE id = :postId")
    suspend fun updateLike(postId: String, liked: Boolean, likesCount: Int)

    @Query("UPDATE posts SET isBookmarked = :bookmarked WHERE id = :postId")
    suspend fun updateBookmark(postId: String, bookmarked: Boolean)

    @Query("UPDATE posts SET caption = :caption WHERE id = :postId")
    suspend fun updateCaption(postId: String, caption: String)

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deletePost(postId: String)

    @Query("SELECT * FROM comments ORDER BY createdAtMillis ASC")
    fun observeComments(): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<CommentEntity>)

    @Query("DELETE FROM comments WHERE postId = :postId")
    suspend fun deleteCommentsForPost(postId: String)

    @Query("SELECT * FROM stories ORDER BY sortOrder ASC")
    fun observeStories(): Flow<List<StoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: StoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStories(stories: List<StoryEntity>)

    @Query("UPDATE stories SET isViewed = 1 WHERE id = :storyId")
    suspend fun markStoryViewed(storyId: String)

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET isVerified = :verified WHERE id = 1")
    suspend fun updateUserVerified(verified: Boolean)

    @Query("UPDATE posts SET isVerified = :verified WHERE isOwnPost = 1")
    suspend fun updateOwnPostsVerification(verified: Boolean)

    @Query("SELECT * FROM creators ORDER BY handle ASC")
    fun observeCreators(): Flow<List<CreatorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreators(creators: List<CreatorEntity>)

    @Query("UPDATE creators SET isFollowing = :following, followersCount = :followersCount WHERE handle = :handle")
    suspend fun updateCreatorFollow(handle: String, following: Boolean, followersCount: Int)

    @Query("SELECT * FROM direct_messages ORDER BY createdAtMillis ASC")
    fun observeDirectMessages(): Flow<List<DirectMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDirectMessage(message: DirectMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDirectMessages(messages: List<DirectMessageEntity>)

    @Query("SELECT * FROM activity_logs ORDER BY createdAtMillis DESC")
    fun observeActivityLogs(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(entry: ActivityLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLogs(entries: List<ActivityLogEntity>)

    @Query("DELETE FROM activity_logs WHERE id = :id")
    suspend fun deleteActivityLog(id: Long)

    @Query("DELETE FROM activity_logs")
    suspend fun clearActivityLogs()
}
