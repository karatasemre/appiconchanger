package com.example.appiconchanger.icon

import com.example.appiconchanger.data.UserPreferences
import com.example.appiconchanger.fakes.FakeAppIconSwitcher
import com.example.appiconchanger.fakes.FakeUserPreferencesRepository
import com.example.appiconchanger.fakes.clockAt
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.MonthDay

class AppIconSynchronizerTest {

    private val birthday = MonthDay.of(12, 8)
    private val birthdayDate = LocalDate.of(2026, 12, 8)
    private val dayAfter = LocalDate.of(2026, 12, 9)

    private lateinit var preferences: FakeUserPreferencesRepository
    private lateinit var switcher: FakeAppIconSwitcher

    private fun TestScope.synchronizer(
        prefs: UserPreferences,
        applied: AppIcon,
        today: LocalDate,
    ): AppIconSynchronizer {
        preferences = FakeUserPreferencesRepository(prefs)
        switcher = FakeAppIconSwitcher(applied)
        return AppIconSynchronizer(preferences, switcher, clockAt(today), scope = this)
    }

    @Test
    fun `selected icon is applied when app goes to background`() = runTest {
        val sync = synchronizer(UserPreferences(birthday, AppIcon.Birthday), AppIcon.Default, birthdayDate)

        sync.onAppBackgrounded()

        assertEquals(AppIcon.Birthday, switcher.applied)
    }

    @Test
    fun `nothing is touched when selected icon is already applied`() = runTest {
        val sync = synchronizer(UserPreferences(birthday, AppIcon.Default), AppIcon.Default, birthdayDate)

        sync.onAppBackgrounded()

        assertEquals(0, switcher.switchCount)
    }

    @Test
    fun `birthday icon is reverted to default on first launch after birthday`() = runTest {
        val sync = synchronizer(UserPreferences(birthday, AppIcon.Birthday), AppIcon.Birthday, dayAfter)

        sync.onAppForegrounded()
        assertEquals(AppIcon.Default, preferences.preferences.value.selectedIcon)
        // Launcher'a dokunmak için uygulamanın arka plana geçmesini bekler.
        assertEquals(AppIcon.Birthday, switcher.applied)

        sync.onAppBackgrounded()
        assertEquals(AppIcon.Default, switcher.applied)
    }

    @Test
    fun `birthday icon is kept on the birthday`() = runTest {
        val sync = synchronizer(UserPreferences(birthday, AppIcon.Birthday), AppIcon.Birthday, birthdayDate)

        sync.onAppForegrounded()

        assertEquals(AppIcon.Birthday, preferences.preferences.value.selectedIcon)
    }
}
