package org.yae.backgroundwork.workmanager

import android.app.Notification
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay
import org.yae.backgroundwork.NOTIFICATION_CHANNEL_ID
import org.yae.backgroundwork.R
import kotlin.random.Random

class ForegroundWorker(appContext: Context, workerParams: WorkerParameters):
    CoroutineWorker(appContext, workerParams) {
        private val notificationId = Random.nextInt()

    override suspend fun doWork(): Result {
        setForeground(ForegroundInfo(notificationId, createNotification("Starting")))
        delay(5000L)
        setForeground(ForegroundInfo(notificationId, createNotification("Running")))
        delay(5000L)
        return Result.success()
    }
    private fun createNotification(text:String): Notification {
        return NotificationCompat.Builder(applicationContext, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Foreground service")
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()
    }
    companion object {
        fun run(context: Context) {
            val request = OneTimeWorkRequestBuilder<ForegroundWorker>()
                .build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
