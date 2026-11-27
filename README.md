# FitNest – Home Workout App (Android)

Native Android app (Kotlin + Jetpack Compose). No equipment workouts, a calorie and macro plan from your body stats,
meal ideas, water, weight and streak tracking, badges, a custom workout builder and daily reminders.

## Build the APK with GitHub Actions
1. Create a new GitHub repository and upload everything in this folder (including the hidden `.github` folder).
2. Open the **Actions** tab. The "Build FitNest APK" workflow runs on every push (or press **Run workflow**).
3. When it turns green, open the run and download the **FitNest-debug-apk** artifact (a zip containing `app-debug.apk`).
4. Unzip it, copy `app-debug.apk` to your phone and install it (allow "install unknown apps" when asked).

To publish a downloadable release, push a tag such as `v1.0` and the APK is attached to a GitHub Release automatically.

## Build locally
Install Android Studio (or JDK 17 + Android SDK + Gradle 8.9) and run `gradle assembleDebug`.
Opening the folder in Android Studio also lets you generate the Gradle wrapper if you want one.

## Structure
- `app/src/main/kotlin/com/fitnest/app/Data.kt` exercises, routines, meals, calorie math
- `Store.kt` saved data · `Screens.kt` all screens · `Player.kt` workout timer · `Reminder.kt` notifications
