package com.example.appiconchanger.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.appiconchanger.AppIconChangerApp
import com.example.appiconchanger.birthday.BirthdayRules
import com.example.appiconchanger.data.UserPreferences
import com.example.appiconchanger.data.UserPreferencesRepository
import com.example.appiconchanger.icon.AppIcon
import com.example.appiconchanger.icon.AppIconSwitcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.MonthDay

data class MainUiState(
    val isLoading: Boolean = true,
    val birthday: MonthDay? = null,
    /** Launcher'da şu an görünen ikon. */
    val appliedIcon: AppIcon = AppIcon.ManifestDefault,
    /** Kullanıcının seçtiği ikon (uygulama arka plana geçince launcher'a uygulanır). */
    val selectedIcon: AppIcon = AppIcon.ManifestDefault,
    val isBirthdayToday: Boolean = false,
    val showBirthdayPrompt: Boolean = false,
) {
    val isIconChangePending: Boolean get() = selectedIcon != appliedIcon
}

class MainViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val iconSwitcher: AppIconSwitcher,
    private val clock: Clock,
) : ViewModel() {

    // Uygulama gece yarısını geçerek açık kalabilir; ekran her ön plana geldiğinde [refresh] güncellenir.
    private val today = MutableStateFlow(LocalDate.now(clock))
    private val appliedIcon = MutableStateFlow(iconSwitcher.currentIcon())

    val uiState: StateFlow<MainUiState> =
        combine(preferencesRepository.preferences, appliedIcon, today, ::toUiState)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = MainUiState(),
            )

    /** Ekran her ON_RESUME olduğunda çağrılır. */
    fun refresh() {
        today.value = LocalDate.now(clock)
        appliedIcon.value = iconSwitcher.currentIcon()
    }

    fun onBirthdaySelected(birthday: MonthDay) {
        viewModelScope.launch { preferencesRepository.setBirthday(birthday) }
    }

    fun onIconSelected(icon: AppIcon) {
        viewModelScope.launch {
            // UI kartı zaten kilitli; yine de kural UI'a güvenmeden burada da korunuyor.
            val birthday = preferencesRepository.preferences.first().birthday
            val isBirthdayToday = birthday != null && BirthdayRules.isBirthday(birthday, today.value)
            if (icon == AppIcon.Birthday && !isBirthdayToday) return@launch

            preferencesRepository.setSelectedIcon(icon)
        }
    }

    fun onBirthdayIconAccepted() {
        viewModelScope.launch {
            preferencesRepository.setSelectedIcon(AppIcon.Birthday)
            preferencesRepository.setBirthdayPromptShown(today.value.year)
        }
    }

    fun onBirthdayPromptDismissed() {
        viewModelScope.launch { preferencesRepository.setBirthdayPromptShown(today.value.year) }
    }

    private fun toUiState(prefs: UserPreferences, applied: AppIcon, today: LocalDate) = MainUiState(
        isLoading = false,
        birthday = prefs.birthday,
        appliedIcon = applied,
        selectedIcon = prefs.selectedIcon,
        isBirthdayToday = prefs.birthday?.let { BirthdayRules.isBirthday(it, today) } ?: false,
        showBirthdayPrompt = BirthdayRules.shouldShowPrompt(
            birthday = prefs.birthday,
            today = today,
            lastPromptYear = prefs.lastBirthdayPromptYear,
            selectedIcon = prefs.selectedIcon,
        ),
    )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as AppIconChangerApp).container
                MainViewModel(
                    preferencesRepository = container.userPreferencesRepository,
                    iconSwitcher = container.appIconSwitcher,
                    clock = container.clock,
                )
            }
        }
    }
}
