package com.example.appiconchanger.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.appiconchanger.icon.AppIcon
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.MonthDay

/** Dosya başına TEK DataStore örneği olmalı: property delegate bunu garanti eder. */
val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class DataStoreUserPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) : UserPreferencesRepository {

    override val preferences: Flow<UserPreferences> = dataStore.data
        .catch { error ->
            // Okuma hatasında uygulamayı çökertme, varsayılanlarla devam et.
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { it.toUserPreferences() }
        .distinctUntilChanged()

    override suspend fun setBirthday(birthday: MonthDay) {
        dataStore.edit {
            it[Keys.BirthdayMonth] = birthday.monthValue
            it[Keys.BirthdayDay] = birthday.dayOfMonth
        }
    }

    override suspend fun setSelectedIcon(icon: AppIcon) {
        dataStore.edit { it[Keys.SelectedIcon] = icon.key }
    }

    override suspend fun setBirthdayPromptShown(year: Int) {
        dataStore.edit { it[Keys.LastBirthdayPromptYear] = year }
    }

    private fun Preferences.toUserPreferences() = UserPreferences(
        birthday = readBirthday(),
        selectedIcon = AppIcon.fromKey(this[Keys.SelectedIcon]),
        lastBirthdayPromptYear = this[Keys.LastBirthdayPromptYear],
    )

    private fun Preferences.readBirthday(): MonthDay? {
        val month = this[Keys.BirthdayMonth] ?: return null
        val day = this[Keys.BirthdayDay] ?: return null
        // Bozuk/elle değiştirilmiş veri uygulamayı çökertmesin.
        return runCatching { MonthDay.of(month, day) }.getOrNull()
    }

    private object Keys {
        val BirthdayMonth = intPreferencesKey("birthday_month")
        val BirthdayDay = intPreferencesKey("birthday_day")
        val SelectedIcon = stringPreferencesKey("selected_icon")
        val LastBirthdayPromptYear = intPreferencesKey("last_birthday_prompt_year")
    }
}
