package com.mrifkii.dicodingevents.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mrifkii.dicodingevents.R
import com.mrifkii.dicodingevents.di.Injection
import com.mrifkii.dicodingevents.ui.detail.DetailActivity
import com.mrifkii.dicodingevents.utils.DateFormatter
import com.mrifkii.dicodingevents.data.Result as DataResult

class NotificationWorker(context: Context, workerParams: WorkerParameters) :
    CoroutineWorker(context, workerParams) {
    override suspend fun doWork(): Result {
        return try {
            val repository = Injection.provideRepository(applicationContext)

            when (val result = repository.getLatestEvent()) {
                is DataResult.Success -> {
                    showNotification(result.data.id, result.data.name, result.data.beginTime)
                    Result.success()
                }

                is DataResult.Error -> {
                    Result.failure()
                }

                else -> Result.retry()
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Error getLatestEvent: ${t.message}")
            Result.retry()
        }
    }

    private fun showNotification(id: Int?, name: String?, beginTime: String?) {
        val intent = Intent(applicationContext, DetailActivity::class.java)
        intent.putExtra(DetailActivity.EXTRA_ID, id)

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification: NotificationCompat.Builder =
            NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .setSmallIcon(R.drawable.baseline_notifications_24)
                .setContentTitle(name)
                .setContentText(DateFormatter.formatEventDate(beginTime))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setContentIntent(pendingIntent)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH)
            notification.setChannelId(CHANNEL_ID)
            notificationManager.createNotificationChannel(channel)
        }
        notificationManager.notify(NOTIFICATION_ID, notification.build())
    }


    companion object {
        private val TAG = NotificationWorker::class.java.simpleName
        const val NOTIFICATION_ID = 1
        const val CHANNEL_ID = "channel_01"
        const val CHANNEL_NAME = "notification channel"
    }
}