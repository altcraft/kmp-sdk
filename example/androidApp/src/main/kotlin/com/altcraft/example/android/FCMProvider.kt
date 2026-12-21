package com.altcraft.example.android

import com.altcraft.sdk.push.platform.token.provider.FCMInterface
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Bridges Firebase Messaging's task API to the SDK's suspend provider API. */
class FCMProvider : FCMInterface {
    override suspend fun getToken(): String? = suspendCancellableCoroutine { continuation ->
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            continuation.resume(if (task.isSuccessful) task.result else null)
        }
    }

    override fun deleteToken(completion: (Boolean) -> Unit) {
        FirebaseMessaging.getInstance().deleteToken().addOnCompleteListener { task ->
            completion(task.isSuccessful)
        }
    }
}
