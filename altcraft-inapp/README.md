# Altcraft Kotlin Multiplatform SDK — In-App

![Altcraft SDK Logo](https://guides.altcraft.com/img/logo.svg)

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-2.2%2B-blue?style=flat-square)](https://kotlinlang.org/docs/multiplatform.html)
[![Platforms](https://img.shields.io/badge/Platforms-Android_iOS-green?style=flat-square)](#)

Altcraft Kotlin Multiplatform SDK is a library for interacting with the **Altcraft Marketing Platform**. The **In-App** module is one of its modular components.

---

## In-App

The in-app module is responsible for in-app campaigns.

- [x] Automatic display of in-app campaigns configured in the platform.
- [x] In-app subscription management: subscribe and unsubscribe.
- [x] Placement requests, current screen matching, and custom triggers.
- [x] In-app view animation customization (fade, offset, scale, rotation per campaign).
- [x] JSON in-app campaign emission to an external subscriber.

---

## Dependencies

Add the **In-App** module to your application's Kotlin dependencies:

```kotlin
dependencies {
    implementation("com.altcraft.kmp:altcraft-inapp:1.0.0")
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
