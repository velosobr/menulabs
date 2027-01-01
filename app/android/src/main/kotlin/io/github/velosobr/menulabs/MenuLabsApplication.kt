package io.github.velosobr.menulabs

import android.app.Application
import io.github.velosobr.menulabs.app.AppConfig
import io.github.velosobr.menulabs.app.startDashboard

class MenuLabsApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startDashboard(this, AppConfig(BuildConfig.API_URL, BuildConfig.DASHBOARD_URL, "android/${BuildConfig.VERSION_NAME}"))
    }
}
