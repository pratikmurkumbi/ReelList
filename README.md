<p align="center"><img src="docs/reellist.svg" width="76" height="76" alt="ReelList sunset and checkmark logo"></p>
<h1 align="center">ReelList</h1>
<p align="center">An offline task journal for Android, written in Java.</p>
<p align="center"><strong>Android 8.0+</strong> · Native Android UI · SQLite · Version 1.1</p>

## A day with ReelList

Tap **Create** to jot down a task. Give it a category, then tap the matching ring at the top of the feed to focus on Personal, Study, or Work. The sunset card shows how many tasks you’ve finished across all three.

| In the app | What you can do |
| --- | --- |
| **Feed** | Browse open tasks. Tap a title to edit it, or open its menu to delete it. |
| **Category rings** | Focus on one category. Tap **All** to see the full list again. |
| **Done** | Review completed tasks. Uncheck one to send it back to the feed. |

Tasks stay in a private SQLite database on your device. ReelList works offline without an account. Uninstalling the app clears your list.

## Build and run

Open the project in Android Studio. Install Android SDK Platform 35, select JDK 17 for Gradle, and run the **app** configuration on a device or emulator with Android 8.0 or later.

To build a debug APK from the project root on Linux or macOS:

```bash
./gradlew assembleDebug
```

On Windows, run `gradlew.bat assembleDebug`. Gradle writes the APK to `app/build/outputs/apk/debug/app-debug.apk`.

## Explore the Java source

| File | Responsibility |
| --- | --- |
| [MainActivity.java](app/src/main/java/dev/reellist/app/MainActivity.java) | Builds the feed, handles taps and edits, and animates task transitions. |
| [TaskStore.java](app/src/main/java/dev/reellist/app/TaskStore.java) | Saves, updates, and deletes tasks in SQLite. |
| [Horizon.java](app/src/main/java/dev/reellist/app/Horizon.java) | Draws the sunset landscape to fit the progress card. |

## Try it

Create a **Study** task, mark it complete, and open **Done**. Reopen the task, close the app, and launch it again. It should still be in the Study feed.
