package com.brakenus.maunkayipesya.push

import com.brakenus.maunkayipesya.data.UserSessionRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Firebase Cloud Messaging (FCM) gelen anlık bildirimlerini ve token yenileme olaylarını karşılar.
 */
class MaunFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val sessionRepository = UserSessionRepository(applicationContext)
        CoroutineScope(Dispatchers.IO).launch {
            sessionRepository.saveAndSyncFcmToken(token)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val sessionRepository = UserSessionRepository(applicationContext)
        if (!sessionRepository.isNotificationsEnabled()) return

        val title = message.notification?.title
            ?: message.data["title"]
            ?: "MAUN Kayıp Eşya"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "Yeni bir kampüs bildiriminiz var."

        val targetType = message.data["target_type"]
        val itemId = message.data["item_id"]

        NotificationHelper.showNotification(
            context = applicationContext,
            title = title,
            body = body,
            targetType = targetType,
            itemId = itemId
        )
    }
}
