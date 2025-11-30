# Android Snake Game

## How to Run

### Option 1: Android Studio (Recommended)
1. Open **Android Studio**.
2. Select **Open** and navigate to this directory (`c:\Workspace\androidapp`).
3. Wait for Gradle to sync. Android Studio should automatically use its bundled JDK (which is compatible).
4. Connect an Android device via USB or create an **Android Virtual Device (AVD)** via the Device Manager.
5. Click the green **Run** button (Play icon) in the toolbar.

### Option 2: Command Line
To run from the command line, you need **JDK 17** or higher installed and set as your `JAVA_HOME`.

1. **Build the APK:**
   ```powershell
   .\gradlew.bat assembleDebug
   ```
   The APK will be located at `app\build\outputs\apk\debug\app-debug.apk`.

2. **Install on Device:**
   Make sure your device is connected and USB debugging is enabled (or use an emulator).
   ```powershell
   .\gradlew.bat installDebug
   ```

## Troubleshooting
- **Java Version Error**: If you see an error about "Android Gradle plugin requires Java 17", ensure your `JAVA_HOME` environment variable points to a JDK 17 installation. Android Studio usually handles this for you.
