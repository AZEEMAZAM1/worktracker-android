# WorkTracker

A clean, modern Android app for tracking work hours with cloud sync via Firebase.

## Features

- **Clock In / Clock Out** — one big button starts and stops a session
- **Live Timer** — updates every second while you're clocked in (HH:MM:SS)
- **Sessions List** — all past sessions with date, time range, duration, and estimated earnings; swipe left to delete, tap to edit
- **Daily & Weekly Totals** — shown at the top of the main screen
- **Edit Sessions** — modify start/end time and add a note to any session
- **Hourly Rate** — set your rate in Settings; earnings are calculated automatically
- **Cloud Sync via Firebase** — sessions stored per user in Firestore
- **Offline-first** — Firestore offline persistence enabled; the app works without internet and syncs when connectivity is restored

---

## Screenshots

_(Add screenshots here after running the app)_

---

## Step 1 — Firebase Setup (Required Before Running)

> You **must** complete this setup before building the app. Without `google-services.json` the app will crash on startup.

### 1.1 Create a Firebase Project

1. Go to [https://console.firebase.google.com](https://console.firebase.google.com)
2. Click **Add project**
3. Enter a project name (e.g., "WorkTracker") and follow the prompts
4. You do **not** need Google Analytics for this app

### 1.2 Add an Android App to the Project

1. In your Firebase project, click the **Android icon** (</>) on the overview page
2. Enter the package name exactly: `com.azeem.worktracker`
3. App nickname is optional (e.g., "WorkTracker")
4. Leave the SHA-1 field blank for now
5. Click **Register app**

### 1.3 Download google-services.json

1. On the next screen, click **Download google-services.json**
2. Move the file into `WorkTracker/app/` (the same folder as `app/build.gradle.kts`)
3. The file path should be: `WorkTracker/app/google-services.json`

> The placeholder file `app/google-services.json.template` shows the expected structure. Replace it with your real file.

### 1.4 Enable Email/Password Authentication

1. In Firebase Console → **Authentication** → **Sign-in method**
2. Click **Email/Password**
3. Toggle **Enable** to ON
4. Click **Save**

### 1.5 Create a Firestore Database

1. In Firebase Console → **Firestore Database**
2. Click **Create database**
3. Select **Start in production mode**
4. Choose a region close to your users (e.g., `us-central` or `europe-west`)
5. Click **Enable**

### 1.6 Set Firestore Security Rules

1. In Firebase Console → **Firestore Database** → **Rules** tab
2. Replace the existing rules with:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

3. Click **Publish**

These rules ensure each user can only read and write their own data.

---

## Step 2 — Open the Project in Android Studio

1. Download and install [Android Studio Iguana (or newer)](https://developer.android.com/studio)
2. Open Android Studio → **File → Open**
3. Navigate to and select the `WorkTracker/` folder (the root, not `app/`)
4. Wait for Gradle sync to complete (first sync downloads dependencies — takes 2–5 minutes)

> If Gradle sync fails, see the Troubleshooting section below.

---

## Step 3 — Build and Run

### On a Physical Android Device

1. On your phone: **Settings → About Phone → tap "Build number" 7 times** to enable Developer Options
2. **Settings → Developer Options → enable USB Debugging**
3. Connect your phone to your computer via USB; accept the "Allow USB Debugging" prompt on the phone
4. In Android Studio, select your device in the device dropdown
5. Click the **Run** button (▶) or press **Shift+F10**

### On an Emulator

1. In Android Studio → **Device Manager** → **Create Device**
2. Pick a phone (e.g., Pixel 6) and API 34 system image
3. Click **Finish**, then select the emulator from the dropdown
4. Click **Run** (▶)

> Minimum Android version is Android 7.0 (API 24).

---

## Step 4 — Generate a Signed APK (for sharing / sideloading)

1. In Android Studio → **Build → Generate Signed Bundle / APK**
2. Select **APK** → **Next**
3. Create a new keystore (or use an existing one) — save the keystore file and passwords somewhere safe
4. Select **release** build variant → **Finish**
5. The APK will be at: `app/release/app-release.apk`

Share this file to install on other Android devices (make sure "Install unknown apps" is enabled on the target device).

---

## Project Structure

```
WorkTracker/
├── app/
│   ├── build.gradle.kts                  # App-level Gradle config
│   ├── google-services.json              # ← You place this here (Step 1.3)
│   ├── google-services.json.template     # Placeholder/instructions
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/azeem/worktracker/
│           ├── WorkTrackerApp.kt         # Application class (Hilt + Firestore init)
│           ├── MainActivity.kt           # Single activity
│           ├── di/AppModule.kt           # Hilt DI bindings
│           ├── data/
│           │   ├── WorkSession.kt        # Data model
│           │   ├── SessionRepository.kt  # Firestore + SharedPrefs operations
│           │   └── AuthRepository.kt     # Firebase Auth operations
│           ├── ui/
│           │   ├── theme/                # Material 3 color, typography, theme
│           │   ├── auth/                 # Login/sign-up screen + ViewModel
│           │   ├── tracker/              # Main clock-in screen + ViewModel
│           │   ├── sessions/             # Session list + edit dialog
│           │   ├── settings/             # Settings screen + ViewModel
│           │   └── navigation/           # Compose Navigation host
│           └── util/TimeUtils.kt         # Time formatting helpers
├── build.gradle.kts                      # Project-level Gradle
├── settings.gradle.kts
├── gradle/
│   ├── libs.versions.toml                # Version catalog
│   └── wrapper/gradle-wrapper.properties
└── README.md
```

---

## Firestore Data Model

```
users/
  {uid}/
    sessions/
      {sessionId}/
        startTime:       Timestamp
        endTime:         Timestamp (null if session is active)
        durationSeconds: Long
        note:            String
        hourlyRate:      Double
    settings/
      profile/
        hourlyRate:      Double
```

---

## Tech Stack

| Component          | Library / Version                          |
|--------------------|--------------------------------------------|
| Language           | Kotlin 2.0.x                               |
| UI                 | Jetpack Compose + Material 3               |
| Architecture       | MVVM + ViewModel + StateFlow               |
| DI                 | Hilt 2.51                                  |
| Navigation         | Navigation Compose 2.8                     |
| Auth               | Firebase Auth (BoM 33.1.2)                 |
| Database           | Firebase Firestore (offline persistence)   |
| Local storage      | SharedPreferences (active session state)   |
| Min SDK            | 24 (Android 7.0)                           |
| Target / Compile   | SDK 34                                     |
| Build System       | Gradle 8.7 + AGP 8.5 + Kotlin DSL         |

---

## Troubleshooting

### "google-services.json not found"
Make sure you placed the file at `WorkTracker/app/google-services.json` (not inside a subdirectory).

### Gradle sync fails — "Could not resolve..."
- Check your internet connection
- In Android Studio: **File → Invalidate Caches → Invalidate and Restart**
- Make sure you have the latest Android Studio with SDK 34 installed via **SDK Manager**

### "Default FirebaseApp is not initialized"
You have either:
- Forgotten to place `google-services.json` in `app/`, or
- The package name in the Firebase Console doesn't match `com.azeem.worktracker`

### App crashes immediately on launch
1. Check Logcat in Android Studio for the full stack trace
2. Most common causes: missing `google-services.json`, wrong package name, Firestore rules blocking reads

### "PERMISSION_DENIED" errors in Logcat
Your Firestore security rules are not set correctly. Re-apply the rules from Step 1.6 above and click **Publish**.

### Compose compilation errors after changing Kotlin version
Ensure the Compose Compiler plugin version in `gradle/libs.versions.toml` matches the Kotlin version (`kotlin = "2.0.21"` pairs with the Compose plugin included in Kotlin 2.0+).

### Timer stops when screen is off
This is expected behavior for a simple activity-based timer. For background tracking you would need a Foreground Service — this is outside the scope of the current version but can be added as an enhancement.
