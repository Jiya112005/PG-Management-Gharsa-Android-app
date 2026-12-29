package com.example.gharsa.manager.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.gharsa.core.database.DatabaseHelper
import com.example.gharsa.core.database.FirestoreSyncManager
import com.example.gharsa.manager.ManagerMainActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class GharSaFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        const val CHANNEL_ID = "gharsa_manager_channel"
        const val CHANNEL_NAME = "GharSa Manager Alert Notifications"
        const val CHANNEL_DESC = "Notifications for tenant ticket alerts and submitted rent payments"

        fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = CHANNEL_DESC
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 300, 200, 300)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.createNotificationChannel(channel)
            }
        }

        fun sendLocalNotification(context: Context, title: String, body: String, type: String = "GENERAL", targetId: String = "") {
            createNotificationChannel(context)

            val intent = Intent(context, ManagerMainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("notification_type", type)
                putExtra("notification_target_id", targetId)
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                (System.currentTimeMillis() % 100000).toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(com.example.gharsa.manager.R.drawable.ic_notification_gharsa)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setSound(defaultSoundUri)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify((System.currentTimeMillis() % 100000).toInt(), notificationBuilder.build())
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_Manager", "New FCM registration token received: $token")

        val managerPrefs = getSharedPreferences("gharsa_manager_prefs", Context.MODE_PRIVATE)
        val managerEmail = managerPrefs.getString("logged_in_email", null)

        val firestoreSync = FirestoreSyncManager(this)
        val dbHelper = DatabaseHelper(this)

        if (!managerEmail.isNullOrBlank()) {
            firestoreSync.updateFcmToken(managerEmail, token, "MANAGER")
            dbHelper.updateFcmToken(managerEmail, token)
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d("FCM_Manager", "Message received from: ${remoteMessage.from}")

        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "GharSa Manager Alert"

        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: "A resident submitted an update in GharSa PG Hub."

        val type = remoteMessage.data["type"] ?: "GENERAL"
        val targetId = remoteMessage.data["targetId"] ?: ""

        sendLocalNotification(this, title, body, type, targetId)
    }
}
