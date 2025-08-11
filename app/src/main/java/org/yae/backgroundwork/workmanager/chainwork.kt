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
import java.io.InputStream
import java.io.OutputStream
import kotlin.random.Random

class DownloadWorker(appContext:Context, workerParams:WorkerParameters):CoroutineWorker(
    appContext, workerParams
) {
    private val notificationId = Random.nextInt()

    override suspend fun doWork(): Result {
        val url = inputData.getString(URL_DATA_KEY)!!
        setForeground(ForegroundInfo(notificationId, createNotification("Starting download")))
        delay(1000L)
        setForeground(ForegroundInfo(notificationId, createNotification("Download: $url", true)))
        delay(5000L)
        return Result.success(workDataOf(PATH_DATA_KEY to "/opt/lib/file.tar"))
    }

    private fun createNotification(text:String, inProgress:Boolean = false): Notification {
        return NotificationCompat.Builder(applicationContext, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Download")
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
        const val PATH_DATA_KEY = "file_path"
        const val URL_DATA_KEY = "file_url"

        fun run(context: Context, url:String):WorkRequest {
            val requestDownload = OneTimeWorkRequestBuilder<DownloadWorker>()
                .setInputData(workDataOf(URL_DATA_KEY to url))
                .build()
            val requestUnpack = OneTimeWorkRequestBuilder<UnpackWorker>()
                .build()
            WorkManager.getInstance(context).beginWith(requestDownload)
                .then(requestUnpack)
                .enqueue()
            return requestDownload
        }
    }
}

class UnpackWorker(appContext:Context, workerParams:WorkerParameters):CoroutineWorker(
    appContext, workerParams
) {
    private val notificationId = Random.nextInt()

    override suspend fun doWork(): Result {
        val filePath = inputData.getString(PATH_DATA_KEY)!!
        setForeground(ForegroundInfo(notificationId, createNotification("Starting unpack")))
        delay(1000L)
        setForeground(ForegroundInfo(notificationId, createNotification("Unpack: $filePath", true)))
        delay(5000L)
        return Result.success()
    }

    private fun createNotification(text:String, inProgress:Boolean = false): Notification {
        return NotificationCompat.Builder(applicationContext, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Unpack")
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
        const val PATH_DATA_KEY = "file_path"
        const val URL_DATA_KEY = "file_url"
        fun run(context: Context) {

        }
    }
}


class DownloadManager {
    fun addDownload(action:()->InputStream, output:OutputStream):Int {
        return 0
    }
    fun cancelDownload(id:Int) {

    }
}
