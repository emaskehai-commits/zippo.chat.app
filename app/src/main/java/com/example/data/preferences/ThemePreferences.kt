package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "zippo_prefs")

data class ZippoSettingsState(
    val isPrivateAccount: Boolean = false,
    val showActivityStatus: Boolean = true,
    val allowCommentsFromEveryone: Boolean = true,
    val allowTagsAndMentions: Boolean = true,
    val highQualityUploads: Boolean = true,
    val pushLikesEnabled: Boolean = true,
    val pushCommentsEnabled: Boolean = true,
    val pushDmEnabled: Boolean = true,
    val securityAlertsEnabled: Boolean = true
)

class ThemePreferences(private val context: Context) {
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val privateAccountKey = booleanPreferencesKey("settings_private_account")
    private val activityStatusKey = booleanPreferencesKey("settings_activity_status")
    private val commentsEveryoneKey = booleanPreferencesKey("settings_comments_everyone")
    private val tagsMentionsKey = booleanPreferencesKey("settings_tags_mentions")
    private val highQualityUploadsKey = booleanPreferencesKey("settings_hq_uploads")
    private val pushLikesKey = booleanPreferencesKey("settings_push_likes")
    private val pushCommentsKey = booleanPreferencesKey("settings_push_comments")
    private val pushDmKey = booleanPreferencesKey("settings_push_dm")
    private val securityAlertsKey = booleanPreferencesKey("settings_security_alerts")

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[themeModeKey] ?: ThemeMode.DARK.name
        runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.DARK)
    }

    val settingsState: Flow<ZippoSettingsState> = context.dataStore.data.map { prefs ->
        ZippoSettingsState(
            isPrivateAccount = prefs[privateAccountKey] ?: false,
            showActivityStatus = prefs[activityStatusKey] ?: true,
            allowCommentsFromEveryone = prefs[commentsEveryoneKey] ?: true,
            allowTagsAndMentions = prefs[tagsMentionsKey] ?: true,
            highQualityUploads = prefs[highQualityUploadsKey] ?: true,
            pushLikesEnabled = prefs[pushLikesKey] ?: true,
            pushCommentsEnabled = prefs[pushCommentsKey] ?: true,
            pushDmEnabled = prefs[pushDmKey] ?: true,
            securityAlertsEnabled = prefs[securityAlertsKey] ?: true
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[themeModeKey] = mode.name
        }
    }

    suspend fun setPrivateAccount(enabled: Boolean) {
        context.dataStore.edit { it[privateAccountKey] = enabled }
    }

    suspend fun setShowActivityStatus(enabled: Boolean) {
        context.dataStore.edit { it[activityStatusKey] = enabled }
    }

    suspend fun setAllowCommentsFromEveryone(enabled: Boolean) {
        context.dataStore.edit { it[commentsEveryoneKey] = enabled }
    }

    suspend fun setAllowTagsAndMentions(enabled: Boolean) {
        context.dataStore.edit { it[tagsMentionsKey] = enabled }
    }

    suspend fun setHighQualityUploads(enabled: Boolean) {
        context.dataStore.edit { it[highQualityUploadsKey] = enabled }
    }

    suspend fun setPushLikesEnabled(enabled: Boolean) {
        context.dataStore.edit { it[pushLikesKey] = enabled }
    }

    suspend fun setPushCommentsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[pushCommentsKey] = enabled }
    }

    suspend fun setPushDmEnabled(enabled: Boolean) {
        context.dataStore.edit { it[pushDmKey] = enabled }
    }

    suspend fun setSecurityAlertsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[securityAlertsKey] = enabled }
    }
}
