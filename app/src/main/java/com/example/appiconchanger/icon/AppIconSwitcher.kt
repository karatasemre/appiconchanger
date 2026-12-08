package com.example.appiconchanger.icon

/**
 * Launcher ikonunu okuyan/değiştiren soyutlama.
 * ViewModel ve senkronizasyon mantığı PackageManager'a değil bu arayüze bağlı → unit test edilebilir.
 */
interface AppIconSwitcher {

    /** Launcher'da şu an görünen ikon (gerçek kaynak: PackageManager'daki component durumu). */
    fun currentIcon(): AppIcon

    /**
     * [icon]'u etkinleştirir, diğer tüm ikonları devre dışı bırakır.
     * İdempotent: zaten doğru durumdaysa hiçbir şey yapmaz.
     *
     * DİKKAT: Uygulama ön plandayken çağırmayın. Sistem, devre dışı kalan alias üzerinden
     * açılmış activity'leri kapatır. Bu yüzden [AppIconSynchronizer] bunu arka planda çağırır.
     */
    fun switchTo(icon: AppIcon)
}
