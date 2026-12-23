package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.portfolioDataStore by preferencesDataStore(name = "portfolio_preferences")

data class PortfolioOverrides(
    val brandWord: String? = null,
    val fullName: String? = null,
    val role: String? = null,
    val location: String? = null,
    val availability: String? = null,
    val email: String? = null,
    val githubHandle: String? = null,
    val bio: String? = null,
    val accentPreset: AccentPreset? = null,
)

class PortfolioPreferencesRepository(private val context: Context) {

    private object Keys {
        val BRAND_WORD = stringPreferencesKey("brand_word")
        val FULL_NAME = stringPreferencesKey("full_name")
        val ROLE = stringPreferencesKey("role")
        val LOCATION = stringPreferencesKey("location")
        val AVAILABILITY = stringPreferencesKey("availability")
        val EMAIL = stringPreferencesKey("email")
        val GITHUB_HANDLE = stringPreferencesKey("github_handle")
        val BIO = stringPreferencesKey("bio")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
    }

    val overridesFlow: Flow<PortfolioOverrides> = context.portfolioDataStore.data.map { prefs ->
        val presetName = prefs[Keys.ACCENT_PRESET]
        val preset = AccentPreset.entries.firstOrNull { it.name == presetName }
        PortfolioOverrides(
            brandWord = prefs[Keys.BRAND_WORD],
            fullName = prefs[Keys.FULL_NAME],
            role = prefs[Keys.ROLE],
            location = prefs[Keys.LOCATION],
            availability = prefs[Keys.AVAILABILITY],
            email = prefs[Keys.EMAIL],
            githubHandle = prefs[Keys.GITHUB_HANDLE],
            bio = prefs[Keys.BIO],
            accentPreset = preset,
        )
    }

    suspend fun saveOverrides(overrides: PortfolioOverrides) {
        context.portfolioDataStore.edit { prefs ->
            overrides.brandWord?.let { prefs[Keys.BRAND_WORD] = it.trim() }
            overrides.fullName?.let { prefs[Keys.FULL_NAME] = it.trim() }
            overrides.role?.let { prefs[Keys.ROLE] = it.trim() }
            overrides.location?.let { prefs[Keys.LOCATION] = it.trim() }
            overrides.availability?.let { prefs[Keys.AVAILABILITY] = it.trim() }
            overrides.email?.let { prefs[Keys.EMAIL] = it.trim() }
            overrides.githubHandle?.let { prefs[Keys.GITHUB_HANDLE] = it.trim() }
            overrides.bio?.let { prefs[Keys.BIO] = it.trim() }
            overrides.accentPreset?.let { prefs[Keys.ACCENT_PRESET] = it.name }
        }
    }

    suspend fun clearOverrides() {
        context.portfolioDataStore.edit { it.clear() }
    }
}
