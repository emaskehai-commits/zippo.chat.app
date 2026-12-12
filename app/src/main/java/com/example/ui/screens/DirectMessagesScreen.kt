package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CreatorProfile
import com.example.data.model.DirectThread
import com.example.data.model.PostItem
import com.example.ui.components.StoryAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.ZippoMediaImage
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalZippoColors

@Composable
fun DirectInboxOverlay(
    threads: List<DirectThread>,
    ownHandle: String,
    onBack: () -> Unit,
    onOpenThread: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val zippoColors = LocalZippoColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("dm_inbox_overlay"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("dm_inbox_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_close)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = stringResource(R.string.dm_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "@$ownHandle",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = zippoColors.subtleDivider)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(
                items = threads,
                key = { it.peerHandle }
            ) { thread ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenThread(thread.peerHandle) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("dm_thread_${thread.peerHandle}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StoryAvatar(
                        avatarKey = thread.peerAvatarKey,
                        username = thread.peerHandle,
                        size = 54.dp,
                        hasUnseenStory = true
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = thread.peerName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (thread.isVerified) {
                                Spacer(modifier = Modifier.width(4.dp))
                                VerifiedBadge()
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        val preview = thread.lastMessage?.text?.ifBlank { "Shared a photo" }
                            ?: "Tap to start chatting"
                        Text(
                            text = preview,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    thread.lastMessage?.let { last ->
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatRelativeTime(last.createdAtMillis),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DirectChatOverlay(
    thread: DirectThread,
    ownHandle: String,
    onBack: () -> Unit,
    onOpenCreator: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val zippoColors = LocalZippoColors.current
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(thread.messages.size) {
        if (thread.messages.isNotEmpty()) {
            listState.animateScrollToItem(thread.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("dm_chat_overlay"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("dm_chat_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_close)
                )
            }
            StoryAvatar(
                avatarKey = thread.peerAvatarKey,
                username = thread.peerHandle,
                size = 38.dp,
                hasUnseenStory = false,
                onClick = onOpenCreator
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.clickable(onClick = onOpenCreator)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = thread.peerName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (thread.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        VerifiedBadge()
                    }
                }
                Text(
                    text = "@${thread.peerHandle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = zippoColors.subtleDivider)

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (thread.messages.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.dm_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(
                    items = thread.messages,
                    key = { it.id }
                ) { msg ->
                    val isMine = msg.senderHandle == ownHandle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isMine) 18.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 18.dp
                            ),
                            color = if (isMine) MaterialTheme.colorScheme.primary else zippoColors.elevatedSurface,
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                if (!msg.sharedMediaKey.isNullOrBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1.2f)
                                            .clip(RoundedCornerShape(12.dp))
                                    ) {
                                        ZippoMediaImage(
                                            mediaKey = msg.sharedMediaKey,
                                            contentDescription = "Shared photo",
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    if (msg.text.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                }
                                if (msg.text.isNotBlank()) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(stringResource(R.string.dm_message_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("dm_message_input")
            )
            IconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSendMessage(draft)
                        draft = ""
                    }
                },
                enabled = draft.isNotBlank(),
                modifier = Modifier.testTag("dm_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.dm_send),
                    tint = if (draft.isNotBlank()) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareToDmBottomSheet(
    post: PostItem,
    threads: List<DirectThread>,
    onDismiss: () -> Unit,
    onSendToCreator: (String) -> Unit,
    onSystemShare: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Send to",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            threads.forEach { thread ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSendToCreator(thread.peerHandle) }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("share_to_${thread.peerHandle}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StoryAvatar(
                        avatarKey = thread.peerAvatarKey,
                        username = thread.peerHandle,
                        size = 42.dp,
                        hasUnseenStory = false
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(thread.peerName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "@${thread.peerHandle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { onSendToCreator(thread.peerHandle) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(stringResource(R.string.dm_send))
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onSystemShare()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Share via other apps…")
            }
        }
    }
}

@Composable
fun CreatorProfileOverlay(
    creator: CreatorProfile,
    creatorPosts: List<PostItem>,
    onBack: () -> Unit,
    onToggleFollow: () -> Unit,
    onMessageCreator: () -> Unit,
    onOpenPost: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val zippoColors = LocalZippoColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("creator_profile_overlay"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("creator_profile_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_close)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "@${creator.handle}",
                style = MaterialTheme.typography.titleLarge
            )
            if (creator.isVerified) {
                Spacer(modifier = Modifier.width(6.dp))
                VerifiedBadge()
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item(span = { GridItemSpan(3) }) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StoryAvatar(
                            avatarKey = creator.avatarKey,
                            username = creator.handle,
                            size = 82.dp,
                            hasUnseenStory = true
                        )
                        Spacer(modifier = Modifier.width(20.dp))
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            CreatorStat(creatorPosts.size.toString(), stringResource(R.string.profile_posts))
                            CreatorStat(formatCompactCount(creator.followersCount), stringResource(R.string.profile_followers))
                            CreatorStat(creator.followingCount.toString(), stringResource(R.string.profile_following))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = creator.displayName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (creator.bio.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = creator.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (creator.isFollowing) {
                            OutlinedButton(
                                onClick = onToggleFollow,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("creator_follow_button")
                            ) {
                                Text(stringResource(R.string.profile_following_btn))
                            }
                        } else {
                            Button(
                                onClick = onToggleFollow,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("creator_follow_button")
                            ) {
                                Text(stringResource(R.string.profile_follow))
                            }
                        }

                        OutlinedButton(
                            onClick = onMessageCreator,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("creator_message_button")
                        ) {
                            Text(stringResource(R.string.profile_message_btn))
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(thickness = 0.5.dp, color = zippoColors.subtleDivider)
                }
            }

            items(
                items = creatorPosts,
                key = { it.id }
            ) { post ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onOpenPost(post.id) }
                ) {
                    ZippoMediaImage(
                        mediaKey = post.mediaKey,
                        contentDescription = "Post by ${post.authorHandle}",
                        filter = post.filter,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatorStat(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
