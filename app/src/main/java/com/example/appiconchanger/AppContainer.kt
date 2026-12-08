package com.example.appiconchanger

import android.content.Context
import com.example.appiconchanger.data.DataStoreUserPreferencesRepository
import com.example.appiconchanger.data.UserPreferencesRepository
import com.example.appiconchanger.data.userPreferencesDataStore
import com.example.appiconchanger.icon.AppIconSwitcher
import com.example.appiconchanger.icon.AppIconSynchronizer
import com.example.appiconchanger.icon.PackageManagerAppIconSwitcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.time.Clock

/**
 * Manuel dependency injection. Bu boyuttaki bir örnek için yeterli;
 * proje büyürse aynı yapı birebir Hilt modüllerine taşınabilir.
 */
class AppContainer(context: Context) {

    /** Uygulama ömrü boyunca yaşayan scope: ekran kapansa bile ikon uygulaması yarıda kalmasın. */
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val clock: Clock = Clock.systemDefaultZone()

    val userPreferencesRepository: UserPreferencesRepository =
        DataStoreUserPreferencesRepository(context.userPreferencesDataStore)

    val appIconSwitcher: AppIconSwitcher = PackageManagerAppIconSwitcher(context)

    val appIconSynchronizer = AppIconSynchronizer(
        preferencesRepository = userPreferencesRepository,
        iconSwitcher = appIconSwitcher,
        clock = clock,
        scope = applicationScope,
    )
}
