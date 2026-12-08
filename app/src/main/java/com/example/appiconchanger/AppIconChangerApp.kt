package com.example.appiconchanger

import android.app.Application
import androidx.lifecycle.ProcessLifecycleOwner

class AppIconChangerApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Tüm uygulamanın ön/arka plan geçişlerini dinler (activity bazında değil).
        ProcessLifecycleOwner.get().lifecycle.addObserver(container.appIconSynchronizer)
    }
}
