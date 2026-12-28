package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.matching.PantryQuickAdd
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cuisineDataStore: DataStore<Preferences> by preferencesDataStore(name = "cuisine_prefs")

class UserPrefsRepository(private val context: Context) {
    private object Keys {
        val NAME = stringPreferencesKey("user_name")
        val EMAIL = stringPreferencesKey("user_email")
        val BIO = stringPreferencesKey("user_bio")
        val SKILL_LEVEL = stringPreferencesKey("skill_level")
        val DIETARY = stringSetPreferencesKey("dietary_prefs")
        val CUISINES = stringSetPreferencesKey("favorite_cuisines")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val XP = intPreferencesKey("xp")
        val COOKED_COUNT = intPreferencesKey("cooked_count")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val SIGNED_IN = booleanPreferencesKey("signed_in")
        val CUSTOM_PANTRY = stringSetPreferencesKey("custom_pantry_ingredients")
    }

    val customPantryIngredients: Flow<Set<String>> = context.cuisineDataStore.data.map { prefs ->
        prefs[Keys.CUSTOM_PANTRY] ?: emptySet()
    }

    val userProfile: Flow<UserProfile> = context.cuisineDataStore.data.map { prefs ->
        UserProfile(
            name = prefs[Keys.NAME] ?: "",
            email = prefs[Keys.EMAIL] ?: "",
            bio = prefs[Keys.BIO] ?: "",
            skillLevel = prefs[Keys.SKILL_LEVEL] ?: "",
            dietaryPreferences = prefs[Keys.DIETARY] ?: emptySet(),
            favoriteCuisines = prefs[Keys.CUISINES] ?: emptySet(),
            streakDays = prefs[Keys.STREAK_DAYS] ?: 0,
            xp = prefs[Keys.XP] ?: 0,
            xpTarget = 0,
            cookedCount = prefs[Keys.COOKED_COUNT] ?: 0,
            followersLabel = "",
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            isSignedIn = false
        )
    }

    suspend fun updateSkillLevel(level: String) {
        context.cuisineDataStore.edit { it[Keys.SKILL_LEVEL] = level }
    }

    suspend fun updateDietaryPreferences(tags: Set<String>) {
        context.cuisineDataStore.edit { it[Keys.DIETARY] = tags }
    }

    suspend fun updateFavoriteCuisines(cuisines: Set<String>) {
        context.cuisineDataStore.edit { it[Keys.CUISINES] = cuisines }
    }

    suspend fun updateProfile(name: String, bio: String) {
        context.cuisineDataStore.edit {
            it[Keys.NAME] = name.trim()
            it[Keys.BIO] = bio.trim()
        }
    }

    suspend fun completeOnboardingGuest() {
        context.cuisineDataStore.edit {
            it[Keys.ONBOARDING_DONE] = true
            it[Keys.SIGNED_IN] = false
        }
    }

    suspend fun resetOnboarding() {
        context.cuisineDataStore.edit {
            it[Keys.ONBOARDING_DONE] = false
        }
    }

    suspend fun incrementCookedCount() {
        context.cuisineDataStore.edit { prefs ->
            prefs[Keys.COOKED_COUNT] = (prefs[Keys.COOKED_COUNT] ?: 0) + 1
        }
    }

    suspend fun addCustomPantryIngredients(items: Collection<String>) {
        if (items.isEmpty()) return
        context.cuisineDataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_PANTRY] ?: emptySet()
            val updated = PantryQuickAdd.recordAddedCustomIngredients(current, items)
            if (updated != current) {
                prefs[Keys.CUSTOM_PANTRY] = updated
            }
        }
    }
}
