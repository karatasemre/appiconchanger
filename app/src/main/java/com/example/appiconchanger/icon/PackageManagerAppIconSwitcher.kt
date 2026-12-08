package com.example.appiconchanger.icon

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.PackageManager.ComponentEnabledSetting
import android.os.Build

/**
 * `<activity-alias>` bileşenlerini açıp kapatarak launcher ikonunu değiştirir.
 * Android'de uygulama ikonunu runtime'da değiştirmenin tek resmi yolu budur.
 */
class PackageManagerAppIconSwitcher(context: Context) : AppIconSwitcher {

    private val packageName = context.packageName
    private val packageManager = context.packageManager

    override fun currentIcon(): AppIcon =
        AppIcon.entries.firstOrNull { isEnabled(it) } ?: AppIcon.ManifestDefault

    override fun switchTo(icon: AppIcon) {
        // Sadece durumu gerçekten değişecek alias'lara dokun: gereksiz PACKAGE_CHANGED yayınları
        // launcher'ı boş yere yeniler. Ayrıca yarıda kalmış eski bir geçişi (iki alias açık) de onarır.
        val changes = AppIcon.entries
            .filter { candidate -> isEnabled(candidate) != (candidate == icon) }
            // Önce açılacak olan: hiçbir anda launcher'da ikonsuz kalmamak için.
            .sortedByDescending { it == icon }

        if (changes.isEmpty()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+: tüm değişiklikler tek ve atomik bir çağrıda.
            packageManager.setComponentEnabledSettings(
                changes.map { ComponentEnabledSetting(it.componentName(), stateFor(it, icon), FLAGS) },
            )
        } else {
            changes.forEach {
                packageManager.setComponentEnabledSetting(it.componentName(), stateFor(it, icon), FLAGS)
            }
        }
    }

    private fun isEnabled(icon: AppIcon): Boolean =
        when (packageManager.getComponentEnabledSetting(icon.componentName())) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            // Hiç dokunulmamış alias, manifest'teki android:enabled değerini kullanır.
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> icon == AppIcon.ManifestDefault
            else -> false
        }

    private fun stateFor(candidate: AppIcon, target: AppIcon): Int =
        if (candidate == target) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }

    private fun AppIcon.componentName() = ComponentName(packageName, aliasClassName)

    private companion object {
        /** Bu flag olmadan sistem uygulama process'ini anında öldürür. */
        const val FLAGS = PackageManager.DONT_KILL_APP
    }
}
