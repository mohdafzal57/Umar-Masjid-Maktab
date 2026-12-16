# Umar Masjid

Umar Masjid (Umar Maktab) is an Android app for organizing the daily work of a maktab. It brings student records, attendance, fee tracking, reports, and local prayer times together in one place.

## Features

- See a home dashboard with prayer times and student summaries.
- Add and manage students.
- Record daily attendance.
- Track fee payments and dues.
- View attendance and payment reports.
- Search records and change app settings.
- Keep local records available offline and sync changes in the background when a connection is available.
- Show prayer times in the home screen widget.

## Learn about the Supabase backend

New to Supabase or databases? Follow these resources in order:

1. **Understand the setup:** Read [SUPABASE.md](SUPABASE.md), starting with [how the backend fits into the app](SUPABASE.md#2-how-the-backend-fits-into-the-application). It explains the tables, relationships, offline sync, and security in beginner-friendly steps.
2. **Set up a new backend:** Follow the guide's [project setup](SUPABASE.md#4-create-a-supabase-project), [database script instructions](SUPABASE.md#5-run-the-database-setup-script), and [verification steps](SUPABASE.md#11-verify-the-setup).
3. **Explore the source of truth:** Open [supabase-schema.sql](supabase-schema.sql) to see the SQL that creates the tables, indexes, triggers, sync functions, and security policies described in the guide.
4. **Connect the app:** Use the guide's [Android configuration instructions](SUPABASE.md#12-connect-the-android-application) before adding the Supabase values to `local.properties` below.

The SQL file is intended for a **new Supabase project**, not as an upgrade script for an existing database. Read the guide before running it.

---

## Screenshots

| Home dashboard | Attendance overview |
| --- | --- |
| <img src="docs/images/home-screen.png" alt="Umar Maktab home dashboard" width="320"> | <img src="docs/images/attendance-overview.png" alt="Attendance summary" width="320"> |

| Reports | Prayer-times widget |
| --- | --- |
| <img src="docs/images/report-overview.png" alt="Attendance and fee reports" width="320"> | <img src="docs/images/prayer-times-widget.png" alt="Sunrise and sunset home screen widget" width="320"> |

## Get the project

You need [Android Studio](https://developer.android.com/studio) with a compatible Android SDK. OpenJDK is included with Android Studio.

Clone the repository:

```bash
https://github.com/mohdafzal57/Umar-Masjid-Maktab.git
cd Umar-Masjid-Maktab
```

Then open the project folder in Android Studio and wait for Gradle sync to finish.

## Configure the app

The app reads its private settings from a `local.properties` file in the project root. Android Studio usually creates this file for the Android SDK path. Keep any existing `sdk.dir` line, then add the settings below:

```properties
BASE_URL=https://api.aladhan.com/v1/
SUPABASE_URL=https://your-project-ref.supabase.co
SUPABASE_KEY=your-supabase-publishable-or-anon-key

RELEASE_STORE_FILE=release.keystore
RELEASE_STORE_PASSWORD=debug-only
RELEASE_KEY_ALIAS=debug-only
RELEASE_KEY_PASSWORD=debug-only
```

Replace the Supabase values with credentials from the backend used by your team. The placeholder release signing values are only for configuring a local debug build; use your real keystore details when creating a signed release. Keep `local.properties` and signing credentials private. This file is ignored by Git.

## Build and run

In Android Studio, choose the `app` run configuration and press **Run**. You can also build a debug APK from a terminal:

```bash
./gradlew :app:assembleDebug
```

To install and launch it from Android Studio, connect an Android phone with USB debugging enabled or start an emulator first.

## Run tests

Run the local unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

Run the Android instrumented tests on a connected phone or emulator:

```bash
./gradlew :app:connectedDebugAndroidTest
```

## How the project is organized

This repository is a single Android app module (`:app`). The code is grouped by responsibility:

- `app/` contains the app entry point and top-level navigation.
- `core/` contains shared models, database, network, preferences, and repository code.
- `feature/` contains the screens for attendance, authentication, home, payments, reports, students, and settings.
- `sync/` contains background sync coordination. The WorkManager worker classes stay in their existing package so Android can restore already scheduled work after an app update.
