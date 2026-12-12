package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ActivityLogEntry
import com.example.data.model.ActivityType
import com.example.ui.components.ZippoMediaImage
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalZippoColors
import com.example.ui.theme.ZippoAmber
import com.example.ui.theme.ZippoCoral
import com.example.ui.theme.ZippoMagenta
import com.example.ui.theme.ZippoVerifiedBlue
import java.util.Calendar

private enum class ActivityBucket(val label: String) {
    TODAY("Today"),
    THIS_WEEK("This Week"),
    EARLIER("Earlier")
}

@Composable
fun ActivityLogScreen(
    entries: List<ActivityLogEntry>,
    onClose: () -> Unit,
    onOpenPost: (String) -> Unit,
    onOpenCreator: (String) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    onClearAll: () -> Unit
) {
    BackHandler(onBack = onClose)

    val zippoColors = LocalZippoColors.current
    var selectedFilter by remember { mutableStateOf<ActivityType?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }

    val likesCount = remember(entries) { entries.count { it.type == ActivityType.LIKE } }
    val followsCount = remember(entries) { entries.count { it.type == ActivityType.FOLLOW } }
    val uploadsCount = remember(entries) { entries.count { it.type == ActivityType.UPLOAD } }

    val filteredEntries = remember(entries, selectedFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        entries.filter { item ->
            val matchesType = selectedFilter == null || item.type == selectedFilter
            val matchesQuery = q.isEmpty() ||
                item.summary.lowercase().contains(q) ||
                item.detail.lowercase().contains(q) ||
                item.targetHandle.lowercase().contains(q)
            matchesType && matchesQuery
        }
    }

    val groupedEntries = remember(filteredEntries) {
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val sevenDaysAgo = startOfToday - 6L * 86_400_000L

        filteredEntries.groupBy { entry ->
            when {
                entry.createdAtMillis >= startOfToday -> ActivityBucket.TODAY
                entry.createdAtMillis >= sevenDaysAgo -> ActivityBucket.THIS_WEEK
                else -> ActivityBucket.EARLIER
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("activity_log_screen"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("activity_log_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_close)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.activity_log_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${entries.size} tracked interactions",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (entries.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("activity_log_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = "Clear activity log",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = zippoColors.subtleDivider)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("activity_log_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Summary Strip (Likes, Follows, Uploads)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ActivityMetricCard(
                            label = "Likes",
                            count = likesCount,
                            icon = Icons.Filled.Favorite,
                            accent = zippoColors.heartRed,
                            selected = selectedFilter == ActivityType.LIKE,
                            onClick = {
                                selectedFilter = if (selectedFilter == ActivityType.LIKE) null else ActivityType.LIKE
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("activity_metric_likes")
                        )
                        ActivityMetricCard(
                            label = "Follows",
                            count = followsCount,
                            icon = Icons.Filled.PersonAdd,
                            accent = ZippoVerifiedBlue,
                            selected = selectedFilter == ActivityType.FOLLOW,
                            onClick = {
                                selectedFilter = if (selectedFilter == ActivityType.FOLLOW) null else ActivityType.FOLLOW
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("activity_metric_follows")
                        )
                        ActivityMetricCard(
                            label = "Uploads",
                            count = uploadsCount,
                            icon = Icons.Filled.PhotoCamera,
                            accent = ZippoAmber,
                            selected = selectedFilter == ActivityType.UPLOAD,
                            onClick = {
                                selectedFilter = if (selectedFilter == ActivityType.UPLOAD) null else ActivityType.UPLOAD
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("activity_metric_uploads")
                        )
                    }
                }

                // Filter Chips
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedFilter == null,
                                onClick = { selectedFilter = null },
                                label = { Text("All (${entries.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("activity_filter_all")
                            )
                        }
                        items(ActivityType.entries) { type ->
                            val typeCount = entries.count { it.type == type }
                            FilterChip(
                                selected = selectedFilter == type,
                                onClick = {
                                    selectedFilter = if (selectedFilter == type) null else type
                                },
                                label = { Text("${type.label} ($typeCount)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("activity_filter_${type.name.lowercase()}")
                            )
                        }
                    }
                }

                // Search Input
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search likes, follows, uploads, @handles…") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = zippoColors.elevatedSurface,
                            unfocusedContainerColor = zippoColors.elevatedSurface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = zippoColors.subtleDivider
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("activity_log_search_input")
                    )
                }

                if (filteredEntries.isEmpty()) {
                    item {
                        EmptyActivityLogCard(
                            hasFilterOrSearch = selectedFilter != null || searchQuery.isNotBlank()
                        )
                    }
                } else {
                    ActivityBucket.entries.forEach { bucket ->
                        val bucketItems = groupedEntries[bucket].orEmpty()
                        if (bucketItems.isNotEmpty()) {
                            item(key = "header_${bucket.name}") {
                                Text(
                                    text = bucket.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                                )
                            }

                            items(
                                items = bucketItems,
                                key = { it.id }
                            ) { entry ->
                                ActivityLogRow(
                                    entry = entry,
                                    onClick = {
                                        when {
                                            entry.postId != null -> onOpenPost(entry.postId)
                                            entry.type == ActivityType.FOLLOW -> onOpenCreator(entry.targetHandle)
                                        }
                                    },
                                    onDelete = { onDeleteEntry(entry.id) }
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear Activity Log?") },
            text = {
                Text("This will remove your local history of likes, follows, uploads, comments, and saved actions.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        onClearAll()
                    }
                ) {
                    Text("Clear All", color = zippoColors.heartRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun ActivityMetricCard(
    label: String,
    count: Int,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zippoColors = LocalZippoColors.current
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.7.dp,
            color = if (selected) accent else zippoColors.subtleDivider
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActivityLogRow(
    entry: ActivityLogEntry,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val zippoColors = LocalZippoColors.current
    val (badgeIcon, badgeBrush) = when (entry.type) {
        ActivityType.LIKE -> Icons.Filled.Favorite to Brush.linearGradient(listOf(zippoColors.heartRed, ZippoCoral))
        ActivityType.FOLLOW -> Icons.Filled.PersonAdd to Brush.linearGradient(listOf(ZippoVerifiedBlue, ZippoMagenta))
        ActivityType.UPLOAD -> Icons.Filled.PhotoCamera to Brush.linearGradient(listOf(ZippoAmber, ZippoCoral))
        ActivityType.COMMENT -> Icons.Filled.ChatBubble to Brush.linearGradient(listOf(MaterialTheme.colorScheme.secondary, ZippoVerifiedBlue))
        ActivityType.BOOKMARK -> Icons.Filled.Bookmark to Brush.linearGradient(listOf(ZippoMagenta, ZippoCoral))
    }
    val isNavigable = entry.postId != null || entry.type == ActivityType.FOLLOW

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.6.dp, zippoColors.subtleDivider),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isNavigable) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag("activity_log_item_${entry.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(badgeBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = entry.type.label,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.summary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (entry.detail.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = entry.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${entry.type.label} • ${formatRelativeTime(entry.createdAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!entry.mediaKey.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(46.dp)
                ) {
                    ZippoMediaImage(
                        mediaKey = entry.mediaKey,
                        contentDescription = entry.summary,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("activity_delete_${entry.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Remove activity entry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyActivityLogCard(hasFilterOrSearch: Boolean) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp)
            .testTag("activity_log_empty")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = if (hasFilterOrSearch) {
                    "No matching activity"
                } else {
                    "Your Activity Log is empty"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (hasFilterOrSearch) {
                    "Try selecting All or clearing your search query."
                } else {
                    "Like photos, follow creators, or upload shots to see your interaction timeline here."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
