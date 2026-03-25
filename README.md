# SDUI — Server-Driven UI with DivKit + GrowthBook

A Kotlin Multiplatform project (Android + iOS + Ktor server) demonstrating server-driven UI using **DivKit** for rendering and **GrowthBook** for feature flagging.

---
## Demo
<img width="790" height="752" alt="Screenshot 2026-03-25 at 10 48 52 PM" src="https://github.com/user-attachments/assets/88ca4cb7-9335-46e3-9afd-a590fc02f5ad" />


## Project Structure

```
sdui/
├── composeApp/          # Compose Multiplatform UI (Android + iOS)
├── shared/              # KMP shared logic (FeatureFlags, HomeRepository)
├── server/              # Ktor backend — serves DivKit JSON + GrowthBook features
└── iosApp/              # iOS SwiftUI entry point + CocoaPods config
```

---

## Tech Stack

| Layer | Library | Version |
|---|---|---|
| UI rendering | DivKit Multiplatform | `32.42.0` |
| Feature flags | GrowthBook | Android: `6.1.1` / iOS: CocoaPod |
| Networking | Ktor Client | `3.3.3` |
| Server | Ktor Server (Netty) | `3.3.3` |
| Serialization | kotlinx.serialization | `1.8.1` |
| UI framework | Compose Multiplatform | `1.10.0` |

---

## Prerequisites

- JDK 17+
- Android Studio (Hedgehog or newer) with KMP plugin
- Xcode 15+
- CocoaPods (`sudo gem install cocoapods`)
- Ruby (for CocoaPods)

---

## Setup

### 1. Clone the repo

```bash
git clone https://github.com/your-org/sdui.git
cd sdui
```

### 2. Install iOS dependencies

```bash
cd iosApp
pod install
cd ..
```

> Always open `iosApp.xcworkspace` (not `.xcodeproj`) in Xcode after running `pod install`.

### 3. Start the Ktor server

```bash
./gradlew :server:run
```

The server starts on `http://localhost:8080`.

### 4. Run the app

**Android (emulator)**

```bash
./gradlew :composeApp:assembleDebug
```

The Android emulator reaches the host machine at `10.0.2.2:8080` automatically — no extra config needed.

**iOS (simulator)**

Open `iosApp/iosApp.xcworkspace` in Xcode and run on a simulator. The iOS simulator reaches the host machine at `localhost:8080` automatically.

> **Physical device:** You'll need to replace `baseUrl` in `Platform.android.kt` / `Platform.ios.kt` with your machine's local network IP (e.g. `http://192.168.1.x:8080`) and ensure the device is on the same Wi-Fi network.

---

## How It Works

```
┌──────────────────────────────────────────┐
│         Ktor Server (localhost:8080)     │
│  GET /api/features/{key} → GrowthBook   │
│  GET /home               → DivKit JSON  │
└──────────┬───────────────────────────────┘
           │ HTTP (Ktor Client)
┌──────────▼───────────────────────────────┐
│         Shared KMP Layer                 │
│  FeatureFlags (expect/actual)            │
│  HomeRepository (Ktor Client)            │
└──────────┬───────────────────────────────┘
           │
┌──────────▼───────────────────────────────┐
│       Compose Multiplatform UI           │
│  1. featureFlags.initialize()            │
│  2. featureFlags.useNewUi() → bool       │
│  3. repository.getHomeJson() → JSON      │
│  4. if (useNewUi) DivKit { DivView() }   │
│     else show old UI                     │
└──────────────────────────────────────────┘
```

### Feature flag (`use-new-ui`)

The server's `/api/features/{apiKey}` endpoint acts as a self-hosted GrowthBook backend. Toggle `defaultValue` in `Application.kt` to switch between old UI and DivKit UI:

```kotlin
put("use-new-ui", buildJsonObject {
    put("defaultValue", true)   // true = DivKit UI, false = old UI
})
```

---

## Server Endpoints

| Endpoint | Purpose |
|---|---|
| `GET /home` | Returns the DivKit card JSON |
| `GET /api/features/{apiKey}` | GrowthBook-compatible features response |

---

## Dependencies Setup (reference)

### `gradle/libs.versions.toml`

```toml
[versions]
divkitMultiplatform = "32.42.0"
growthbook = "6.1.1"
growthbook-okhttp = "1.0.2"

[libraries]
divkit-multiplatform = { module = "com.yandex.divkit.multiplatform:divkit-multiplatform", version.ref = "divkitMultiplatform" }
growthbook = { module = "io.growthbook.sdk:GrowthBook", version.ref = "growthbook" }
growthbook-okhttp = { module = "io.growthbook.sdk:NetworkDispatcherOkHttp", version.ref = "growthbook-okhttp" }
```

### `shared/build.gradle.kts`

DivKit is added to a custom `mobileMain` source set shared by Android and iOS. GrowthBook (Android SDK) lives only in `androidMain` — iOS uses its native Swift pod.

```kotlin
sourceSets {
    val mobileMain by creating {
        dependsOn(commonMain.get())
        dependencies {
            implementation(libs.divkit.multiplatform)
        }
    }
    androidMain.get().dependsOn(mobileMain)
    androidMain.dependencies {
        implementation(libs.growthbook)
        implementation(libs.growthbook.okhttp)
    }
    iosArm64Main.get().dependsOn(mobileMain)
    iosSimulatorArm64Main.get().dependsOn(mobileMain)
}
```

Also required at the top of `shared/build.gradle.kts`:

```kotlin
kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
}
```

### `iosApp/Podfile`

```ruby
platform :ios, '13.0'
use_frameworks!

target 'iosApp' do
  pod 'DivKitKMP'
  pod 'GrowthBook-IOS'
end
```

---

## Feature Flags — iOS Bridge

iOS uses its own native GrowthBook Swift SDK. A Kotlin bridge object lets Swift inject the implementation before KMP code runs:

**`shared/src/iosMain` (Kotlin)**

```kotlin
actual class FeatureFlags {
    actual suspend fun initialize() = GrowthBookBridge.initialize()
    actual fun useNewUi(): Boolean = GrowthBookBridge.isOn("use-new-ui")
}

object GrowthBookBridge {
    var initialize: () -> Unit = {}
    var isOn: (String) -> Boolean = { false }
}
```

**`iosApp/iOSApp.swift` (Swift)**

```swift
import GrowthBook
import ComposeApp

@main
struct iOSApp: App {
    init() {
        let gb = GrowthBookBuilder(
            apiHost: "http://localhost:8080",
            clientKey: "your-api-key",
            attributes: [:],
            trackingCallback: { _, _ in }
        ).initializer()

        GrowthBookBridge.shared.initialize = {}
        GrowthBookBridge.shared.isOn = { featureKey in
            gb.isOn(feature: featureKey)
        }
    }

    var body: some Scene {
        WindowGroup { ContentView() }
    }
}
```
