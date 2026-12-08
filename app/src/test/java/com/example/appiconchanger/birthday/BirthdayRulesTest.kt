package com.example.appiconchanger.birthday

import com.example.appiconchanger.icon.AppIcon
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.MonthDay

class BirthdayRulesTest {

    private val birthday = MonthDay.of(12, 8)
    private val birthdayThisYear = LocalDate.of(2026, 12, 8)

    @Test
    fun `isBirthday matches day and month regardless of year`() {
        assertTrue(BirthdayRules.isBirthday(birthday, birthdayThisYear))
        assertTrue(BirthdayRules.isBirthday(birthday, LocalDate.of(2031, 12, 8)))
        assertFalse(BirthdayRules.isBirthday(birthday, LocalDate.of(2026, 12, 9)))
        assertFalse(BirthdayRules.isBirthday(birthday, LocalDate.of(2026, 11, 8)))
    }

    @Test
    fun `leap day birthday is celebrated on Feb 28 in non-leap years`() {
        val leapDay = MonthDay.of(2, 29)
        assertTrue(BirthdayRules.isBirthday(leapDay, LocalDate.of(2027, 2, 28)))
        assertFalse(BirthdayRules.isBirthday(leapDay, LocalDate.of(2027, 3, 1)))
    }

    @Test
    fun `leap day birthday is celebrated on Feb 29 in leap years`() {
        val leapDay = MonthDay.of(2, 29)
        assertTrue(BirthdayRules.isBirthday(leapDay, LocalDate.of(2028, 2, 29)))
        assertFalse(BirthdayRules.isBirthday(leapDay, LocalDate.of(2028, 2, 28)))
    }

    @Test
    fun `prompt is shown on birthday when not yet asked this year`() {
        assertTrue(prompt(lastPromptYear = null))
        assertTrue(prompt(lastPromptYear = 2025))
    }

    @Test
    fun `prompt is shown at most once per year`() {
        assertFalse(prompt(lastPromptYear = 2026))
    }

    @Test
    fun `prompt is not shown when birthday icon is already selected`() {
        assertFalse(prompt(selectedIcon = AppIcon.Birthday))
    }

    @Test
    fun `prompt is not shown on other days or without a birthday`() {
        assertFalse(prompt(today = LocalDate.of(2026, 12, 9)))
        assertFalse(prompt(birthday = null))
    }

    @Test
    fun `birthday icon reverts once the birthday is over`() {
        assertTrue(BirthdayRules.shouldRevertToDefault(birthday, LocalDate.of(2026, 12, 9), AppIcon.Birthday))
        assertTrue(BirthdayRules.shouldRevertToDefault(null, birthdayThisYear, AppIcon.Birthday))
    }

    @Test
    fun `birthday icon is kept on the birthday and default icon is never reverted`() {
        assertFalse(BirthdayRules.shouldRevertToDefault(birthday, birthdayThisYear, AppIcon.Birthday))
        assertFalse(BirthdayRules.shouldRevertToDefault(birthday, LocalDate.of(2026, 12, 9), AppIcon.Default))
    }

    private fun prompt(
        birthday: MonthDay? = this.birthday,
        today: LocalDate = birthdayThisYear,
        lastPromptYear: Int? = null,
        selectedIcon: AppIcon = AppIcon.Default,
    ) = BirthdayRules.shouldShowPrompt(birthday, today, lastPromptYear, selectedIcon)
}
