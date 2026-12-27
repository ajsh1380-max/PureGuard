package com.pureguard.blocker.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pureguard.blocker.domain.model.AppTheme
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.appDataStore by preferencesDataStore(name = "pureguard_preferences")

@Singleton
class AppPreferences @Inject constructor(@ApplicationContext private val context: Context) {
    val selectedTheme: Flow<AppTheme> = context.appDataStore.data.map { AppTheme.fromId(it[KEY_THEME]) }
    val onboardingCompleted: Flow<Boolean> = context.appDataStore.data.map { it[KEY_ONBOARDING] ?: false }

    suspend fun setTheme(theme: AppTheme) { context.appDataStore.edit { it[KEY_THEME] = theme.id } }
    suspend fun setOnboardingCompleted(done: Boolean) { context.appDataStore.edit { it[KEY_ONBOARDING] = done } }

    companion object {
        private val KEY_THEME = stringPreferencesKey("selected_theme")
        private val KEY_ONBOARDING = booleanPreferencesKey("onboarding_done")
    }
}
