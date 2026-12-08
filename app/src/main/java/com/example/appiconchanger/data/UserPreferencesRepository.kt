package com.example.appiconchanger.data

import com.example.appiconchanger.icon.AppIcon
import kotlinx.coroutines.flow.Flow
import java.time.MonthDay

/**
 * Kullanıcının kalıcı tercihleri.
 *
 * @property birthday Sadece gün/ay: doğum yılına ihtiyacımız yok, toplamıyoruz.
 * @property selectedIcon Kullanıcının seçtiği ikon. Launcher'a uygulanmış olması şart değil;
 *   uygulanmış olanın kaynağı [com.example.appiconchanger.icon.AppIconSwitcher.currentIcon].
 * @property lastBirthdayPromptYear Doğum günü sorusunun en son gösterildiği yıl.
 */
data class UserPreferences(
    val birthday: MonthDay? = null,
    val selectedIcon: AppIcon = AppIcon.ManifestDefault,
    val lastBirthdayPromptYear: Int? = null,
)

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun setBirthday(birthday: MonthDay)

    suspend fun setSelectedIcon(icon: AppIcon)

    suspend fun setBirthdayPromptShown(year: Int)
}
