# Altcraft Kotlin Multiplatform SDK — Core

![Altcraft SDK Logo](https://guides.altcraft.com/img/logo.svg)

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-2.2%2B-blue?style=flat-square)](https://kotlinlang.org/docs/multiplatform.html)
[![Platforms](https://img.shields.io/badge/Platforms-Android_iOS-green?style=flat-square)](#)

Altcraft Kotlin Multiplatform SDK is a library for interacting with the **Altcraft Marketing Platform**. The **Core** module is one of its modular components.

---

## Core

The core is the foundation of the SDK: it connects your application to the Altcraft platform and makes the optional modules available.

- [x] SDK initialization and configuration.
- [x] Authentication with JWT or a role token (**rToken**).
- [x] Works with anonymous and registered users; supports multiple profiles on one device (JWT).
- [x] Transmission of requests to the platform with automatic retry of failed requests.
- [x] SDK event stream for monitoring SDK behavior in the app.
- [x] SDK data cleanup and background tasks termination.

---

## Dependencies

Add the **Core** module to your application's Kotlin dependencies:

```kotlin
dependencies {
    implementation("com.altcraft.kmp:altcraft-core:1.0.0")
}
```

---

## Requirements

- Kotlin 2.2+.
- JDK 17.
- Android 7.1+ (API 25).
- iOS 13.0+.
- Xcode 15.3+ (Swift tools 5.10) for iOS development.
