package com.example.appiconchanger.birthday

import com.example.appiconchanger.icon.AppIcon
import java.time.LocalDate
import java.time.MonthDay

/**
 * Doğum günü akışının saf (Android'den bağımsız) iş kuralları.
 * Tarih her zaman dışarıdan verilir; böylece tamamı unit test ile doğrulanabilir.
 */
object BirthdayRules {

    /**
     * 29 Şubat doğumlular artık yıl olmayan yıllarda 28 Şubat'ta kutlar:
     * [MonthDay.atYear] bu düzeltmeyi kendisi yapar.
     */
    fun isBirthday(birthday: MonthDay, today: LocalDate): Boolean =
        birthday.atYear(today.year) == today

    /**
     * "Bugün doğum günün, ikonu değiştirmek ister misin?" sorusu gösterilsin mi?
     * - Doğum günü kayıtlı ve bugün olmalı,
     * - bu yıl daha önce sorulmamış olmalı (kullanıcıyı her açılışta rahatsız etmiyoruz),
     * - kullanıcı zaten doğum günü ikonunu seçmemiş olmalı.
     */
    fun shouldShowPrompt(
        birthday: MonthDay?,
        today: LocalDate,
        lastPromptYear: Int?,
        selectedIcon: AppIcon,
    ): Boolean =
        birthday != null &&
            isBirthday(birthday, today) &&
            lastPromptYear != today.year &&
            selectedIcon != AppIcon.Birthday

    /** Doğum günü ikonu yalnızca doğum gününde geçerli; gün bitince klasik ikona dönülür. */
    fun shouldRevertToDefault(
        birthday: MonthDay?,
        today: LocalDate,
        selectedIcon: AppIcon,
    ): Boolean =
        selectedIcon == AppIcon.Birthday &&
            (birthday == null || !isBirthday(birthday, today))
}
