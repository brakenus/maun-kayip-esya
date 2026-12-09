package com.brakenus.maunkayipesya.push

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.brakenus.maunkayipesya.MainActivity
import com.brakenus.maunkayipesya.R
import com.brakenus.maunkayipesya.data.UserSessionRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Android 8+ bildirim kanalını, derin bağlantılı (deep-link) bildirim gösterimini
 * ve Firebase FCM cihaz token'ının Supabase ile eşitlenmesini yönetir.
 */
object NotificationHelper {
    const val CHANNEL_ID = "maun_campus_alerts"
    const val EXTRA_TARGET_TYPE = "maun_target_type"
    const val EXTRA_ITEM_ID = "maun_item_id"
    const val TARGET_CLAIMS = "claims"
    const val TARGET_ITEM = "item"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "MAUN Kayıp Eşya Bildirimleri",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Yeni kampüs ilanları ve sahiplik talebi onay/red bildirimleri"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun showNotification(
        context: Context,
        title: String,
        body: String,
        targetType: String?,
        itemId: String?
    ) {
        ensureChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!targetType.isNullOrBlank()) putExtra(EXTRA_TARGET_TYPE, targetType)
            if (!itemId.isNullOrBlank()) putExtra(EXTRA_ITEM_ID, itemId)
        }
        val requestCode = (itemId ?: title).hashCode()
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.maun_app_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setColor(ContextCompat.getColor(context, R.color.maun_crimson))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(requestCode, notification)
        }
    }

    /**
     * Firebase başlatılmışsa cihazın FCM token'ını güvenle alıp Supabase profiles tablosuna senkronize eder.
     * google-services.json eksik bir klon derlemede çökme olmadan atlanır.
     */
    fun syncFcmTokenWithSupabase(context: Context, sessionRepository: UserSessionRepository) {
        val appContext = context.applicationContext
        runCatching {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                FirebaseApp.initializeApp(appContext)
            }
            if (FirebaseApp.getApps(appContext).isEmpty()) return@runCatching

            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    CoroutineScope(Dispatchers.IO).launch {
                        sessionRepository.saveAndSyncFcmToken(token)
                    }
                }
            }
        }
    }
}
