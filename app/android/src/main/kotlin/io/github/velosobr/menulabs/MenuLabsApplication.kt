package io.github.velosobr.menulabs

import android.app.Application
import io.github.velosobr.menulabs.app.AppConfig
import io.github.velosobr.menulabs.app.startDashboard

class MenuLabsApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        val config = AppConfig(BuildConfig.API_URL, BuildConfig.DASHBOARD_URL, "android/${BuildConfig.VERSION_NAME}", BuildConfig.HAS_ORDER_ACTIONS)
        startDashboard(this, config)
    }
}
