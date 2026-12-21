# Altcraft Kotlin Multiplatform SDK — Target

![Altcraft SDK Logo](https://guides.altcraft.com/img/logo.svg)

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-2.2%2B-blue?style=flat-square)](https://kotlinlang.org/docs/multiplatform.html)
[![Platforms](https://img.shields.io/badge/Platforms-Android_iOS-green?style=flat-square)](#)

Altcraft Kotlin Multiplatform SDK is a library for interacting with the **Altcraft Marketing Platform**. The **Target** module is one of its modular components.

---

## Target

The target module is responsible for targets (goals): it sends target events to the platform to record goal achievements.

- [x] Sending target events (goal conversions) from the app.
- [x] Attaching event payloads, matching parameters, profile fields, and channel subscriptions to a target event.
- [x] Attaching UTM tags to target events for attribution.
- [x] `sendTarget` entry point matching the native SDKs.

---

## Dependencies

Add the **Target** module to your application's Kotlin dependencies:

```kotlin
dependencies {
    implementation("com.altcraft.kmp:altcraft-target:1.0.0")
}
```

The Core module is included automatically as a dependency.

---

## Requirements

- Kotlin 2.2+.
- JDK 17.
- Android 7.1+ (API 25).
- iOS 13.0+.
- Xcode 15.3+ (Swift tools 5.10) for iOS development.
