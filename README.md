FitNest — Home Workout & Wellness App

<p align="center">
  **A NARO STUDIOS Product**  
  An Android fitness companion built with Kotlin and Jetpack Compose.
</p>FitNest brings home workout routines, activity tracking, and everyday wellness tools together in one Android application.

Developed and published by NARO STUDIOS.

Features

- Home workout routines
- Workout timer and session tracking
- Custom workout creation
- Activity and progress tracking
- Calorie and macronutrient estimates
- Meal ideas and food logging
- Water and weight tracking
- Streaks and achievement badges
- Daily reminders and notifications

«Disclaimer: FitNest is a general wellness application, not a medical service. Health, calorie, and nutrition estimates are informational only and are not medical advice.»

Download and Install

"Download FitNest for Android — Latest Release" (https://github.com/syedabran76-art/fitnest/releases/latest)

1. Open the "GitHub Releases page" (https://github.com/syedabran76-art/fitnest/releases/latest).
2. Open the latest FitNest release.
3. Under Assets, download "FITNEST.apk".
4. Open the downloaded APK on your Android device.
5. If Android asks, allow installation for the app you used to download the file.
6. Follow the on-screen installation instructions.

Only download APK files published in the official FitNest GitHub Releases.

Build from Source

Requirements

- Android Studio
- JDK 17
- Android SDK 34
- Gradle 8.9

Clone the repository

git clone https://github.com/syedabran76-art/fitnest.git
cd fitnest

Open the project in Android Studio and allow Gradle synchronization to complete.

Build a debug APK:

gradle assembleDebug

APK output:

app/build/outputs/apk/debug/app-debug.apk

Technical Information

Property| Value
Application| FitNest
Developer / Publisher| NARO STUDIOS
Package ID| "com.fitnest.app"
Platform| Android
Language| Kotlin
UI Framework| Jetpack Compose
Minimum Android Version| Android 8.0 (API 26)
Compile SDK| 34
Target SDK| 34
Java Compatibility| 17
Current Version| 1.0

Technology Stack

- Kotlin
- Jetpack Compose
- Material 3
- AndroidX
- Gradle

Project Ownership and License

FitNest is an independent product of NARO STUDIOS.

The original source code, visual design, branding, and project assets are proprietary to NARO STUDIOS, except for third-party components that remain under their respective licenses.

This repository is publicly viewable for reference. Public access does not grant permission to copy, modify, redistribute, republish, or commercially use the project. Prior written permission from NARO STUDIOS is required.

See "LICENSE" (LICENSE) for the full terms.

Contributing

Contributions are not accepted without prior written permission from NARO STUDIOS.

Read "CONTRIBUTING.md" (CONTRIBUTING.md) before proposing or submitting changes.

Security

Please report potential security vulnerabilities privately. Do not publish exploitable vulnerability details in public issues.

See "SECURITY.md" (SECURITY.md) for the reporting policy.

Links

- Download: "GitHub Releases" (https://github.com/syedabran76-art/fitnest/releases/latest)
- Repository: "GitHub" (https://github.com/syedabran76-art/fitnest)
- Publisher: NARO STUDIOS

---

FITNEST
A Product of NARO STUDIOS.

Copyright © 2026 NARO STUDIOS. All rights reserved.
## Structure
- `app/src/main/kotlin/com/fitnest/app/Data.kt` exercises, routines, meals, calorie math
- `Store.kt` saved data · `Screens.kt` all screens · `Player.kt` workout timer · `Reminder.kt` notifications

## Animated exercises
Every exercise is drawn live by a small skeleton rig (`Pose.kt`, `ExerciseAnim.kt`). Each move is a list of key poses
that the app blends between, so adding a new exercise is just adding poses to `Moves`.

## Ads (AdMob)
The project ships with Google's **test** ad ids in `app/src/main/res/values/ads.xml`, so it is safe to run and test.
To earn money:
1. Create an AdMob account, add the app, and create one Banner and one Interstitial ad unit.
2. Replace the three ids in `ads.xml` with yours.
3. Never tap your own live ads. Use test ids (or AdMob test devices) while developing.
4. Before publishing on Google Play: add a privacy policy, fill in the Data safety form, and add a consent
   form (Google's UMP SDK) for users in the EU/UK.
