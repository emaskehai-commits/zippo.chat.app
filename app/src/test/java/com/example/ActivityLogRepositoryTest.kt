package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ZippoDatabase
import com.example.data.model.ActivityType
import com.example.data.model.AspectRatioOption
import com.example.data.model.PhotoFilter
import com.example.data.repository.ZippoRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ActivityLogRepositoryTest {
    private lateinit var db: ZippoDatabase
    private lateinit var repository: ZippoRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, ZippoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ZippoRepository(context, db.zippoDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `likes follows and uploads are persisted in activity logs`() = runBlocking {
        repository.seedIfNeeded()

        val initialLogs = repository.activityLogs.first()
        assertTrue(initialLogs.isNotEmpty())

        val posts = repository.posts.first()
        val unlikedPost = posts.first { !it.isLiked }
        val profile = repository.userProfile.first()
        val creator = repository.creators.first().first { !it.isFollowing }

        // Like a post
        repository.toggleLike(unlikedPost, profile.handle)
        // Follow a creator
        repository.toggleCreatorFollow(creator, profile)
        // Upload a photo
        val published = repository.publishPost(
            pickedUris = emptyList(),
            sampleDrawableKeys = listOf("drawable:neon_tokyo"),
            caption = "Midnight test frame",
            location = "Tokyo",
            filter = PhotoFilter.TOKYO_NEON,
            aspectRatio = AspectRatioOption.SQUARE_1_1,
            profile = profile,
            asStoryOnly = false
        )
        assertTrue(published)

        val updatedLogs = repository.activityLogs.first()
        assertTrue(updatedLogs.any { it.type == ActivityType.LIKE && it.postId == unlikedPost.id })
        assertTrue(updatedLogs.any { it.type == ActivityType.FOLLOW && it.targetHandle == creator.handle })
        assertTrue(updatedLogs.any { it.type == ActivityType.UPLOAD && it.detail == "Midnight test frame" })

        val logToDelete = updatedLogs.first()
        repository.deleteActivityLog(logToDelete.id)
        val afterDelete = repository.activityLogs.first()
        assertEquals(updatedLogs.size - 1, afterDelete.size)

        repository.clearActivityLogs()
        assertTrue(repository.activityLogs.first().isEmpty())
    }
}
