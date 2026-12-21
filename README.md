# Altcraft Kotlin Multiplatform SDK

![Altcraft SDK Logo](https://guides.altcraft.com/img/logo.svg)

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-2.2%2B-blue?style=flat-square)](https://kotlinlang.org/docs/multiplatform.html)
[![Platforms](https://img.shields.io/badge/Platforms-Android_iOS-green?style=flat-square)](#)
[![Push Providers](https://img.shields.io/badge/Push-APNs_Firebase_Huawei_RuStore-orange?style=flat-square)](#)

Altcraft Kotlin Multiplatform SDK is a library for interacting with the **Altcraft Marketing Platform**. It uses a modular architecture in which each component provides a specific set of capabilities.

---

## SDK Modules

### Core

The Core module is the foundation of the SDK: it connects your application to the Altcraft platform and makes the optional modules available.

* [x] SDK initialization and configuration.
* [x] Authentication with JWT or a role token (*rToken*).
* [x] Works with anonymous and registered users; supports multiple profiles on one device (JWT).
* [x] Transmission of requests to the platform with automatic retry of failed requests.
* [x] SDK event stream for monitoring SDK behavior in the app.
* [x] SDK data cleanup and background tasks termination.

### Push

The push module is responsible for push notifications.

* [x] Push subscription management: subscribe, suspend, resume, unsubscribe.
* [x] Subscription status queries.
* [x] Push token management: automatic update when the token changes, manual token operations.
* [x] Push provider priority configuration.
* [x] Automatic transmission of notification delivery and open events.
* [x] Support for push providers: APNs, Firebase, Huawei, RuStore (platform-dependent).
* [x] Custom push notification handling and access to all message data fields.

### Target

The target module is responsible for mobile events: it sends target events to the platform to record goal achievements.

* [x] Sending target events (goal conversions) from the app.
* [x] Attaching event payloads, matching parameters, profile fields, and channel subscriptions to a target event.
* [x] Attaching UTM tags to target events for attribution.
* [x] `sendTarget` entry point matching the native SDKs.

### Profile

The profile module is responsible for user profile fields.

* [x] Updating profile fields from the app.

### In-App

The in-app module is responsible for in-app campaigns.

* [x] Automatic display of in-app campaigns configured in the platform.
* [x] In-app subscription management: subscribe, unsubscribe.
* [x] Placement requests, current screen matching, and custom triggers.
* [x] In-app view animation customization (fade, offset, scale, rotation per campaign).
* [x] JSON in-app campaign emission to an external subscriber.

---

## Dependencies

Altcraft KMP SDK modules are distributed as Kotlin Multiplatform artifacts with the `com.altcraft.kmp` group. Add the modules used by your application. The Core module is included automatically as a dependency of other SDK modules and does not need to be added separately.

```kotlin
dependencies {
    implementation("com.altcraft.kmp:altcraft-push:1.0.0")
    implementation("com.altcraft.kmp:altcraft-inapp:1.0.0")
    implementation("com.altcraft.kmp:altcraft-target:1.0.0")
    implementation("com.altcraft.kmp:altcraft-profile:1.0.0")
}
```

If you only need Core, add `implementation("com.altcraft.kmp:altcraft-core:1.0.0")` directly.

### iOS Swift Package

The Swift bridge is distributed as the `kmp-sdk` Swift package located at the repository root (`Package.swift`). In Xcode, use **File > Add Package Dependencies** and add the SDK repository URL. Select the `kmp-sdk` product; it automatically resolves the native [Altcraft iOS SDK](https://github.com/altcraft/ios-sdk) (`2.0.1`) as a transitive dependency.

The package target and Swift module are named `AltcraftKmpBridge`:

```swift
import AltcraftKmpBridge
```

---

## Authorization Types

### JWT-Authorization (recommended approach)

JWT is added to the header of every request. The SDK requests the current token from the app via the registered JWT provider.

**Advantages:**

* Enhanced security of API requests.
* Profile lookup by any identifier (email, phone, custom ID).
* Support for multiple users on a single device.
* Profile persists after app reinstallation.
* Unified user identity across devices.

### Authorization with a role token (*rToken*)

The role token is specified in the SDK configuration.
Profile lookup is limited to the push token identifier.

**Limitations:**

* The link to a profile may be lost if the push token changes and the change isn’t reflected on the platform.
* No multi-profile support.
* It’s not possible to register the same user on another device.

---

## Requirements

* Kotlin 2.2+.
* JDK 17.
* Android 7.1+ (API 25).
* iOS 13.0+.
* Xcode 15.3+ (Swift tools 5.10) for iOS development.
* A configured push provider (Firebase, Huawei, or RuStore on Android; APNs, Firebase, or Huawei on iOS) when using the Push module.

---

## Documentation

Detailed information on SDK setup, functionality, and usage is available on the Altcraft documentation portal:

- [**Altcraft Android SDK**](https://guides.altcraft.com/en/developer-guide/sdk/mobile/android/quick-start)
- [**Altcraft iOS SDK**](https://guides.altcraft.com/en/developer-guide/sdk/mobile/ios/quick-start)

---

## License

### EULA

END USER LICENSE AGREEMENT

Copyright © 2026 Altcraft LLC. All rights reserved.

1. LICENSE GRANT
   This agreement grants you certain rights to use the Altcraft Mobile SDK (hereinafter referred to as the “Software”).
   All rights not expressly granted by this agreement remain with the copyright holder.

2. USE
   You are permitted to use and distribute the Software for both commercial and non-commercial purposes.

3. MODIFICATION WITHOUT PUBLICATION
   You may modify the Software for your own internal purposes without any obligation to publish such modifications.

4. MODIFICATION WITH PUBLICATION
   Publication of modified Software requires prior written permission from the copyright holder.

5. DISCLAIMER OF WARRANTIES
   The Software is provided “as is,” without any warranties, express or implied, including but not limited to
   warranties of merchantability, fitness for a particular purpose, and non-infringement of third-party rights.

6. LIMITATION OF LIABILITY
   Under no circumstances shall the copyright holder be liable for any direct, indirect, incidental, special,
   punitive, or consequential damages (including but not limited to: procurement of substitute goods or services;
   loss of data, profits, or business interruption) arising in any way from the use of this Software,
   even if the copyright holder has been advised of the possibility of such damages.

7. DISTRIBUTION
   When distributing the Software, you must provide all recipients with a copy of this license agreement.

8. COPYRIGHT AND THIRD-PARTY COMPONENTS
   This Software may include components distributed under other licenses. The full list of such components
   and their respective licenses is provided in the [LICENSE](LICENSE) file.

See the [LICENSE](LICENSE) file for the complete license text and third-party components.
