package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PhotoFilter
import com.example.data.model.PostItem
import com.example.data.model.StoryItem
import com.example.ui.components.HeartBurstOverlay
import com.example.ui.components.StoryAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.ZippoMediaImage
import com.example.ui.components.ZippoWordmark
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalZippoColors
import com.example.ui.theme.ThemeMode

@Composable
fun HomeFeedScreen(
    posts: List<PostItem>,
    stories: List<StoryItem>,
    themeMode: ThemeMode,
    listState: LazyListState,
    onCycleTheme: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenDirectInbox: () -> Unit,
    onAddStoryClick: () -> Unit,
    onOpenStory: (Int) -> Unit,
    onOpenCreator: (String) -> Unit,
    onToggleLike: (PostItem) -> Unit,
    onDoubleTapLike: (PostItem) -> Unit,
    onToggleBookmark: (PostItem) -> Unit,
    onOpenComments: (String) -> Unit,
    onAddCaption: (PostItem, String) -> Unit,
    onShareToDm: (PostItem) -> Unit,
    onDeletePost: (String) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val zippoColors = LocalZippoColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HomeTopBar(
            themeMode = themeMode,
            onCycleTheme = onCycleTheme,
            onOpenNotifications = onOpenNotifications,
            onOpenDirectInbox = onOpenDirectInbox
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            if (stories.isNotEmpty()) {
                item(key = "stories_tray") {
                    StoriesTray(
                        stories = stories,
                        onOpenStory = onOpenStory,
                        onAddStoryClick = onAddStoryClick
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = zippoColors.subtleDivider
                    )
                }
            }

            if (posts.isEmpty()) {
                item(key = "empty_feed") {
                    EmptyFeedCard(onUploadClick = onAddStoryClick)
                }
            } else {
                items(
                    items = posts,
                    key = { it.id }
                ) { post ->
                    FeedPostCard(
                        post = post,
                        onOpenCreator = { onOpenCreator(post.authorHandle) },
                        onToggleLike = { onToggleLike(post) },
                        onDoubleTapLike = { onDoubleTapLike(post) },
                        onToggleBookmark = { onToggleBookmark(post) },
                        onOpenComments = { onOpenComments(post.id) },
                        onAddCaption = { caption -> onAddCaption(post, caption) },
                        onShareToDm = { onShareToDm(post) },
                        onDeletePost = { onDeletePost(post.id) },
                        onNotify = onNotify
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    themeMode: ThemeMode,
    onCycleTheme: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenDirectInbox: () -> Unit
) {
    val zippoColors = LocalZippoColors.current
    val themeIcon = when (themeMode) {
        ThemeMode.DARK -> Icons.Filled.DarkMode
        ThemeMode.LIGHT -> Icons.Filled.LightMode
        ThemeMode.SYSTEM -> Icons.Outlined.AutoAwesome
    }
    val themeLabel = when (themeMode) {
        ThemeMode.DARK -> stringResource(R.string.theme_dark)
        ThemeMode.LIGHT -> stringResource(R.string.theme_light)
        ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ZippoWordmark()

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Surface(
                onClick = onCycleTheme,
                shape = CircleShape,
                color = zippoColors.elevatedSurface,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("theme_toggle_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = themeIcon,
                        contentDescription = stringResource(R.string.cd_toggle_theme),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = themeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("notifications_button")
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_notifications),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(zippoColors.heartRed)
                    )
                }
            }

            IconButton(
                onClick = onOpenDirectInbox,
                modifier = Modifier.testTag("dm_inbox_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Forum,
                    contentDescription = stringResource(R.string.cd_direct_messages),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
private fun StoriesTray(
    stories: List<StoryItem>,
    onOpenStory: (Int) -> Unit,
    onAddStoryClick: () -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        itemsIndexed(
            items = stories,
            key = { _, item -> item.id }
        ) { index, story ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(74.dp)
                    .testTag("story_item_${story.id}")
                    .clickable { onOpenStory(index) }
            ) {
                StoryAvatar(
                    avatarKey = story.avatarKey,
                    username = story.username,
                    size = 68.dp,
                    hasUnseenStory = !story.isViewed,
                    showAddBadge = story.isOwnStory,
                    onClick = {
                        if (story.isOwnStory) {
                            onAddStoryClick()
                        } else {
                            onOpenStory(index)
                        }
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (story.isOwnStory) stringResource(R.string.your_story) else story.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (story.isViewed) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onBackground
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun FeedPostCard(
    post: PostItem,
    onOpenCreator: () -> Unit,
    onToggleLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenComments: () -> Unit,
    onAddCaption: (String) -> Unit,
    onShareToDm: () -> Unit,
    onDeletePost: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val zippoColors = LocalZippoColors.current

    var burstTrigger by remember { mutableIntStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }
    var captionExpanded by remember { mutableStateOf(false) }
    var draftCaption by remember(post.id) { mutableStateOf("") }

    val pagerState = rememberPagerState(pageCount = { post.mediaKeys.size.coerceAtLeast(1) })

    val heartColor by animateColorAsState(
        targetValue = if (post.isLiked) zippoColors.heartRed else MaterialTheme.colorScheme.onBackground,
        label = "heartColor"
    )
    val heartScale by animateFloatAsState(
        targetValue = if (post.isLiked) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "heartScale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .testTag("post_card_${post.id}")
    ) {
        // Post Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StoryAvatar(
                avatarKey = post.authorAvatarKey,
                username = post.authorHandle,
                size = 38.dp,
                hasUnseenStory = true,
                onClick = onOpenCreator
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenCreator)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = post.authorHandle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (post.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        VerifiedBadge()
                    }
                    if (post.filter != PhotoFilter.ORIGINAL) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = zippoColors.elevatedSurface
                        ) {
                            Text(
                                text = post.filter.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (post.location.isNotBlank()) {
                    Text(
                        text = post.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("post_more_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = stringResource(R.string.cd_more_options),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.copy_caption)) },
                        onClick = {
                            menuExpanded = false
                            if (post.caption.isBlank()) {
                                onNotify("No caption to copy")
                            } else {
                                clipboard.setText(AnnotatedString(post.caption))
                                onNotify("Caption copied")
                            }
                        }
                    )
                    if (post.isOwnPost) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.delete_post),
                                    color = zippoColors.heartRed
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDeletePost()
                            }
                        )
                    }
                }
            }
        }

        // Photo Surface / Carousel with Double-Tap Heart Burst
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(post.aspectRatio.ratio)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .pointerInput(post.id) {
                    detectTapGestures(
                        onDoubleTap = {
                            burstTrigger++
                            onDoubleTapLike()
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (post.isCarousel) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    ZippoMediaImage(
                        mediaKey = post.mediaKeys[page],
                        contentDescription = "Photo ${page + 1} by ${post.authorHandle}",
                        filter = post.filter,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.68f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1}/${post.mediaKeys.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            } else {
                ZippoMediaImage(
                    mediaKey = post.mediaKey,
                    contentDescription = "Photo by ${post.authorHandle}",
                    filter = post.filter,
                    modifier = Modifier.fillMaxSize()
                )
            }

            HeartBurstOverlay(triggerKey = burstTrigger)
        }

        // Action Bar (with centered Carousel dots)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleLike,
                    modifier = Modifier.testTag("like_button_${post.id}")
                ) {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_like_post),
                        tint = heartColor,
                        modifier = Modifier
                            .size(26.dp)
                            .scale(heartScale)
                    )
                }

                IconButton(
                    onClick = onOpenComments,
                    modifier = Modifier.testTag("comment_button_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = stringResource(R.string.cd_comment_post),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = onShareToDm,
                    modifier = Modifier.testTag("share_button_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = stringResource(R.string.cd_share_post),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_button_${post.id}")
                ) {
                    Icon(
                        imageVector = if (post.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark_post),
                        tint = if (post.isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            if (post.isCarousel) {
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    repeat(post.mediaKeys.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(if (active) 7.dp else 5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                )
                        )
                    }
                }
            }
        }

        // Likes, Displayed Captions, Inline Caption Input, Comments preview & Timestamp
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = pluralStringResource(R.plurals.likes_count, post.likesCount, post.likesCount),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            val captionLines = post.caption
                .split("\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            if (captionLines.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                captionLines.forEachIndexed { index, line ->
                    val annotatedCaption = buildAnnotatedString {
                        if (index == 0) {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                append(post.authorHandle)
                                append("  ")
                            }
                        }
                        append(line)
                    }
                    Text(
                        text = annotatedCaption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = if (captionExpanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clickable { captionExpanded = !captionExpanded }
                            .padding(vertical = 1.dp)
                            .testTag("post_caption_text_${post.id}_$index")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val submitCaption = {
                val trimmed = draftCaption.trim()
                if (trimmed.isNotEmpty()) {
                    onAddCaption(trimmed)
                    draftCaption = ""
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draftCaption,
                    onValueChange = { draftCaption = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.add_caption_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall,
                    shape = RoundedCornerShape(20.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitCaption() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = zippoColors.elevatedSurface,
                        unfocusedContainerColor = zippoColors.elevatedSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = zippoColors.subtleDivider
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("post_caption_input_${post.id}")
                )

                Surface(
                    onClick = submitCaption,
                    enabled = draftCaption.isNotBlank(),
                    shape = CircleShape,
                    color = if (draftCaption.isNotBlank()) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        zippoColors.elevatedSurface
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("post_caption_submit_${post.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = stringResource(R.string.cd_add_caption),
                            tint = if (draftCaption.isNotBlank()) {
                                Color.White
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (post.comments.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = pluralStringResource(R.plurals.view_all_comments, post.comments.size, post.comments.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .testTag("view_comments_${post.id}")
                        .clickable(onClick = onOpenComments)
                        .padding(vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = formatRelativeTime(post.createdAtMillis),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyFeedCard(onUploadClick: () -> Unit) {
    Surface(
        onClick = onUploadClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.PhotoCamera,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.empty_feed_title),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.empty_feed_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
