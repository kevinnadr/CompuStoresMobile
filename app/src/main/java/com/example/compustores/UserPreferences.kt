package com.example.compustores

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_ROLE = stringPreferencesKey("user_role") // "admin" atau "user"
    }

    // Ambil Data User (Flow = Stream data realtime)
    val userFlow: Flow<UserModel> = context.dataStore.data
        .map { preferences ->
            UserModel(
                isLoggedIn = preferences[IS_LOGGED_IN] ?: false,
                email = preferences[USER_EMAIL] ?: "",
                role = preferences[USER_ROLE] ?: "user"
            )
        }

    // Simpan Data Login
    suspend fun saveSession(email: String, role: String) {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[USER_EMAIL] = email
            preferences[USER_ROLE] = role
        }
    }

    // Hapus Data (Logout)
    suspend fun logout() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}

data class UserModel(
    val isLoggedIn: Boolean,
    val email: String,
    val role: String
)