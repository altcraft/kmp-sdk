# Altcraft Kotlin Multiplatform SDK — Push

![Altcraft SDK Logo](https://guides.altcraft.com/img/logo.svg)

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-2.2%2B-blue?style=flat-square)](https://kotlinlang.org/docs/multiplatform.html)
[![Platforms](https://img.shields.io/badge/Platforms-Android_iOS-green?style=flat-square)](#)
[![Push Providers](https://img.shields.io/badge/Push-APNs_Firebase_Huawei_RuStore-orange?style=flat-square)](#)

Altcraft Kotlin Multiplatform SDK is a library for interacting with the **Altcraft Marketing Platform**. The **Push** module is one of its modular components.

---

## Push

The push module is responsible for push notifications.

- [x] Push subscription management: subscribe, suspend, resume, unsubscribe.
- [x] Subscription status queries.
- [x] Push token management: automatic update when the token changes, manual token operations.
- [x] Push provider priority configuration.
- [x] Automatic transmission of notification delivery and open events.
- [x] Support for push providers: APNs, Firebase, Huawei, RuStore (platform-dependent).
- [x] Custom push notification handling and access to all message data fields.

---

## Dependencies

Add the **Push** module to your application's Kotlin dependencies:

```kotlin
dependencies {
    implementation("com.altcraft.kmp:altcraft-push:1.0.0")
}
```

The Core module is included automatically as a dependency. A configured push provider is required: Firebase, Huawei, or RuStore on Android; APNs, Firebase, or Huawei on iOS.

---

## Requirements

- Kotlin 2.2+.
- JDK 17.
- Android 7.1+ (API 25).
- iOS 13.0+.
- Xcode 15.3+ (Swift tools 5.10) for iOS development.
