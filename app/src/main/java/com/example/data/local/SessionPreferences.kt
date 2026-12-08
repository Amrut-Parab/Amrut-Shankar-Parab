package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.goaDataStore: DataStore<Preferences> by preferencesDataStore(name = "goa_services_prefs")

class SessionPreferences(private val context: Context) {

  private val loggedInUserKey = stringPreferencesKey("logged_in_user_id")
  private val languageKey = stringPreferencesKey("preferred_language")

  val loggedInUserIdFlow: Flow<String?> = context.goaDataStore.data.map { prefs ->
    prefs[loggedInUserKey]?.takeIf { it.isNotBlank() }
  }

  val languageFlow: Flow<String> = context.goaDataStore.data.map { prefs ->
    prefs[languageKey] ?: "en"
  }

  suspend fun setLoggedInUserId(userId: String?) {
    context.goaDataStore.edit { prefs ->
      if (userId.isNullOrBlank()) {
        prefs.remove(loggedInUserKey)
      } else {
        prefs[loggedInUserKey] = userId
      }
    }
  }

  suspend fun setLanguage(code: String) {
    context.goaDataStore.edit { prefs ->
      prefs[languageKey] = code
    }
  }
}
