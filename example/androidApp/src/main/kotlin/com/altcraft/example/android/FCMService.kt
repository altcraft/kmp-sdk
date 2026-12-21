package com.altcraft.example.android

import com.altcraft.sdk.AltcraftSDK
import com.altcraft.sdk.push.push
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/** Forwards background/foreground FCM payloads to the Altcraft push receiver. */
class FCMService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        AltcraftSDK.push.receiver.takePush(this, message.data)
    }
}
