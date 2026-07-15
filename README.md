# ⏱️ Stopwatch Pro

Stopwatch Pro is a high-performance, dark-themed Android stopwatch application built with Java and Material Design Components. Designed with a sleek, minimalist aesthetic, it features real-time precision tracking down to the centisecond (1/100th of a second), dynamic lap management, and state preservation to ensure a seamless user experience.

---

## ✨ Features

*   **⏱️ High-Precision Tracking:** Monitors hours, minutes, seconds, and centiseconds (`00:00:00.00`) with high precision.
*   **🔄 Dynamic Laps:** Record split times instantly. The newest laps are dynamically inserted at the top of the list for quick visibility.
*   **🎨 Premium Dark Theme:** Visual design featuring a glowing mint-accented circular time ring, custom typography, elevation cards, and a clean interface.
*   **⚡ Context-Aware Controls:** Material buttons (`Start`, `Pause`, `Lap`, and `Reset`) adapt their visual states and interactivity dynamically depending on the stopwatch's state.
*   **💾 State Preservation:** Fully supports configuration changes (e.g., screen rotation) and process recreation, retaining elapsed time, run state, and lap records seamlessly.
*   **🔋 Resource-Optimized:** Pauses UI-thread polling dynamically when the app is running in the background (`onPause()`), conserving CPU and battery life.

---

## 🛠️ Tech Stack & Architecture

*   **Language:** Java (JDK 17+)
*   **UI Components:** XML Layouts, Material Components (`MaterialButton`, `CardView`), ConstraintLayout
*   **Timing Engine:** `Handler` + `Runnable` message loop bound to `SystemClock.uptimeMillis()`
*   **Build Automation:** Gradle (Kotlin DSL / Groovy Gradle)
*   **Minimum SDK:** Android API 24 (Nougat)
*   **Target SDK:** Android API 34 (Android 14)

---

## 📂 Project Structure

```text
stop watch/
├── .gitignore             # Git untracked and build file exclusions
├── build.gradle           # Root Gradle build file
├── settings.gradle        # Gradle settings & modules definition
├── app/
│   ├── build.gradle       # App-specific build configuration & dependencies
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/oasis/stopwatch/
│           │   └── MainActivity.java   # App logic, timing, adapter, and state management
│           └── res/
│               ├── drawable/
│               │   └── circle_border_glow.xml  # Decorative glowing ring asset
│               ├── layout/
│               │   ├── activity_main.xml       # Main layout (circular timer & controls)
│               │   └── lap_item.xml            # Custom list item view for lap records
│               └── values/
│                   ├── colors.xml              # Dark theme color variables
│                   └── strings.xml             # Translated app strings
```

---

## 🚀 Getting Started

Follow these instructions to run and build the project locally.

### Prerequisites
*   **Android Studio** (Jellyfish or newer recommended)
*   **JDK 17** installed and configured
*   An Android device or emulator running API 24+

### Import to Android Studio
1.  Open Android Studio.
2.  Select **File > New > Import Project...**
3.  Browse and select the `stop watch` directory.
4.  Allow Android Studio to download dependencies and sync Gradle.

### Run the App
*   Select your device/emulator from the device manager dropdown.
*   Click the green **Run (Shift + F10)** button.

### Command-Line Build
To build the debug APK using Gradle wrapper:
```bash
# On Windows PowerShell/Command Prompt:
.\gradlew.bat assembleDebug

# On Linux/macOS:
chmod +x gradlew
./gradlew assembleDebug
```
The output APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.
