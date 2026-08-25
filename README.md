# CardioSphere ❤️

> Your Heart Health Companion — a native Android app for tracking heart‑health signals and getting personalized, rule‑based risk insights.

CardioSphere lets users log their vitals and lifestyle, then generates a heart‑health risk analysis with actionable recommendations. All data is stored **locally on the device** in a SQLite database — nothing leaves the phone.

---

## ✨ Features

- **User accounts** — register and log in with credentials stored locally. Passwords are hashed with **SHA‑256** (never stored in plain text).
- **Health profile** — capture age, height, weight, gender, smoking status, exercise level, and medical history.
- **Guided questionnaire** — a short intake flow to collect the data the risk model needs.
- **Vitals logging** — record heart rate and blood pressure (systolic / diastolic) over time.
- **Eating habits tracking** — log meals and flag fruits, vegetables, whole grains, fried food, processed food, and high‑sugar items, plus calories.
- **Heart‑health analysis** — `AIHealthPredictor` computes a **rule‑based risk score** from your profile, recent vitals, and diet, then surfaces a risk level, key risk factors, and tailored recommendations.
- **Bottom‑navigation UI** — a single‑activity, fragment‑based interface (Home · Food · Profile) built with Material Components.

> ℹ️ **On the "AI":** the risk engine (`AIHealthPredictor`) is a transparent, heuristic rule‑based model (weighted scoring over age, BMI, smoking, activity, vitals, and diet). It is not a trained machine‑learning model.

---

## ⚠️ Medical Disclaimer

CardioSphere is a **student / educational project**. It is **not a medical device** and does **not** provide medical advice, diagnosis, or treatment. The risk analysis is a simplified heuristic and must not be used to make health decisions. Always consult a qualified healthcare professional.

---

## 🛠️ Tech Stack

| Area | Details |
|------|---------|
| Language | Java 11 |
| Platform | Android (minSdk 29 / Android 10 → targetSdk & compileSdk 36) |
| Build | Gradle 8.13 (Kotlin DSL) · Android Gradle Plugin 8.13 |
| UI | AndroidX AppCompat, Material Components, ConstraintLayout, Fragments |
| Storage | SQLite (`SQLiteOpenHelper`) |
| Testing | JUnit 4 · AndroidX Test · Espresso |

---

## 📁 Project Structure

```
cardiosphere/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/miniproject/cardiosphere/
│       │   │   ├── MainActivity.java          # Single activity + bottom-nav host
│       │   │   ├── fragments/                 # UI screens
│       │   │   │   ├── LoginFragment.java
│       │   │   │   ├── SignupFragment.java
│       │   │   │   ├── HomeFragment.java
│       │   │   │   ├── QuestionnaireFragment.java
│       │   │   │   ├── EatingHabitsFragment.java
│       │   │   │   ├── AnalysisFragment.java
│       │   │   │   └── ProfileFragment.java
│       │   │   ├── model/                      # Plain data models
│       │   │   │   ├── UserProfile.java
│       │   │   │   ├── HeartRateRecord.java
│       │   │   │   ├── EatingHabitsRecord.java
│       │   │   │   ├── QuestionnaireResponse.java
│       │   │   │   └── HealthAnalysis.java
│       │   │   └── utils/
│       │   │       ├── DatabaseHelper.java     # SQLite: users, profiles, heart_rate, eating_habits
│       │   │       ├── SessionManager.java     # Login session state
│       │   │       └── AIHealthPredictor.java  # Rule-based risk analysis
│       │   ├── res/                            # Layouts, drawables, themes, strings
│       │   └── AndroidManifest.xml
│       ├── test/                               # Unit tests
│       └── androidTest/                        # Instrumented tests
├── gradle/                                     # Wrapper + version catalog (libs.versions.toml)
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew / gradlew.bat
```

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio** (latest stable) — or the Android SDK command‑line tools
- **JDK 11** or newer
- Android SDK Platform **36** and an emulator or device running **Android 10 (API 29)** or higher

### Clone

```bash
git clone https://github.com/Aditya15043/CardioSphere.git
cd CardioSphere
```

### Run in Android Studio

1. Open the `cardiosphere` folder in Android Studio.
2. Let Gradle sync (Android Studio generates `local.properties` with your SDK path automatically).
3. Pick a device/emulator and click **Run** ▶.

### Build from the command line

```bash
# Build a debug APK
./gradlew assembleDebug

# Install on a connected device/emulator
./gradlew installDebug

# Run unit tests
./gradlew test
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

The debug APK is written to `app/build/outputs/apk/debug/`.

> **Note:** `local.properties` is machine‑specific and intentionally git‑ignored. Android Studio recreates it on first sync; if you build from the CLI without Android Studio, set the `sdk.dir` there or the `ANDROID_HOME` environment variable.

---

## 🏗️ How It Works

- **`MainActivity`** hosts every screen as a `Fragment` inside a container and toggles a `BottomNavigationView`. On launch it checks `SessionManager` and routes to either the login flow or the home screen.
- **`DatabaseHelper`** (a `SQLiteOpenHelper`) owns four tables — `users`, `profiles`, `heart_rate`, and `eating_habits` — and handles all reads/writes plus password hashing.
- **`SessionManager`** persists the logged‑in user so the session survives app restarts.
- **`AIHealthPredictor`** pulls the user's profile and their most recent vitals and meals, computes a weighted risk score, maps it to a risk level, and returns risk factors and recommendations as a `HealthAnalysis`.

---

## 🤝 Contributing

This is a mini‑project, but suggestions and improvements are welcome. Feel free to open an issue or a pull request.

## 📄 License

No license has been specified yet, so this project is **"all rights reserved"** by default. If you'd like to make it open source, add a `LICENSE` file (e.g. MIT).
