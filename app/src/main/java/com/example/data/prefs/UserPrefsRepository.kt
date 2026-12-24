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
    }

    val userProfile: Flow<UserProfile> = context.cuisineDataStore.data.map { prefs ->
        UserProfile(
            name = prefs[Keys.NAME] ?: "Julian Thorne",
            email = prefs[Keys.EMAIL] ?: "julian@cuisine.app",
            bio = prefs[Keys.BIO] ?: "Home Chef & East African Food Enthusiast",
            skillLevel = prefs[Keys.SKILL_LEVEL] ?: "Home Cook",
            dietaryPreferences = prefs[Keys.DIETARY] ?: setOf("Halal", "Gluten-tolerant"),
            favoriteCuisines = prefs[Keys.CUISINES] ?: setOf("African", "Italian"),
            streakDays = prefs[Keys.STREAK_DAYS] ?: 7,
            xp = prefs[Keys.XP] ?: 620,
            xpTarget = 1000,
            cookedCount = prefs[Keys.COOKED_COUNT] ?: 124,
            followersLabel = "1.2k",
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            isSignedIn = prefs[Keys.SIGNED_IN] ?: false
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
            if (name.isNotBlank()) it[Keys.NAME] = name.trim()
            if (bio.isNotBlank()) it[Keys.BIO] = bio.trim()
        }
    }

    suspend fun completeSignIn(email: String, name: String? = null) {
        context.cuisineDataStore.edit {
            it[Keys.EMAIL] = email.ifBlank { "julian@cuisine.app" }
            if (!name.isNullOrBlank()) it[Keys.NAME] = name.trim()
            it[Keys.ONBOARDING_DONE] = true
            it[Keys.SIGNED_IN] = true
        }
    }

    suspend fun completeOnboardingGuest() {
        context.cuisineDataStore.edit {
            it[Keys.ONBOARDING_DONE] = true
            it[Keys.SIGNED_IN] = true
        }
    }

    suspend fun signOut() {
        context.cuisineDataStore.edit {
            it[Keys.SIGNED_IN] = false
        }
    }

    suspend fun awardCookedMealXp(xpGain: Int = 50) {
        context.cuisineDataStore.edit { prefs ->
            val currentXp = prefs[Keys.XP] ?: 620
            val currentCooked = prefs[Keys.COOKED_COUNT] ?: 124
            val nextXp = currentXp + xpGain
            prefs[Keys.XP] = if (nextXp >= 1000) nextXp - 1000 else nextXp
            prefs[Keys.COOKED_COUNT] = currentCooked + 1
            if (nextXp >= 1000) {
                prefs[Keys.STREAK_DAYS] = (prefs[Keys.STREAK_DAYS] ?: 7) + 1
            }
        }
    }
}
