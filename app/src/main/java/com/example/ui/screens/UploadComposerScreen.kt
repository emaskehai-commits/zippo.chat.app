package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.AspectRatioOption
import com.example.data.model.PhotoFilter
import com.example.ui.components.ZippoMediaImage
import com.example.ui.theme.LocalZippoColors
import com.example.ui.theme.ZippoAmber
import com.example.ui.theme.ZippoCoral
import com.example.ui.theme.ZippoMagenta
import com.example.ui.viewmodel.UploadDraftState

private val sampleRollItems = listOf(
    "drawable:neon_tokyo" to "Neon",
    "drawable:alpine_sunrise" to "Alpine",
    "drawable:artisan_coffee" to "Cafe",
    "drawable:cyber_studio" to "Studio"
)

private val quickTags = listOf("#zippo", "#nightvibes", "#streetphoto", "#goldenhour", "#minimal")

private sealed interface DraftMediaItem {
    data class Picked(val index: Int, val uri: Uri) : DraftMediaItem
    data class Sample(val key: String) : DraftMediaItem
}

@Composable
fun UploadComposerScreen(
    draft: UploadDraftState,
    createCameraUri: () -> Uri,
    onAddPickedUris: (List<Uri>) -> Unit,
    onToggleSample: (String) -> Unit,
    onAddAllSamples: (List<String>) -> Unit,
    onRemovePickedAt: (Int) -> Unit,
    onRemoveSampleKey: (String) -> Unit,
    onSetStoryMode: (Boolean) -> Unit,
    onFilterSelected: (PhotoFilter) -> Unit,
    onAspectRatioSelected: (AspectRatioOption) -> Unit,
    onCaptionChanged: (String) -> Unit,
    onLocationChanged: (String) -> Unit,
    onClearDraft: () -> Unit,
    onPublish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val zippoColors = LocalZippoColors.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val multiPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10),
        onResult = { uris ->
            if (uris.isNotEmpty()) {
                onAddPickedUris(uris)
            }
        }
    )

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            val captured = pendingCameraUri
            if (success && captured != null) {
                onAddPickedUris(listOf(captured))
            }
        }
    )

    val launchGallery: () -> Unit = {
        multiPhotoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val launchCamera: () -> Unit = {
        val uri = createCameraUri()
        pendingCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    val mediaItems = remember(draft.pickedUris, draft.sampleDrawableKeys) {
        draft.pickedUris.mapIndexed { idx, uri -> DraftMediaItem.Picked(idx, uri) } +
            draft.sampleDrawableKeys.map { DraftMediaItem.Sample(it) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (draft.asStoryOnly) {
                    stringResource(R.string.upload_story_title)
                } else {
                    stringResource(R.string.upload_title)
                },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (draft.totalCount > 1) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Collections,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${draft.totalCount} photos",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                if (draft.hasMedia) {
                    IconButton(
                        onClick = onClearDraft,
                        modifier = Modifier.testTag("clear_upload_draft_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_close)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Post vs Story Segmented Mode
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !draft.asStoryOnly,
                    onClick = { onSetStoryMode(false) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("upload_mode_post")
                ) {
                    Text(stringResource(R.string.upload_mode_post))
                }
                SegmentedButton(
                    selected = draft.asStoryOnly,
                    onClick = { onSetStoryMode(true) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("upload_mode_story")
                ) {
                    Text(stringResource(R.string.upload_mode_story))
                }
            }

            // Source Action Pills (Multi-Photo Gallery / Camera)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = launchGallery,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("upload_gallery_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.upload_pick_gallery))
                }

                OutlinedButton(
                    onClick = launchCamera,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("upload_camera_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.upload_take_photo))
                }
            }

            // Live Carousel Preview Stage
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = zippoColors.elevatedSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (mediaItems.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = launchGallery)
                            .padding(vertical = 42.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(ZippoAmber, ZippoCoral, ZippoMagenta))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddPhotoAlternate,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.upload_empty_prompt),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = stringResource(R.string.upload_select_photo_btn),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                            )
                        }
                    }
                } else {
                    val pagerState = rememberPagerState(pageCount = { mediaItems.size })
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(draft.aspectRatio.ratio)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            when (val item = mediaItems[page]) {
                                is DraftMediaItem.Picked -> AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(item.uri)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Selected upload preview ${page + 1}",
                                    contentScale = ContentScale.Crop,
                                    colorFilter = draft.filter.toColorFilter(),
                                    modifier = Modifier.fillMaxSize()
                                )
                                is DraftMediaItem.Sample -> ZippoMediaImage(
                                    mediaKey = item.key,
                                    contentDescription = "Sample preview ${page + 1}",
                                    filter = draft.filter,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        if (mediaItems.size > 1) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "${pagerState.currentPage + 1}/${mediaItems.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Aspect Ratio Switcher Pill
                        if (!draft.asStoryOnly) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                AspectRatioOption.entries.forEach { option ->
                                    val selected = draft.aspectRatio == option
                                    val bg by animateColorAsState(
                                        targetValue = if (selected) ZippoCoral else Color.Transparent,
                                        label = "ratioBg"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(bg)
                                            .clickable { onAspectRatioSelected(option) }
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                            .testTag("aspect_ratio_${option.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Selected Queue Strip (remove individual slides in carousel)
            if (mediaItems.size > 1) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(mediaItems) { idx, item ->
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(10.dp))
                        ) {
                            when (item) {
                                is DraftMediaItem.Picked -> AsyncImage(
                                    model = item.uri,
                                    contentDescription = "Slide ${idx + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                is DraftMediaItem.Sample -> ZippoMediaImage(
                                    mediaKey = item.key,
                                    contentDescription = "Slide ${idx + 1}",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(2.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.72f))
                                    .clickable {
                                        when (item) {
                                            is DraftMediaItem.Picked -> onRemovePickedAt(item.index)
                                            is DraftMediaItem.Sample -> onRemoveSampleKey(item.key)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove slide",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Studio Sample Roll + "Add All" button
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.upload_samples_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = { onAddAllSamples(sampleRollItems.map { it.first }) },
                        modifier = Modifier.testTag("add_all_samples_button")
                    ) {
                        Text(stringResource(R.string.upload_add_all_samples))
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(sampleRollItems) { (key, label) ->
                        val isSelected = key in draft.sampleDrawableKeys
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { onToggleSample(key) }
                                .testTag("sample_photo_$label")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                2.dp,
                                                MaterialTheme.colorScheme.primary,
                                                RoundedCornerShape(12.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                ZippoMediaImage(
                                    mediaKey = key,
                                    contentDescription = "$label studio sample",
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }

            // Live Filters Strip
            if (mediaItems.isNotEmpty()) {
                val firstPreview = mediaItems.first()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoFixHigh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Color Filters",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(PhotoFilter.entries) { filter ->
                            val selected = draft.filter == filter
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { onFilterSelected(filter) }
                                    .testTag("filter_option_${filter.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .then(
                                            if (selected) {
                                                Modifier.border(
                                                    2.dp,
                                                    MaterialTheme.colorScheme.primary,
                                                    RoundedCornerShape(14.dp)
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                ) {
                                    when (firstPreview) {
                                        is DraftMediaItem.Picked -> AsyncImage(
                                            model = firstPreview.uri,
                                            contentDescription = filter.displayName,
                                            contentScale = ContentScale.Crop,
                                            colorFilter = filter.toColorFilter(),
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        is DraftMediaItem.Sample -> ZippoMediaImage(
                                            mediaKey = firstPreview.key,
                                            contentDescription = filter.displayName,
                                            filter = filter,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = filter.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Caption & Hashtags
            OutlinedTextField(
                value = draft.caption,
                onValueChange = onCaptionChanged,
                placeholder = { Text(stringResource(R.string.upload_caption_hint)) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = zippoColors.subtleDivider
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upload_caption_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickTags) { tag ->
                    SuggestionChip(
                        onClick = {
                            val sep = if (draft.caption.isBlank() || draft.caption.endsWith(" ")) "" else " "
                            onCaptionChanged("${draft.caption}$sep$tag ")
                        },
                        label = { Text(tag, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            if (!draft.asStoryOnly) {
                OutlinedTextField(
                    value = draft.location,
                    onValueChange = onLocationChanged,
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.upload_location_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = zippoColors.subtleDivider
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_location_input")
                )
            }

            // Share CTA Button
            Button(
                onClick = onPublish,
                enabled = draft.hasMedia && !draft.isPublishing,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("publish_post_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = if (draft.hasMedia) {
                                Brush.linearGradient(listOf(ZippoCoral, ZippoAmber))
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                            },
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (draft.isPublishing) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.upload_sharing),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = if (draft.hasMedia) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (draft.asStoryOnly) {
                                    stringResource(R.string.upload_story_cta)
                                } else {
                                    stringResource(R.string.upload_share_cta)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (draft.hasMedia) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
