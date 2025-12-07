package github.antaif.urfupractices.profile.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import github.antaif.urfupractices.profile.domain.model.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(name = "profile_prefs")

class ProfileRepository(context: Context) {
    private val dataStore = context.profileDataStore

    private object Keys {
        val FULL_NAME = stringPreferencesKey("full_name")
        val POSITION = stringPreferencesKey("position")
        val AVATAR_URI = stringPreferencesKey("avatar_uri")
        val RESUME_URL = stringPreferencesKey("resume_url")
    }

    val profile: Flow<Profile> = dataStore.data.map { preferences ->
        Profile(
            fullName = preferences[Keys.FULL_NAME] ?: "",
            position = preferences[Keys.POSITION] ?: "",
            avatarUri = preferences[Keys.AVATAR_URI],
            resumeUrl = preferences[Keys.RESUME_URL] ?: ""
        )
    }

    suspend fun saveProfile(profile: Profile) {
        dataStore.edit { preferences ->
            preferences[Keys.FULL_NAME] = profile.fullName
            preferences[Keys.POSITION] = profile.position
            profile.avatarUri?.let {
                preferences[Keys.AVATAR_URI] = it
            } ?: run {
                preferences.remove(Keys.AVATAR_URI)
            }
            preferences[Keys.RESUME_URL] = profile.resumeUrl
        }
    }
}

