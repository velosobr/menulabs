package io.github.velosobr.menulabs.app

import android.content.Context
import io.github.velosobr.menulabs.app.core.data.secret.KeystoreSecretStore
import io.github.velosobr.menulabs.app.core.data.secret.fileNameOf
import io.github.velosobr.menulabs.app.orders.data.AndroidAlertSound

fun startDashboard(context: Context, config: AppConfig) =
    startDashboard(config, KeystoreSecretStore(context, fileNameOf(config.apiUrl)), AndroidAlertSound(), hasMapApps = true)
