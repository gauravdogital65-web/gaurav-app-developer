package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.UserIntent
import com.example.data.model.UserProfileState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "milap_prefs")

class SessionPreferences(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val AUTH_METHOD = stringPreferencesKey("auth_method")
        val CONTACT_LABEL = stringPreferencesKey("contact_label")
        val NAME = stringPreferencesKey("user_name")
        val AGE = intPreferencesKey("user_age")
        val GENDER = stringPreferencesKey("user_gender")
        val CITY = stringPreferencesKey("user_city")
        val BIO = stringPreferencesKey("user_bio")
        val INTERESTS = stringSetPreferencesKey("user_interests")
        val INTENT = stringPreferencesKey("user_intent")
        val PHOTO_URIS = stringPreferencesKey("user_photo_uris_joined")
        val IS_VERIFIED = booleanPreferencesKey("is_verified")
        val HIDE_PROFILE = booleanPreferencesKey("hide_profile")
        val HIDE_ONLINE = booleanPreferencesKey("hide_online")
        val SHOW_DISTANCE = booleanPreferencesKey("show_distance")
        val VERIFIED_ONLY_MSGS = booleanPreferencesKey("verified_only_msgs")
    }

    val userState: Flow<UserProfileState> = context.dataStore.data.map { prefs ->
        val intentRaw = prefs[Keys.INTENT] ?: UserIntent.BOTH.name
        val photoRaw = prefs[Keys.PHOTO_URIS].orEmpty()
        UserProfileState(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            authMethod = prefs[Keys.AUTH_METHOD].orEmpty(),
            contactLabel = prefs[Keys.CONTACT_LABEL].orEmpty(),
            name = prefs[Keys.NAME].orEmpty(),
            age = prefs[Keys.AGE] ?: 24,
            gender = prefs[Keys.GENDER] ?: "Prefer not to say",
            city = prefs[Keys.CITY] ?: "Mumbai",
            bio = prefs[Keys.BIO].orEmpty(),
            interests = prefs[Keys.INTERESTS] ?: setOf("Coffee", "Music", "Travel"),
            intent = UserIntent.entries.firstOrNull { it.name == intentRaw } ?: UserIntent.BOTH,
            photoUris = photoRaw.split("||").filter { it.isNotBlank() },
            isVerified = prefs[Keys.IS_VERIFIED] ?: false,
            hideProfile = prefs[Keys.HIDE_PROFILE] ?: false,
            hideOnlineStatus = prefs[Keys.HIDE_ONLINE] ?: false,
            showDistance = prefs[Keys.SHOW_DISTANCE] ?: true,
            verifiedOnlyMessages = prefs[Keys.VERIFIED_ONLY_MSGS] ?: false,
        )
    }

    suspend fun saveLogin(method: String, contactLabel: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.AUTH_METHOD] = method
            prefs[Keys.CONTACT_LABEL] = contactLabel
        }
    }

    suspend fun saveProfile(
        name: String,
        age: Int,
        gender: String,
        city: String,
        bio: String,
        interests: Set<String>,
        intent: UserIntent,
        photoUris: List<String>,
        markOnboardingComplete: Boolean = false,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NAME] = name
            prefs[Keys.AGE] = age
            prefs[Keys.GENDER] = gender
            prefs[Keys.CITY] = city
            prefs[Keys.BIO] = bio
            prefs[Keys.INTERESTS] = interests
            prefs[Keys.INTENT] = intent.name
            prefs[Keys.PHOTO_URIS] = photoUris.joinToString("||")
            if (markOnboardingComplete) {
                prefs[Keys.ONBOARDING_DONE] = true
            }
        }
    }

    suspend fun setVerified(verified: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_VERIFIED] = verified
        }
    }

    suspend fun updatePrivacy(
        hideProfile: Boolean? = null,
        hideOnlineStatus: Boolean? = null,
        showDistance: Boolean? = null,
        verifiedOnlyMessages: Boolean? = null,
    ) {
        context.dataStore.edit { prefs ->
            hideProfile?.let { prefs[Keys.HIDE_PROFILE] = it }
            hideOnlineStatus?.let { prefs[Keys.HIDE_ONLINE] = it }
            showDistance?.let { prefs[Keys.SHOW_DISTANCE] = it }
            verifiedOnlyMessages?.let { prefs[Keys.VERIFIED_ONLY_MSGS] = it }
        }
    }

    suspend fun updateIntent(intent: UserIntent) {
        context.dataStore.edit { prefs ->
            prefs[Keys.INTENT] = intent.name
        }
    }

    suspend fun signOut() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
            prefs[Keys.ONBOARDING_DONE] = false
        }
    }
}
