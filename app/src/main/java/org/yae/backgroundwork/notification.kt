package org.yae.backgroundwork

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

const val NOTIFICATION_CHANNEL_ID = "Default"
const val NOTIFICATION_CHANNEL_NAME= "Default"

fun createDefaultNotificationChannel(context:Context) {
    val channel = NotificationChannel(NOTIFICATION_CHANNEL_ID,
        NOTIFICATION_CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT)
    (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
        .createNotificationChannel(channel)
}