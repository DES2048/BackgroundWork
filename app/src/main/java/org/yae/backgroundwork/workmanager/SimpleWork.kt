package org.yae.backgroundwork.workmanager

import android.app.Notification
import android.content.Context
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay
import org.yae.backgroundwork.NOTIFICATION_CHANNEL_ID
import org.yae.backgroundwork.R

class SimpleWork(appContext:Context, workerParams:WorkerParameters):
    CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        Log.i(LOG_TAG, "simple work running")
        delay(3000L)
        Log.i(LOG_TAG, "simple work success")
        return Result.success()
    }

    override suspend fun getForegroundInfo(): ForegroundInfo {
        val notification = NotificationCompat.Builder(applicationContext)
            .setContentTitle("Simple work")
            .setContentText("Simple work is running")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setChannelId(NOTIFICATION_CHANNEL_ID)
            .build()
        return ForegroundInfo(NOTIFICATION_ID, notification)
    }
    companion object {
        const val LOG_TAG = "simple-work"
        const val NOTIFICATION_ID = 777
        fun runSimpleWork(context: Context, expedited:Boolean = false):WorkRequest {
            val request = OneTimeWorkRequestBuilder<SimpleWork>().run {
                if (expedited) {
                    setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                }
                this
            }.build()
            WorkManager.getInstance(context).enqueue(request)
            return request
        }
    }
}
