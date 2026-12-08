package com.example.appiconchanger.icon

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.appiconchanger.birthday.BirthdayRules
import com.example.appiconchanger.data.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Clock
import java.time.LocalDate

/**
 * Kullanıcının seçtiği ikonu launcher'a güvenli bir anda uygular.
 *
 * Neden hemen değil de arka planda?
 * Activity, kullanıcının açtığı alias üzerinden çalışır. O alias devre dışı bırakıldığı anda
 * sistem activity'yi kapatır; kullanıcı gözünün önünde uygulamanın kapandığını görür.
 * Bu yüzden:
 *  - seçim anında yalnızca tercih kaydedilir (DataStore),
 *  - uygulama arka plana geçince ([onStop]) launcher'a uygulanır.
 *
 * Tercih kalıcı olduğu için process ölse / cihaz yeniden başlasa / yedekten geri yüklense bile
 * bir sonraki arka plana geçişte durum kendiliğinden düzelir (reconcile).
 *
 * `ProcessLifecycleOwner`'a bağlanır: activity bazında değil, uygulamanın tamamı için tek sefer
 * tetiklenir ve ekran döndürme gibi config değişikliklerinde yanlış alarm vermez.
 */
class AppIconSynchronizer(
    private val preferencesRepository: UserPreferencesRepository,
    private val iconSwitcher: AppIconSwitcher,
    private val clock: Clock,
    private val scope: CoroutineScope,
) : DefaultLifecycleObserver {

    private val mutex = Mutex()

    override fun onStart(owner: LifecycleOwner) {
        scope.launch { onAppForegrounded() }
    }

    override fun onStop(owner: LifecycleOwner) {
        scope.launch { onAppBackgrounded() }
    }

    /** Doğum günü geçtiyse seçimi klasik ikona geri al (asıl değişim arka plana geçince olur). */
    suspend fun onAppForegrounded() = mutex.withLock {
        val prefs = preferencesRepository.preferences.first()
        val today = LocalDate.now(clock)
        if (BirthdayRules.shouldRevertToDefault(prefs.birthday, today, prefs.selectedIcon)) {
            preferencesRepository.setSelectedIcon(AppIcon.ManifestDefault)
        }
    }

    /** Seçili ikonu launcher'a uygula. [AppIconSwitcher.switchTo] idempotent olduğu için her seferinde güvenli. */
    suspend fun onAppBackgrounded() = mutex.withLock {
        val selected = preferencesRepository.preferences.first().selectedIcon
        iconSwitcher.switchTo(selected)
    }
}
