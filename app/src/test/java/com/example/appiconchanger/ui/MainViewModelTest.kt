package com.example.appiconchanger.ui

import com.example.appiconchanger.data.UserPreferences
import com.example.appiconchanger.fakes.FakeAppIconSwitcher
import com.example.appiconchanger.fakes.FakeUserPreferencesRepository
import com.example.appiconchanger.fakes.MainDispatcherRule
import com.example.appiconchanger.fakes.clockAt
import com.example.appiconchanger.icon.AppIcon
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.MonthDay

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val birthday = MonthDay.of(12, 8)
    private val birthdayDate = LocalDate.of(2026, 12, 8)
    private val otherDay = LocalDate.of(2026, 6, 1)

    private val preferences = FakeUserPreferencesRepository(UserPreferences(birthday = birthday))
    private val switcher = FakeAppIconSwitcher(AppIcon.Default)

    private fun TestScope.createViewModel(today: LocalDate): MainViewModel {
        val viewModel = MainViewModel(preferences, switcher, clockAt(today))
        // WhileSubscribed: state'in hesaplanması için bir abone gerekir.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    @Test
    fun `birthday prompt is shown when the app is opened on the birthday`() = runTest {
        val state = createViewModel(birthdayDate).uiState.value

        assertTrue(state.isBirthdayToday)
        assertTrue(state.showBirthdayPrompt)
    }

    @Test
    fun `no prompt and birthday icon locked on other days`() = runTest {
        val viewModel = createViewModel(otherDay)

        assertFalse(viewModel.uiState.value.showBirthdayPrompt)

        viewModel.onIconSelected(AppIcon.Birthday)
        assertEquals(AppIcon.Default, preferences.preferences.value.selectedIcon)
    }

    @Test
    fun `accepting the prompt selects birthday icon and waits for background to apply it`() = runTest {
        val viewModel = createViewModel(birthdayDate)

        viewModel.onBirthdayIconAccepted()

        val state = viewModel.uiState.value
        assertFalse(state.showBirthdayPrompt)
        assertEquals(AppIcon.Birthday, state.selectedIcon)
        assertEquals(AppIcon.Default, state.appliedIcon)
        assertTrue(state.isIconChangePending)
        assertEquals(0, switcher.switchCount) // ViewModel launcher'a asla doğrudan dokunmaz
    }

    @Test
    fun `dismissing the prompt keeps the icon and does not ask again this year`() = runTest {
        val viewModel = createViewModel(birthdayDate)

        viewModel.onBirthdayPromptDismissed()

        assertFalse(viewModel.uiState.value.showBirthdayPrompt)
        assertEquals(AppIcon.Default, viewModel.uiState.value.selectedIcon)
        assertEquals(2026, preferences.preferences.value.lastBirthdayPromptYear)
    }

    @Test
    fun `setting the birthday to today shows the prompt immediately`() = runTest {
        val preferences = FakeUserPreferencesRepository()
        val viewModel = MainViewModel(preferences, switcher, clockAt(birthdayDate))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        assertFalse(viewModel.uiState.value.showBirthdayPrompt)

        viewModel.onBirthdaySelected(birthday)

        assertTrue(viewModel.uiState.value.showBirthdayPrompt)
    }

    @Test
    fun `refresh picks up the icon applied while the app was in background`() = runTest {
        val viewModel = createViewModel(birthdayDate)
        viewModel.onBirthdayIconAccepted()

        switcher.switchTo(AppIcon.Birthday) // AppIconSynchronizer arka planda uyguladı
        viewModel.refresh()

        assertEquals(AppIcon.Birthday, viewModel.uiState.value.appliedIcon)
        assertFalse(viewModel.uiState.value.isIconChangePending)
    }
}
