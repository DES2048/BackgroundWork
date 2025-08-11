package org.yae.backgroundwork

import android.app.Application

class App:Application() {
    override fun onCreate() {
        super.onCreate()
        createDefaultNotificationChannel(this)
    }
}