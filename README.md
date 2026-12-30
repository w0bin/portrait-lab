# Portrait Lab

An independent Android companion for Old School RuneScape. Start a session to keep OSRS upright, open the Wiki, write local notes or shield the display from touches. Stop the session from Portrait Lab. Pocket mode leaves the phone awake and unlocked. It does not prevent game inactivity logout.

## Stable baseline

Version 1.11, package `dk.w0bz.portrait`, version code 12. Android 8 or later. This repository preserves the 1.11 app. Experimental 1.12 variants, signing credentials and emulator-only game fixtures are excluded. This project is unaffiliated with Jagex.

## Build locally

Use Bash, JDK 21, Android SDK Platform 36 and Build Tools 36.0.0. Set `ANDROID_HOME` to the SDK root and run `./build.sh`. The output is an unsigned APK for inspection. Target SDK is still 35. For a test install sign with a development key on a spare device. A different signing certificate cannot update an existing installation. Uninstalling clears private notes.

## Access and data

- Display over other apps draws the controls, orientation window and touch shield.
- Usage access checks recent activity transitions to detect OSRS. Version 1.11 queries events across apps and processes them locally. It does not persist an app history.
- Foreground service permissions keep the user-started session running. No notification permission is requested.
- Internet access loads the Wiki. Search terms are sent to the Wiki. Notes and preferences stay in Android private storage.

See [Google Play checklist](PLAY.md) before preparing a store release.
