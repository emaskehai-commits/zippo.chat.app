package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PostItem
import com.example.ui.components.HeartBurstOverlay
import com.example.ui.components.StoryAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.ZippoMediaImage
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.LocalZippoColors

@Composable
fun SpotlightScreen(
    posts: List<PostItem>,
    onOpenCreator: (String) -> Unit,
    onToggleLike: (PostItem) -> Unit,
    onDoubleTapLike: (PostItem) -> Unit,
    onToggleBookmark: (PostItem) -> Unit,
    onOpenComments: (String) -> Unit,
    onShareToDm: (PostItem) -> Unit,
    onUploadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (posts.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "No reels yet",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { posts.size })

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val post = posts[page]
            SpotlightPage(
                post = post,
                isActive = pagerState.currentPage == page,
                onOpenCreator = { onOpenCreator(post.authorHandle) },
                onToggleLike = { onToggleLike(post) },
                onDoubleTapLike = { onDoubleTapLike(post) },
                onToggleBookmark = { onToggleBookmark(post) },
                onOpenComments = { onOpenComments(post.id) },
                onShareToDm = { onShareToDm(post) }
            )
        }

        // Top Spotlight Header Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.spotlight_title),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = onUploadClick,
                modifier = Modifier.testTag("spotlight_camera_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = stringResource(R.string.cd_quick_upload),
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun SpotlightPage(
    post: PostItem,
    isActive: Boolean,
    onOpenCreator: () -> Unit,
    onToggleLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenComments: () -> Unit,
    onShareToDm: () -> Unit
) {
    val zippoColors = LocalZippoColors.current
    var burstTrigger by remember { mutableIntStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition(label = "kenBurns")
    val ambientScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientZoom"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(post.id) {
                detectTapGestures(
                    onDoubleTap = {
                        burstTrigger++
                        onDoubleTapLike()
                    }
                )
            }
    ) {
        ZippoMediaImage(
            mediaKey = post.mediaKey,
            contentDescription = "Reel by ${post.authorHandle}",
            filter = post.filter,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = if (isActive) ambientScale else 1f
                    scaleX = s
                    scaleY = s
                }
        )

        // Bottom Gradient Scrim
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.84f))
                    )
                )
        )

        HeartBurstOverlay(
            triggerKey = burstTrigger,
            modifier = Modifier.align(Alignment.Center)
        )

        // Right Action Rail
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onToggleLike) {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_like_post),
                        tint = if (post.isLiked) zippoColors.heartRed else Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = formatCompactCount(post.likesCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onOpenComments) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = stringResource(R.string.cd_comment_post),
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = post.comments.size.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }

            IconButton(onClick = onShareToDm) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Send,
                    contentDescription = stringResource(R.string.cd_share_post),
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            IconButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (post.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(R.string.cd_bookmark_post),
                    tint = if (post.isBookmarked) MaterialTheme.colorScheme.secondary else Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Bottom-Left Creator & Caption Info
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 76.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onOpenCreator)
            ) {
                StoryAvatar(
                    avatarKey = post.authorAvatarKey,
                    username = post.authorHandle,
                    size = 38.dp,
                    hasUnseenStory = true
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "@${post.authorHandle}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                if (post.isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    VerifiedBadge()
                }
            }

            Text(
                text = post.caption,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.94f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.16f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (post.location.isNotBlank()) {
                            "Original Audio • ${post.location}"
                        } else {
                            "Original Audio • ${post.authorHandle}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
