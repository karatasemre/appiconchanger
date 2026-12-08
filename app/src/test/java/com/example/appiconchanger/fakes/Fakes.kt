package com.example.appiconchanger.fakes

import com.example.appiconchanger.data.UserPreferences
import com.example.appiconchanger.data.UserPreferencesRepository
import com.example.appiconchanger.icon.AppIcon
import com.example.appiconchanger.icon.AppIconSwitcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.time.Clock
import java.time.LocalDate
import java.time.MonthDay
import java.time.ZoneOffset

class FakeUserPreferencesRepository(initial: UserPreferences = UserPreferences()) : UserPreferencesRepository {
    private val state = MutableStateFlow(initial)
    override val preferences: StateFlow<UserPreferences> = state

    override suspend fun setBirthday(birthday: MonthDay) = state.update { it.copy(birthday = birthday) }

    override suspend fun setSelectedIcon(icon: AppIcon) = state.update { it.copy(selectedIcon = icon) }

    override suspend fun setBirthdayPromptShown(year: Int) = state.update { it.copy(lastBirthdayPromptYear = year) }
}

class FakeAppIconSwitcher(var applied: AppIcon = AppIcon.ManifestDefault) : AppIconSwitcher {
    var switchCount = 0
        private set

    override fun currentIcon(): AppIcon = applied

    override fun switchTo(icon: AppIcon) {
        if (icon == applied) return
        applied = icon
        switchCount++
    }
}

fun clockAt(date: LocalDate): Clock = Clock.fixed(date.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC)

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)

    override fun finished(description: Description) = Dispatchers.resetMain()
}
