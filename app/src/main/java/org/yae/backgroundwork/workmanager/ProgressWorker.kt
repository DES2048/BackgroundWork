package org.yae.backgroundwork.workmanager

import android.app.Notification
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay
import org.yae.backgroundwork.NOTIFICATION_CHANNEL_ID
import org.yae.backgroundwork.R
import kotlin.random.Random

class ProgressWorker(appContext: Context, workerParams:WorkerParameters):
    CoroutineWorker(appContext, workerParams) {
        private val notificationId = Random.nextInt()

    override suspend fun doWork(): Result {
        setForeground(ForegroundInfo(notificationId,createNotification("Starting")))
        setProgress(workDataOf(PROGRESS_KEY to "Starting"))
        delay(5000L)
        setForeground(ForegroundInfo(notificationId, createNotification("Running", true)))
        setProgress(workDataOf(PROGRESS_KEY to "Running"))
        delay(5000L)
        return Result.success()
    }

    private fun createNotification(text:String, inProgress:Boolean = false):Notification {
        return NotificationCompat.Builder(applicationContext, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Progress worker")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentText(text).run {
                if (inProgress) {
                    setProgress(0,0, true)
                }
                this
            }
            .build()
    }

    companion object {
        const val PROGRESS_KEY = "Progress"
        fun run(context:Context):WorkRequest {
            val request = OneTimeWorkRequestBuilder<ProgressWorker>()
                .build()
            WorkManager.getInstance(context).enqueue(request)
            return request
        }
    }
}