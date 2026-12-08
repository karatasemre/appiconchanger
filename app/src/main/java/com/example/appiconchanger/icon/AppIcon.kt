package com.example.appiconchanger.icon

/**
 * Uygulamanın sahip olduğu launcher ikonları.
 *
 * Her değer AndroidManifest.xml'deki bir `<activity-alias>`'a karşılık gelir.
 * Yeni ikon eklemek = manifest'e alias + buraya bir değer + `ui/AppIconPreview.kt`'de görsel eşleme.
 *
 * @property key DataStore'da saklanan sabit anahtar. Enum adı değişse bile kayıtlı tercih bozulmaz.
 * @property aliasClassName Manifest'teki alias'ın tam sınıf adı (namespace + android:name).
 */
enum class AppIcon(
    val key: String,
    val aliasClassName: String,
) {
    Default(
        key = "default",
        aliasClassName = "com.example.appiconchanger.DefaultIconAlias",
    ),
    Birthday(
        key = "birthday",
        aliasClassName = "com.example.appiconchanger.BirthdayIconAlias",
    );

    companion object {
        /** Manifest'te `android:enabled="true"` olan tek alias. */
        val ManifestDefault: AppIcon = Default

        fun fromKey(key: String?): AppIcon = entries.firstOrNull { it.key == key } ?: ManifestDefault
    }
}
