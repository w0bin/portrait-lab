# Portrait Lab

Play Old School RuneScape upright on Android. Switch to another app and it can rotate normally again.

**[Download the signed APK](https://github.com/w0bin/portrait-lab/releases/latest)** · Android 8+ · [Report a problem](https://github.com/w0bin/portrait-lab/issues)

<img src="docs/gameplay.jpg" width="257" alt="OSRS in Al Kharid with Pocket, Wiki and Notes below the game"> <img src="docs/settings.png" width="260" alt="Session options and individual button switches"> <img src="docs/permissions.png" width="260" alt="Permission controls and explanations">

## Four optional buttons

| Button | What it does |
| --- | --- |
| **Wiki** | Wiki reopens your last article at its saved scroll position. Tap Recent to reopen one of your last ten searches. |
| **Notes** | Jot down your next task. Notes save automatically on your phone. |
| **Pocket** | Black out the display and block accidental taps. Double-tap to return. |
| **Rotation** | Release portrait mode for this session. Tap again to lock upright. |

Turn each button on or off separately. You can also hide them while typing.

Wiki starts at 80% text size. Use **A−** and **A+** to adjust it from 60% to 120%. The app remembers your choice.

Drag the top handle or lower-right corner to resize Wiki or Notes. Double-tap the top handle to restore default size and full opacity. The bottom slider adjusts content opacity from 30% to 100%. Each window remembers its own opacity and separate portrait and landscape sizes.

**Pocket leaves the phone awake and unlocked.** Anyone can double-tap to return. It uses battery and cannot prevent inactivity logout or disconnects.

## Battery and automatic shutdown

Switch apps for as long as you like while the screen stays on. The controls disappear outside OSRS. After three seconds away, Portrait Lab checks for a return every two seconds. Tap **Stop session** to end monitoring.

- **Stop after 30 seconds away** is off by default. Enable it to shut down after short breaks.
- **Stop when screen turns off** keeps your previous auto-stop preference (on by default). Turn it off to resume after unlocking. No checks run while the screen is off. Pocket keeps the display awake.

After either shutdown, start again from Portrait Lab. Neither setting closes OSRS.

## Inventory zoom

Use **Inventory zoom → Open Android accessibility settings → Magnification**. Enable the system shortcut and select partial screen where supported. Use the shortcut in OSRS, move the lens over the inventory and pinch to zoom. [Android magnification instructions](https://support.google.com/accessibility/android/answer/6006949)

Version 1.22 removes the optional Accessibility service and in-game lens button introduced in 1.21. Install the update over your existing version to retain local data. Keep Google Play Protect enabled.

## Wiki guides

Open **Wiki → Guides → Ironman** to follow the [optimal quest guide](https://oldschool.runescape.wiki/w/Optimal_quest_guide/Ironman). For other supported pages, open the article first and choose **Guides → Checklist from current Wiki page**.

- Tick individual tasks as you go. **Done** completes the main step and advances. **Next** skips ahead without completing it.
- **Steps** lets you search by title or number, show or hide completed items, save a favourite, or resume at the first incomplete step.
- Already partway through Ironman? Type `#ironman 24` in Wiki search to preview a checkpoint. Replace 24 with the last step you completed. Confirm only after checking the title. This marks every step and subtask through that number.
- Closing Wiki saves the guide and your place. Progress and favourites stay on this device, separately from search history. They do not sync with RuneScape or a Wiki account.

Guide text is fetched on demand and reformatted from [OSRS Wiki contributors](https://oldschool.runescape.wiki/) under [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/). The reader supports optimal quest tables and standard Wiki checklist lists. Review the original article for maps, linked details and alternative routes. Wiki edits may change step numbers or reset individual revised tasks.

## First session

1. Install the APK from [Releases](https://github.com/w0bin/portrait-lab/releases). Android may ask you to allow installs from your browser. Review the source and permissions before deciding.
2. Open **Portrait Lab → Permissions**. Allow **Display over other apps** and **Usage access** for the default setup.
3. Choose your buttons and tap **Start & open OSRS**. Return to Portrait Lab to **Stop session**.

Portrait layout depends on your phone and Android version. If something overlaps, please include your phone model, Android version and the affected button in your report. Hide your username and chat in screenshots.

## What can it access?

- **Display over other apps** lets the app draw over other screens. It uses this for orientation, buttons and the touch shield.
- **Usage access** lets it see activity changes across apps. It checks recent events locally to detect OSRS and keeps no app history.
- **Foreground service** runs the session you start. Android may show a running service indicator.
- **Internet** loads the OSRS Wiki. Searches go to the Wiki. The last ten distinct searches, last Wiki URL and scroll position are saved locally. Remove them with **Recent → Clear history**. Notes and settings stay in private app storage. Uninstalling clears them.

Portrait Lab never asks for a RuneScape login, reads game memory or sends gameplay inputs. This is an independent project with no Jagex affiliation or endorsement.

## Build from source

The build uses curl and sha256sum to fetch and verify [jsoup](https://jsoup.org/) ([MIT license](assets/jsoup-LICENSE.txt)). Use Bash, JDK 21, Android SDK Platform 36 and Build Tools 36.0.0. Set ANDROID_HOME to your SDK directory.

```sh
./build.sh
```

Sign build/portrait-lab-unsigned.apk with your own development key for testing. A differently signed build cannot update an existing installation. Save your notes before switching builds.

Package `dk.w0bz.portrait` · Version 1.24 · Code 25 · Target SDK 35
