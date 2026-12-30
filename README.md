# Portrait Lab

Play Old School RuneScape upright on Android. Switch to another app and it can rotate normally again.

**[Download the signed APK](https://github.com/w0bin/portrait-lab/releases/latest)** · Android 8+ · [Report a problem](https://github.com/w0bin/portrait-lab/issues)

<img src="docs/gameplay.jpg" width="257" alt="OSRS in Al Kharid with Pocket, Wiki and Notes below the game"> <img src="docs/settings.png" width="260" alt="Session options and individual button switches"> <img src="docs/permissions.png" width="260" alt="Permission controls and explanations">

## Four optional buttons

| Button | What it does |
| --- | --- |
| **Wiki** | Wiki reopens your last article at its saved scroll position. Tap Recent to reopen one of your last three searches. |
| **Notes** | Jot down your next task. Notes save automatically on your phone. |
| **Pocket** | Black out the display and block accidental taps. Double-tap to return. |
| **Rotation** | Release portrait mode for this session. Tap again to lock upright. |

Turn each button on or off separately. You can also hide them while typing.

Wiki starts at 80% text size. Use **A−** and **A+** to adjust it from 60% to 120%. The app remembers your choice.

Drag the top handle or lower-right corner to resize Wiki or Notes. Double-tap the top handle to restore default size and full opacity. The bottom slider adjusts content opacity from 30% to 100%. Each window remembers its own opacity and separate portrait and landscape sizes.

**Pocket leaves the phone awake and unlocked.** Anyone can double-tap to return. It uses battery and cannot prevent inactivity logout or disconnects.

## First session

1. Install the APK from [Releases](https://github.com/w0bin/portrait-lab/releases). Android may ask you to allow installs from your browser. Review the source and permissions before deciding.
2. Open **Portrait Lab → Permissions**. Allow **Display over other apps** and **Usage access** for the default setup.
3. Choose your buttons and tap **Start & open OSRS**. Return to Portrait Lab to **Stop session**.

Portrait layout depends on your phone and Android version. If something overlaps, please include your phone model, Android version and the affected button in your report. Hide your username and chat in screenshots.

## What can it access?

- **Display over other apps** lets the app draw over other screens. It uses this for orientation, buttons and the touch shield.
- **Usage access** lets it see activity changes across apps. It checks recent events locally to detect OSRS and keeps no app history.
- **Foreground service** runs the session you start. Android may show a running service indicator.
- **Internet** loads the OSRS Wiki. Searches go to the Wiki. The last three distinct searches, last Wiki URL and scroll position are saved locally. Remove them with **Recent → Clear history**. Notes and settings stay in private app storage. Uninstalling clears them.

Portrait Lab never asks for a RuneScape login, reads game memory or sends gameplay inputs. This is an independent project with no Jagex affiliation or endorsement.

## Build from source

Use Bash, JDK 21, Android SDK Platform 36 and Build Tools 36.0.0. Set ANDROID_HOME to your SDK directory.

```sh
./build.sh
```

Sign build/portrait-lab-unsigned.apk with your own development key for testing. A differently signed build cannot update an existing installation. Save your notes before switching builds.

Package `dk.w0bz.portrait` · Version 1.18 · Code 19 · Target SDK 35
