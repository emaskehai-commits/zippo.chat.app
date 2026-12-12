package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UserProfile
import com.example.data.preferences.ZippoSettingsState
import com.example.ui.components.StoryAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.LocalZippoColors
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ZippoVerifiedBlue
import com.example.ui.viewmodel.InfoSection

@Composable
fun InstagramSettingsScreen(
    profile: UserProfile,
    verifiedEmail: String?,
    themeMode: ThemeMode,
    settingsState: ZippoSettingsState,
    onClose: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenSavedPosts: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenVerificationBilling: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onTogglePrivateAccount: (Boolean) -> Unit,
    onToggleActivityStatus: (Boolean) -> Unit,
    onToggleCommentsFromEveryone: (Boolean) -> Unit,
    onToggleTagsAndMentions: (Boolean) -> Unit,
    onToggleHighQualityUploads: (Boolean) -> Unit,
    onTogglePushLikes: (Boolean) -> Unit,
    onTogglePushComments: (Boolean) -> Unit,
    onTogglePushDm: (Boolean) -> Unit,
    onToggleSecurityAlerts: (Boolean) -> Unit,
    onOpenInfo: (InfoSection) -> Unit,
    onSignOut: () -> Unit
) {
    BackHandler(onBack = onClose)

    val zippoColors = LocalZippoColors.current
    var searchQuery by remember { mutableStateOf("") }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val q = searchQuery.trim().lowercase()
    fun matches(vararg keywords: String): Boolean =
        q.isEmpty() || keywords.any { it.lowercase().contains(q) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("instagram_settings_screen"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar (Instagram Settings and activity)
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
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_close)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            HorizontalDivider(thickness = 0.5.dp, color = zippoColors.subtleDivider)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Search Bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search settings…") },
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
                            .testTag("settings_search_input")
                    )
                }

                // Accounts Center Card
                if (matches("accounts center", "account", "profile", "email", "age", "14+", "password")) {
                    item {
                        SettingsSectionGroup(title = "Your account") {
                            Card(
                                onClick = {
                                    onClose()
                                    onEditProfile()
                                },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(0.8.dp, zippoColors.subtleDivider),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_accounts_center_card")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StoryAvatar(
                                        avatarKey = profile.avatarKey,
                                        username = profile.handle,
                                        size = 48.dp,
                                        hasUnseenStory = true
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "Accounts Center",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (profile.isVerified) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                VerifiedBadge()
                                            }
                                        }
                                        Text(
                                            text = "@${profile.handle} • ${verifiedEmail ?: "Google Confirmed"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Edit profile, security & 14+ verified identity",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // How you use Zippo
                if (matches("saved", "activity", "notifications", "theme", "appearance", "dark", "light")) {
                    item {
                        SettingsSectionGroup(title = "How you use Zippo") {
                            SettingsCardContainer {
                                if (matches("saved", "bookmark")) {
                                    SettingsActionRow(
                                        icon = Icons.Filled.BookmarkBorder,
                                        title = "Saved",
                                        subtitle = "View posts you bookmarked",
                                        onClick = {
                                            onClose()
                                            onOpenSavedPosts()
                                        },
                                        testTag = "settings_row_saved"
                                    )
                                }
                                if (matches("activity", "likes", "history")) {
                                    SettingsDivider()
                                    SettingsActionRow(
                                        icon = Icons.Filled.History,
                                        title = "Your activity",
                                        subtitle = "Recent likes, comments & follows",
                                        onClick = {
                                            onClose()
                                            onOpenActivity()
                                        },
                                        testTag = "settings_row_activity"
                                    )
                                }
                                if (matches("notifications", "alerts", "push")) {
                                    SettingsDivider()
                                    SettingsActionRow(
                                        icon = Icons.Filled.NotificationsNone,
                                        title = "Notifications",
                                        subtitle = buildString {
                                            val enabledCount = listOf(
                                                settingsState.pushLikesEnabled,
                                                settingsState.pushCommentsEnabled,
                                                settingsState.pushDmEnabled,
                                                settingsState.securityAlertsEnabled
                                            ).count { it }
                                            append("$enabledCount of 4 alert channels active")
                                        },
                                        onClick = { showNotificationsDialog = true },
                                        testTag = "settings_row_notifications"
                                    )
                                }
                                if (matches("appearance", "theme", "dark", "light", "auto")) {
                                    SettingsDivider()
                                    SettingsActionRow(
                                        icon = Icons.Filled.DarkMode,
                                        title = "Appearance",
                                        subtitle = when (themeMode) {
                                            ThemeMode.DARK -> "Dark mode"
                                            ThemeMode.LIGHT -> "Light mode"
                                            ThemeMode.SYSTEM -> "Match system theme"
                                        },
                                        trailingText = when (themeMode) {
                                            ThemeMode.DARK -> stringResource(R.string.theme_dark)
                                            ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                                            ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                                        },
                                        onClick = { showThemeDialog = true },
                                        testTag = "settings_row_appearance"
                                    )
                                }
                            }
                        }
                    }
                }

                // For creators & verification (Paid Subscription)
                if (matches("verified", "badge", "subscription", "billing", "creator", "pay")) {
                    item {
                        SettingsSectionGroup(title = "For creators and verification") {
                            SettingsCardContainer {
                                SettingsActionRow(
                                    icon = Icons.Filled.Verified,
                                    iconTint = ZippoVerifiedBlue,
                                    title = "Zippo Verified",
                                    subtitle = if (profile.isVerified) {
                                        "Active Google Play subscription • Blue badge shown"
                                    } else {
                                        "Subscribe via Google Play for blue badge & support"
                                    },
                                    trailingText = if (profile.isVerified) "Active" else "Subscribe",
                                    trailingColor = ZippoVerifiedBlue,
                                    onClick = onOpenVerificationBilling,
                                    testTag = "settings_row_verified"
                                )
                            }
                        }
                    }
                }

                // Who can see your content
                if (matches("privacy", "private", "activity status", "online")) {
                    item {
                        SettingsSectionGroup(title = "Who can see your content") {
                            SettingsCardContainer {
                                SettingsToggleRow(
                                    icon = Icons.Filled.Lock,
                                    title = "Account privacy",
                                    subtitle = if (settingsState.isPrivateAccount) {
                                        "Private account — only approved followers see new posts"
                                    } else {
                                        "Public account — anyone on Zippo can view your feed"
                                    },
                                    checked = settingsState.isPrivateAccount,
                                    onCheckedChange = onTogglePrivateAccount,
                                    testTag = "settings_switch_private_account"
                                )
                                SettingsDivider()
                                SettingsToggleRow(
                                    icon = Icons.Filled.Visibility,
                                    title = "Show activity status",
                                    subtitle = "Allow creators you follow to see when you are active",
                                    checked = settingsState.showActivityStatus,
                                    onCheckedChange = onToggleActivityStatus,
                                    testTag = "settings_switch_activity_status"
                                )
                            }
                        }
                    }
                }

                // How others can interact with you
                if (matches("comments", "tags", "mentions", "interact")) {
                    item {
                        SettingsSectionGroup(title = "How others can interact with you") {
                            SettingsCardContainer {
                                SettingsToggleRow(
                                    icon = Icons.Filled.ChatBubbleOutline,
                                    title = "Allow comments from everyone",
                                    subtitle = if (settingsState.allowCommentsFromEveryone) {
                                        "Anyone can reply under your posts"
                                    } else {
                                        "Restricted to people you follow"
                                    },
                                    checked = settingsState.allowCommentsFromEveryone,
                                    onCheckedChange = onToggleCommentsFromEveryone,
                                    testTag = "settings_switch_comments"
                                )
                                SettingsDivider()
                                SettingsToggleRow(
                                    icon = Icons.Filled.Tag,
                                    title = "Tags and mentions",
                                    subtitle = "Allow creators to @mention you in captions",
                                    checked = settingsState.allowTagsAndMentions,
                                    onCheckedChange = onToggleTagsAndMentions,
                                    testTag = "settings_switch_tags"
                                )
                            }
                        }
                    }
                }

                // Your app and media
                if (matches("media", "quality", "upload", "photo", "hd")) {
                    item {
                        SettingsSectionGroup(title = "Your app and media") {
                            SettingsCardContainer {
                                SettingsToggleRow(
                                    icon = Icons.Filled.HighQuality,
                                    title = "Upload at highest quality",
                                    subtitle = "Preserve crisp studio resolution on uploads",
                                    checked = settingsState.highQualityUploads,
                                    onCheckedChange = onToggleHighQualityUploads,
                                    testTag = "settings_switch_hq_uploads"
                                )
                            }
                        }
                    }
                }

                // More info and support
                if (matches("help", "support", "privacy", "terms", "about", "age", "14+")) {
                    item {
                        SettingsSectionGroup(title = "More info and support") {
                            SettingsCardContainer {
                                SettingsActionRow(
                                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                                    title = stringResource(R.string.info_help_center_title),
                                    subtitle = "Guides for verification, uploads & 14+ eligibility",
                                    onClick = { onOpenInfo(InfoSection.HELP_CENTER) },
                                    testTag = "settings_row_help_center"
                                )
                                SettingsDivider()
                                SettingsActionRow(
                                    icon = Icons.Filled.SupportAgent,
                                    title = stringResource(R.string.info_support_title),
                                    subtitle = "Contact Zippo Trust & Support Desk",
                                    onClick = { onOpenInfo(InfoSection.SUPPORT) },
                                    testTag = "settings_row_support"
                                )
                                SettingsDivider()
                                SettingsActionRow(
                                    icon = Icons.Filled.Lock,
                                    title = stringResource(R.string.info_privacy_title),
                                    subtitle = "How Zippo safeguards your identity & photos",
                                    onClick = { onOpenInfo(InfoSection.PRIVACY) },
                                    testTag = "settings_row_privacy_policy"
                                )
                                SettingsDivider()
                                SettingsActionRow(
                                    icon = Icons.Filled.Gavel,
                                    title = stringResource(R.string.info_terms_title),
                                    subtitle = "Rules, 14+ age policy & creator billing terms",
                                    onClick = { onOpenInfo(InfoSection.TERMS) },
                                    testTag = "settings_row_terms"
                                )
                                SettingsDivider()
                                SettingsActionRow(
                                    icon = Icons.Filled.Info,
                                    title = "About",
                                    subtitle = "Zippo v1.0 • Age 14+ • Google-Confirmed",
                                    onClick = { showAboutDialog = true },
                                    testTag = "settings_row_about"
                                )
                            }
                        }
                    }
                }

                // Login & Security
                if (matches("login", "security", "sign out", "log out", "passphrase")) {
                    item {
                        SettingsSectionGroup(title = "Login") {
                            SettingsCardContainer {
                                SettingsActionRow(
                                    icon = Icons.Filled.Security,
                                    title = "Security & Google Confirmation",
                                    subtitle = verifiedEmail ?: "PBKDF2-SHA256 + Google Identity active",
                                    onClick = { showSecurityDialog = true },
                                    testTag = "settings_row_security"
                                )
                                SettingsDivider()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            onClose()
                                            onSignOut()
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                        .testTag("settings_logout_button"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = null,
                                        tint = zippoColors.heartRed,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = "Log out @${profile.handle}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = zippoColors.heartRed
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = { Text("Notification Controls") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DialogSwitchRow("Likes", settingsState.pushLikesEnabled, onTogglePushLikes)
                    DialogSwitchRow("Comments", settingsState.pushCommentsEnabled, onTogglePushComments)
                    DialogSwitchRow("Direct messages", settingsState.pushDmEnabled, onTogglePushDm)
                    DialogSwitchRow("Security alerts", settingsState.securityAlertsEnabled, onToggleSecurityAlerts)
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) {
                    Text("Done")
                }
            }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Appearance") },
            text = {
                Column {
                    listOf(
                        ThemeMode.DARK to "Dark mode (Obsidian)",
                        ThemeMode.LIGHT to "Light mode (Daylight)",
                        ThemeMode.SYSTEM to "System default"
                    ).forEach { (mode, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    onSelectThemeMode(mode)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = themeMode == mode,
                                onClick = {
                                    onSelectThemeMode(mode)
                                    showThemeDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showSecurityDialog) {
        AlertDialog(
            onDismissRequest = { showSecurityDialog = false },
            title = { Text("Account Security") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Google-Confirmed Session: ${verifiedEmail ?: "Active"}")
                    Text("• Local Passphrase Vault: 120,000-round PBKDF2-HMAC-SHA256")
                    Text("• Age Eligibility Policy: 14+ Verified")
                    Text("• Verified Badge: ${if (profile.isVerified) "Active Paid Subscription" else "Not Subscribed"}")
                }
            },
            confirmButton = {
                TextButton(onClick = { showSecurityDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About Zippo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Zippo Visual Community • Version 1.0")
                    Text("Minimum Age Requirement: 14 years and older.")
                    Text("Optional Zippo Verified blue checkmark available through Google Play Subscriptions.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        content()
    }
}

@Composable
private fun SettingsCardContainer(content: @Composable () -> Unit) {
    val zippoColors = LocalZippoColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.6.dp, zippoColors.subtleDivider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SettingsDivider() {
    val zippoColors = LocalZippoColors.current
    HorizontalDivider(
        thickness = 0.5.dp,
        color = zippoColors.subtleDivider,
        modifier = Modifier.padding(start = 52.dp)
    )
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    trailingText: String? = null,
    trailingColor: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!trailingText.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = trailingColor
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun DialogSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
