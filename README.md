#  TaskLock

**Unlock your apps by earning them.**

TaskLock is an Android productivity app that helps reduce screen time. Before you open a distracting app, you complete a task you chose yourself, such as exercising, reading, studying or meditating.

##  Why TaskLock?

Traditional app lockers only protect privacy or block access. TaskLock aims to build better habits by turning each impulse to scroll into a small productive action.

##  Features

- Create, edit, delete and categorize tasks
- Set a minimum completion time for each task
- Lock selected apps and assign a task to each one
- Unlock for 5, 10, 15, 30 or 60 minutes, or a custom duration
- Automatic re-locking when the unlock time ends
- History and statistics, including streaks and weekly progress
- Optional reminder notifications

##  How It Works

1. Create a task, for example *Read 10 pages*.
2. Choose an app to lock and assign the task to it.
3. When you open that app, TaskLock shows the task screen.
4. Start the timer and complete the task.
5. Once the minimum time has passed, tap **Completed**.
6. The app unlocks for the duration you set, then locks again.

| App | Example task |
|---|---|
| Instagram | 10 push-ups |
| YouTube | Study for 20 minutes |
| BGMI | Drink water |
| Netflix | Read 10 pages |

## 🛠 Built With

- Kotlin
- Jetpack Compose and Material 3
- Navigation Compose
- CameraX
- ML Kit Pose Detection
- Gson

##  Permissions

| Permission | Why it is needed |
|---|---|
| Accessibility Service | Detects when a locked app is opened |
| Usage Access | Identifies the app currently in use |
| Notifications | Sends optional reminders |
| Foreground Service | Keeps monitoring active |

All data is stored on your device.

##  Download

Get the APK from the [Releases page](https://github.com/abhayraut2137/TaskLock/releases).

##  Run From Source

```bash
git clone https://github.com/abhayraut2137/TaskLock.git
```

Open the folder in Android Studio, let Gradle sync, and run it on a device with Android 7.0 (API 24) or higher.

##  Limitations

- Task completion relies on your honesty and a minimum timer.
- App detection requires the Accessibility Service.
- Some phones may stop background services unless battery optimization is disabled.

##  Future Scope

- Camera-based counting of push-ups, squats and jumping jacks
- Step verification with Health Connect
- Adaptive unlock durations and smart task suggestions
- Cloud backup and friend challenges

##  Author

**Abhay Raut**, B.E. Information Technology

*Developed as an educational Android project.*
