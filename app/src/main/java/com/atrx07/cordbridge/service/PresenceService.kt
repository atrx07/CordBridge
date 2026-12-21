package com.atrx07.cordbridge.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.atrx07.cordbridge.MainActivity
import com.atrx07.cordbridge.R

class PresenceService : Service() {

    companion object {
        private const val CHANNEL_ID = "PresenceServiceChannel"
        private const val NOTIFICATION_ID = 1

        fun start(context: Context) {
            val intent = Intent(context, PresenceService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, PresenceService::class.java)
            context.stopService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = createNotification("Connecting to Discord...")
        startForeground(NOTIFICATION_ID, notification)

        // TODO: In the next phase, we will move the DiscordNativeBridge logic,
        // the callback pump, and the PresenceViewModel flow observing here.

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        // We don't need IPC binding for now; we'll communicate via DataStore/Flows
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        // TODO: Disconnect from SDK here when the user explicitly hits "Stop Presence"
    }

    private fun createNotification(content: String): Notification {
        val pendingIntent: PendingIntent =
            Intent(this, MainActivity::class.java).let { notificationIntent ->
                PendingIntent.getActivity(
                    this, 0, notificationIntent,
                    PendingIntent.FLAG_IMMUTABLE
                )
            }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("CordBridge")
            .setContentText(content)
            // Use the mipmap icon for now; in a real app, a transparent white icon is better for the status bar
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Discord Presence Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(serviceChannel)
        }
    }
}
