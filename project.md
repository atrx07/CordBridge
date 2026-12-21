# ATRX Mobile Presence — Project Specification

**Project codename:** ATRX Mobile Presence  
**Working Android app name:** CordBridge / ATRX Presence  
**Current Android package seen in starter project:** `com.atrx07.cordbridge`  
**Discord Application ID / Client ID:** `1542825640648577048` (reuse the desktop CordBridge Discord application)  
**Primary target:** Android first  
**Development status:** Native C++ feasibility spike scaffold is implemented; debug APK and local unit tests build successfully; Discord SDK files are not installed yet.  
**Document purpose:** Give Codex a complete, grounded project brief so it can build the Android prototype from scratch without guessing architecture, safety boundaries, or goals.

---

## 0. Critical Reality Check

The desktop CordBridge project worked because it used Discord Desktop local IPC. The desktop app was effectively a safe control panel around Discord Desktop's official Rich Presence IPC: Electron main process owned Discord RPC, renderer only controlled presets/timers, and the app used no Discord user tokens, bot tokens, injection, or selfbot behavior.

The mobile goal is different. We do **not** want the Android app to control a desktop companion. The desired product is:

```text
Phone app opens
User authenticates with Discord through official flow
User chooses/edits a presence preset
Discord profile shows the activity
No laptop involved
No Discord Desktop required
```

However, there is an important uncertainty:

- Discord's Rich Presence documentation says direct Rich Presence over RPC only works with a running Discord **desktop** client and does **not** support mobile, console, or web clients.
- Discord's Social SDK mobile documentation supports mobile OAuth/account linking with deep links and PKCE.
- The Rich Presence documentation also describes an authenticated Social SDK path that requires a connected client instance and default presence scopes, but the project must verify on-device whether authenticated mobile Social SDK sessions can actually publish the desired Rich Presence in the current SDK.

Therefore, the first milestone is a **feasibility spike**, not a full UI build. Do not build the polished app before proving that `UpdateRichPresence` can succeed from Android without Discord Desktop.

### Project verdict before implementation

This project is allowed to proceed only inside official Discord SDK/OAuth boundaries:

```text
Allowed:
- Discord Developer Application
- Discord Social SDK
- OAuth2 / PKCE / deep link login
- Public client during development if needed
- Android native C++ integration
- User-visible account linking / login through Discord official UI

Not allowed:
- Asking user for Discord email/password inside our app
- Asking user to paste a Discord token
- Reading Discord app private storage
- Using selfbot/user-token gateway hacks
- Injecting into Discord Mobile
- Reverse-engineering Discord Mobile for production behavior
- Spoofing user status through unofficial endpoints
```

If the official SDK cannot publish Rich Presence from Android, the project must stop and report that limitation rather than falling into unsafe workarounds.

---

## 1. Product Goal

Build an Android app that attempts to bring the CordBridge desktop concept to mobile through official Discord Social SDK integration.

The app should let the user:

- Open the app on Android.
- Authenticate/link Discord through an official Discord OAuth flow.
- See whether the Discord SDK is initialized/connected.
- Choose a presence preset.
- Edit `details` and `state` text before applying it.
- Set an elapsed timer or reset the timer.
- Set Rich Presence through the Discord Social SDK if supported.
- Clear Rich Presence if supported.
- See clear error messages when mobile Rich Presence is not supported or SDK calls fail.

The app should not require a desktop computer after installation.

---

## 2. Product Inspiration From Desktop CordBridge

The existing desktop project had these important behaviors:

- Local presets stored in `presets.json`.
- Editable `details` and `state` fields.
- Text field reset back to preset defaults.
- Large image keys and small branding image.
- Elapsed timer based on start timestamp.
- Reset/apply timer controls.
- Clear presence.
- Reconnect/error handling.
- Safe official boundary: no user token, no bot token, no injection, no selfbot behavior.

The Android version should preserve the **user experience concept** but not copy the desktop implementation. Desktop Electron IPC and `discord-rpc` do not apply to standalone mobile.

---

## 3. Tech Stack

### Required stack for v1

```text
Android Studio
Kotlin
Jetpack Compose
Gradle Kotlin DSL
Android SDK
Android NDK
CMake
JNI bridge
C++20 native layer
Discord Social SDK for C++ / Android package
androidx.browser for OAuth/custom tab support
Wireless debugging or USB ADB for testing
```

### Why native Android, not Flutter first?

The hard part is not UI. The hard part is integrating Discord's C++ Social SDK on Android, including CMake, SDK binaries, callbacks, OAuth, deep links, and native state. Flutter can be considered later after a working native Android prototype exists.

### Minimum Android target

Use:

```text
minSdk: 26 or higher
compileSdk: latest installed stable SDK
language: Kotlin
UI: Jetpack Compose
```

The project already successfully deployed over wireless debugging, so real-device testing is available.

---

## 4. External Requirements

### Android development environment

Developer machine needs:

```text
Android Studio
Android SDK Platform
Android SDK Build-Tools
Android SDK Platform-Tools / adb
Android SDK Command-line Tools
Android NDK Side by side
CMake
Git
Real Android phone with wireless debugging enabled
```

USB debugging may remain broken because Windows driver binding can be cursed; wireless debugging is acceptable for this project.

### Discord Developer setup

Create/configure a Discord Developer Application:

```text
Discord Developer Team
Discord Application
Application ID / Client ID: reuse desktop ID `1542825640648577048`
Discord Social SDK enabled
Public Client enabled for early prototype if no backend is used
OAuth redirect URI registered for mobile
Rich Presence assets uploaded
SDK package downloaded
```

Mobile redirect URI for this project:

```text
discord-1542825640648577048:/authorize/callback
```

Android manifest scheme:

```text
discord-1542825640648577048
```

Configured values:

```text
Application ID: 1542825640648577048
Redirect URI: discord-1542825640648577048:/authorize/callback
Android scheme: discord-1542825640648577048
```

### Discord assets to upload

Start with the same conceptual assets as desktop:

```text
atrx
coding
music
terminal
idle
github
```

Large image keys for presets:

```text
coding
music
terminal
idle
github
```

Small image / brand marker:

```text
atrx
```

---

## 5. Source Documents / Official References

Use official docs as source of truth during implementation:

1. Discord Rich Presence platform overview  
   `https://docs.discord.com/developers/platform/rich-presence`

2. Discord Social SDK — Setting Rich Presence  
   `https://docs.discord.com/developers/discord-social-sdk/development-guides/setting-rich-presence`

3. Discord Social SDK — Account Linking on Mobile  
   `https://docs.discord.com/developers/discord-social-sdk/development-guides/account-linking-on-mobile`

4. Discord Social SDK — Getting Started with C++  
   `https://docs.discord.com/developers/discord-social-sdk/getting-started/using-c%2B%2B`

5. Discord Social SDK — Client class reference  
   `https://discord.com/developers/docs/social-sdk/classdiscordpp_1_1Client.html`

6. Android — Run apps on a hardware device  
   `https://developer.android.com/studio/run/device`

7. Android — adb / wireless debugging  
   `https://developer.android.com/tools/adb`

8. Android — Developer options/debugging  
   `https://developer.android.com/studio/debug/dev-options`

---

## 6. Architecture Overview

Target architecture:

```text
Jetpack Compose UI
    ↓
Kotlin ViewModel / state layer
    ↓
Kotlin DiscordPresenceRepository
    ↓
JNI bridge object
    ↓
C++ DiscordSocialBridge
    ↓
Discord Social SDK
    ↓
Discord OAuth / Discord service
```

The app should have a strict boundary:

- Compose UI never calls C++ directly.
- ViewModel talks to repository.
- Repository talks to JNI wrapper.
- JNI wrapper calls C++ bridge.
- C++ bridge owns Discord SDK client, callback loop, auth, token, connection, presence calls.

---

## 7. Proposed Repository Structure

Codex should adapt this to the existing Android Studio project structure.

```text
cordbridge/
  README.md
  project.md
  settings.gradle.kts
  build.gradle.kts
  .gitignore

  app/
    build.gradle.kts
    src/
      main/
        AndroidManifest.xml
        cpp/
          CMakeLists.txt
          native-lib.cpp
          DiscordSocialBridge.h
          DiscordSocialBridge.cpp
          JniHelpers.h
          JniHelpers.cpp
        java/com/atrx07/cordbridge/
          MainActivity.kt
          cordbridgeApplication.kt                     optional later
          discord/
            DiscordNativeBridge.kt
            DiscordPresenceRepository.kt
            DiscordSdkState.kt
            PresenceResult.kt
          model/
            Preset.kt
            PresetTextFields.kt
            PresenceOptions.kt
            TimerState.kt
          ui/
            AtrxApp.kt
            screens/
              HomeScreen.kt
              DebugScreen.kt
            components/
              ConnectionStatusCard.kt
              PresetSelector.kt
              PresenceEditor.kt
              TimerEditor.kt
              ActionButtons.kt
          data/
            PresetStore.kt
            DefaultPresets.kt
      androidTest/
      test/

    libs/
      discord_partner_sdk.aar                  optional / when SDK is available

  discord-sdk/
    README.md                                  gitignored or placeholder only
    include/
      discordpp.h                              not committed unless license allows
```

Important: do not commit private SDK binaries if Discord's SDK license does not allow redistribution. Use placeholder files and setup instructions.

---

## 8. Data Model

### Preset

```kotlin
data class Preset(
    val id: String,
    val name: String,
    val details: String,
    val state: String,
    val largeImageKey: String,
    val largeImageText: String,
    val smallImageKey: String = "atrx",
    val smallImageText: String = "ATRX Presence"
)
```

### PresetTextFields

```kotlin
data class PresetTextFields(
    val details: String,
    val state: String
)
```

### PresenceOptions

```kotlin
data class PresenceOptions(
    val elapsedSeconds: Long? = null,
    val useTimer: Boolean = true
)
```

### DiscordSdkState

```kotlin
enum class ConnectionState {
    NotInitialized,
    Initializing,
    Initialized,
    Authorizing,
    Authorized,
    Connecting,
    Connected,
    PresenceApplied,
    Failed,
    Unsupported
}

data class DiscordSdkState(
    val connectionState: ConnectionState,
    val hasApplicationId: Boolean,
    val isAuthenticated: Boolean,
    val activePresetId: String?,
    val timerStartedAtMillis: Long?,
    val lastError: String?,
    val lastNativeMessage: String?
)
```

### PresenceResult

```kotlin
data class PresenceResult(
    val ok: Boolean,
    val state: DiscordSdkState,
    val message: String? = null
)
```

---

## 9. Default Presets

Start with built-in presets in Kotlin. Later move them to JSON/DataStore if needed.

```kotlin
val defaultPresets = listOf(
    Preset(
        id = "coding",
        name = "Coding",
        details = "Building ATRX systems",
        state = "Writing Kotlin",
        largeImageKey = "coding",
        largeImageText = "Coding"
    ),
    Preset(
        id = "music",
        name = "Music Production",
        details = "Producing new sounds",
        state = "Arranging a session",
        largeImageKey = "music",
        largeImageText = "Music Production"
    ),
    Preset(
        id = "terminal",
        name = "Terminal",
        details = "Working in the terminal",
        state = "Running commands",
        largeImageKey = "terminal",
        largeImageText = "Terminal"
    ),
    Preset(
        id = "idle",
        name = "Idle",
        details = "Taking a short pause",
        state = "Still online",
        largeImageKey = "idle",
        largeImageText = "Idle"
    ),
    Preset(
        id = "github",
        name = "GitHub",
        details = "Reviewing repositories",
        state = "Shipping changes",
        largeImageKey = "github",
        largeImageText = "GitHub"
    )
)
```

Allowed large image keys:

```kotlin
setOf("coding", "music", "terminal", "idle", "github")
```

---

## 10. User Interface Requirements

### v0 Feasibility UI

Before building a polished UI, build a simple debug-first screen:

```text
ATRX Mobile Presence

Status:
- SDK loaded: yes/no
- App ID configured: yes/no
- Auth state
- Connect state
- Last error

Buttons:
- Initialize SDK
- Start Discord Login
- Connect SDK
- Set Test Presence
- Clear Presence
- Run Callbacks Tick
```

The goal is not beauty. The goal is to prove SDK calls.

### v1 Product UI

After feasibility succeeds:

```text
Header:
- App name
- Discord auth/connection badge
- Debug/log button

Preset section:
- Preset list/cards
- Selected preset highlight

Editor:
- Details input
- State input
- Character counters
- Reset fields

Timer:
- Current elapsed preview
- Hours input
- Minutes input
- Use timer checkbox
- Reset timer

Actions:
- Login with Discord
- Apply Presence
- Clear Presence
- Reconnect/Retry

Result/status area:
- Success messages
- Friendly errors
- Unsupported-platform notice if needed
```

### UI tone

Use a compact dark operational panel inspired by desktop CordBridge:

```text
Dark background
Cyan/blue accent
Green success
Amber loading
Rose error
Rounded cards
Readable debug logs
```

---

## 11. Local Persistence

Use Jetpack DataStore Preferences for:

```text
selectedPresetId
editedDetailsByPreset
editedStateByPreset
timerHours
timerMinutes
useTimerOnActivate
lastKnownApplicationId optional
```

Do not store Discord user passwords or client secrets. Do not store raw access tokens unless absolutely required by SDK flow and only in secure storage.

If token persistence is needed:

```text
Use Android Keystore / EncryptedSharedPreferences / Security Crypto library
Never log tokens
Never show tokens in UI
Never send tokens to third-party services
```

For v0, avoid token persistence. Keep it session-only if the SDK allows.

---

## 12. Discord Auth Flow Requirements

Use official Discord mobile auth flow:

```text
User taps Login
App creates PKCE verifier/challenge using Social SDK if available
App calls Discord authorization API through SDK
Discord mobile app opens if installed, otherwise browser opens
User approves
Discord redirects back to custom scheme
App receives callback through AndroidManifest activity/deep link
App exchanges code for token using PKCE verifier
SDK updates token
SDK connects
App updates UI state
```

Important requirements:

- Mobile redirect URI must be registered in Discord Developer Portal.
- Android manifest must include matching deep link scheme.
- PKCE is mandatory for mobile deep-link flows.
- Use default presence scopes from SDK where possible.
- For public-client prototype, no backend is needed.
- For production, reconsider Public Client and whether a backend token exchange is more appropriate.

### Android Manifest deep link example

Use the exact activity from current SDK docs if the SDK requires `com.discord.socialsdk.AuthenticationActivity`. If implementing custom callback handling, adapt accordingly.

```xml
<uses-permission android:name="android.permission.INTERNET" />

<application ...>
    <activity
        android:name=".MainActivity"
        android:exported="true"
        android:launchMode="singleTop">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>

    <activity
        android:name="com.discord.socialsdk.AuthenticationActivity"
        android:exported="true">
        <intent-filter>
            <action android:name="android.intent.action.VIEW" />
            <category android:name="android.intent.category.DEFAULT" />
            <category android:name="android.intent.category.BROWSABLE" />
            <data android:scheme="discord-1542825640648577048" />
        </intent-filter>
    </activity>
</application>
```

If the SDK package provides a different required Activity or manifest merge behavior, follow the downloaded SDK's current docs.

---

## 13. Native Layer Requirements

### Kotlin bridge API

Create `DiscordNativeBridge.kt`:

```kotlin
object DiscordNativeBridge {
    init {
        System.loadLibrary("atrx_discord_bridge")
    }

    external fun nativeInitialize(applicationId: String): NativeResult
    external fun nativeStartAuthorization(): NativeResult
    external fun nativeConnect(): NativeResult
    external fun nativeUpdatePresence(
        name: String?,
        details: String,
        state: String,
        largeImageKey: String,
        largeImageText: String,
        smallImageKey: String,
        smallImageText: String,
        startTimestampSeconds: Long
    ): NativeResult
    external fun nativeClearPresence(): NativeResult
    external fun nativeRunCallbacks(): NativeResult
    external fun nativeShutdown(): NativeResult
}
```

`NativeResult` can be returned as a string JSON initially to keep JNI simple, or as a Kotlin data class mapped through manual JNI later.

Recommended simple v0 result:

```kotlin
data class NativeResult(
    val ok: Boolean,
    val code: String,
    val message: String
)
```

For JNI simplicity, first return:

```kotlin
external fun nativeInitialize(applicationId: String): String
```

Where the returned string is JSON:

```json
{"ok":true,"code":"initialized","message":"SDK initialized"}
```

### C++ bridge responsibilities

Create `DiscordSocialBridge` that owns:

```cpp
std::shared_ptr<discordpp::Client> client;
uint64_t applicationId;
bool initialized;
bool authenticated;
bool connected;
std::string lastError;
```

Methods:

```cpp
BridgeResult initialize(std::string applicationId);
BridgeResult startAuthorization();
BridgeResult connect();
BridgeResult updatePresence(PresencePayload payload);
BridgeResult clearPresence();
BridgeResult runCallbacks();
BridgeResult shutdown();
```

### Callback loop

Discord Social SDK requires callbacks to be pumped. In Android:

- Use a Kotlin coroutine/timer to call `nativeRunCallbacks()` every 100-250ms while app is foregrounded, or
- Use a native loop/thread if SDK docs recommend it.

For v0, use simple Kotlin foreground loop:

```kotlin
LaunchedEffect(isSdkInitialized) {
    while (isActive && isSdkInitialized) {
        repository.runCallbacks()
        delay(100)
    }
}
```

Do not keep background loops alive indefinitely in v0.

---

## 14. Gradle / CMake Requirements

### app/build.gradle.kts target shape

Exact versions should follow the generated Android Studio project, but the app should include:

Note: Gradle's `applicationId` below is the Android package/install ID. Keep it separate from the Discord Application ID / Client ID `1542825640648577048`.

```kotlin
android {
    namespace = "com.atrx07.cordbridge"
    compileSdk = /* latest installed */

    defaultConfig {
        applicationId = "com.atrx07.cordbridge"
        minSdk = 26
        targetSdk = /* latest installed */
        versionCode = 1
        versionName = "0.1.0"

        externalNativeBuild {
            cmake {
                cppFlags += "-std=c++20"
            }
        }
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
        }
    }

    buildFeatures {
        compose = true
        prefab = true
    }
}

dependencies {
    implementation("androidx.browser:browser:1.8.0")
    // implementation(files("libs/discord_partner_sdk.aar")) // add after SDK exists
}
```

### CMake target shape

```cmake
cmake_minimum_required(VERSION 3.22.1)
project(atrx_discord_bridge)

add_library(
    atrx_discord_bridge
    SHARED
    native-lib.cpp
    DiscordSocialBridge.cpp
    JniHelpers.cpp
)

target_compile_features(atrx_discord_bridge PRIVATE cxx_std_20)

target_include_directories(
    atrx_discord_bridge
    PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}
    # Add Discord SDK include path when available
)

find_library(log-lib log)

target_link_libraries(
    atrx_discord_bridge
    ${log-lib}
    # discord_partner_sdk target when AAR/Prefab is configured
)
```

When the Discord SDK AAR is available and supports Prefab:

```cmake
find_package(discord_partner_sdk REQUIRED CONFIG)

target_link_libraries(
    atrx_discord_bridge
    discord_partner_sdk::discord_partner_sdk
    ${log-lib}
)
```

Codex must not invent SDK package names. It should inspect the downloaded SDK/AAR structure first.

---

## 15. Presence Application Rules

When `Apply Presence` is pressed:

1. Ensure SDK initialized.
2. Ensure application ID exists.
3. Ensure authenticated/connected if required by SDK path.
4. Validate selected preset exists.
5. Clamp user text fields.
6. Validate asset keys.
7. Calculate start timestamp.
8. Build `discordpp::Activity`.
9. Set type as Playing unless docs indicate otherwise.
10. Set name only if we intentionally want to override the top activity name.
11. Set details and state.
12. Set timestamps.
13. Set assets.
14. Call `UpdateRichPresence`.
15. Surface success/failure to Kotlin UI.

### Text rules

```text
Max details length: 128 characters initially
Max state length: 128 characters initially
Trim surrounding whitespace
Empty string should be omitted or rejected depending on SDK behavior
Never crash on emoji/unicode input
```

### Timer rules

```text
Default: elapsed timer starts now
If user enters offset: startTimestamp = now - elapsedSeconds
Max hours: 9999
Max minutes: 59
Clamp invalid values
```

### Assets

```text
largeImageKey must be in allowed set
largeImageText may be preset name or custom text
smallImageKey defaults to atrx
smallImageText defaults to ATRX Presence
```

---

## 16. Feasibility Spike Definition

This is the most important part of the project.

### Phase 0 success condition

On a real Android phone, with no desktop Discord client involved:

```text
User opens app
User authenticates or initializes SDK through official flow
App calls UpdateRichPresence
Another Discord account can see the activity on the user's profile
App can clear/update it
```

### Phase 0 failure condition

If `UpdateRichPresence` fails because mobile cannot publish this type of presence, or Discord only supports Rich Presence through desktop RPC for this SDK path, mark project as blocked.

The app should then display:

```text
Mobile Rich Presence is not supported by the current official Discord SDK path.
This app will not use tokens, selfbot methods, or Discord client modification.
```

Do not implement unsafe fallbacks.

---

## 17. Development Phases

### Phase 0 — Native SDK feasibility spike

Goal: prove official mobile presence can work.

Tasks:

```text
- Add CMake/native library to existing Android project.
- Add JNI bridge with simple test method.
- Confirm Kotlin can call C++ and receive result.
- Add Discord SDK files as local dependency after user provides them.
- Initialize Discord SDK with application ID.
- Configure AndroidManifest deep link.
- Add androidx.browser dependency.
- Implement official mobile auth/account linking flow.
- Connect SDK session if required.
- Implement Set Test Presence button.
- Implement Clear Presence button.
- Add on-screen debug log.
- Test with a second Discord account/device.
```

Deliverable:

```text
A debug app that can prove success/failure of mobile Rich Presence.
```

### Phase 1 — Product skeleton

Tasks:

```text
- Create Compose screen structure.
- Add built-in presets.
- Add editable details/state fields.
- Add timer controls.
- Add status cards.
- Add apply/clear/login/retry buttons.
- Persist edits using DataStore.
```

Deliverable:

```text
Basic ATRX Presence UI connected to working repository calls.
```

### Phase 2 — Reliability

Tasks:

```text
- Handle app foreground/background transitions.
- Start/stop callback loop cleanly.
- Handle auth cancellation.
- Handle expired token/session.
- Handle network failure.
- Handle Discord app not installed fallback.
- Handle activity update failures with friendly messages.
- Add structured logs.
```

### Phase 3 — Polish

Tasks:

```text
- Dark ATRX-style UI polish.
- Better preset cards.
- Asset preview labels.
- Copyable debug report.
- About page explaining safe official SDK boundary.
- README with setup screenshots.
```

### Phase 4 — Optional later expansion

Only after Android works:

```text
- Flutter wrapper around native bridge if desired.
- iOS version using Social SDK iOS package.
- Preset import/export.
- Custom assets from URL if SDK supports it.
- App widgets/quick tiles for preset selection.
```

---

## 18. Error Handling Requirements

Every native operation must return a friendly result.

Examples:

```text
SDK files missing:
Discord SDK files were not found. Place discord_partner_sdk.aar in app/libs and headers in the configured include folder.

App ID missing:
Discord Application ID is missing. Add it in local.properties or BuildConfig.

Login cancelled:
Discord login was cancelled.

Deep link failed:
Discord returned from login, but the app did not receive the callback. Check AndroidManifest scheme.

Presence unsupported:
Discord SDK reported that Rich Presence cannot be updated from this mobile environment.

Presence failed:
Could not update Rich Presence. Check logs and Discord Developer Application configuration.
```

Do not expose tokens or raw secrets in error logs.

---

## 19. Configuration Strategy

Use `local.properties` or Gradle properties for local dev values:

```properties
DISCORD_APPLICATION_ID=1542825640648577048
```

Generate into `BuildConfig`:

```kotlin
buildConfigField("String", "DISCORD_APPLICATION_ID", "\"$discordApplicationId\"")
```

Do not commit secrets. Application ID is public, but still keep config flexible.

If a client secret is ever needed, do not put it in Android app code. Use a backend.

---

## 20. Security Boundaries

Hard rules:

```text
Never collect Discord username/password.
Never ask user to paste Discord token.
Never use user token APIs.
Never use Discord gateway selfbot presence updates.
Never inspect Discord Mobile internal files.
Never inject into another app.
Never bypass Discord platform restrictions.
Never hide what the app is doing from the user.
```

Allowed auth UX:

```text
Open Discord's official authorization UI through SDK/browser/deep link.
Show requested scopes clearly where possible.
Let user cancel login.
Let user clear/logout if SDK supports it.
```

Logging rules:

```text
Log operation names, result codes, and friendly messages.
Do not log access tokens.
Do not log refresh tokens.
Do not log authorization codes.
Do not log Discord private user data unless intentionally shown to the user.
```

---

## 21. Testing Plan

### Manual tests

```text
- App installs over wireless debugging.
- App opens without crashing.
- Native bridge test returns success.
- Missing SDK files show helpful error.
- Application ID missing shows helpful error.
- Login opens Discord app or browser.
- Cancel login returns friendly cancelled state.
- Successful login updates state.
- Set test presence returns SDK success/failure.
- Second account can/cannot see activity, documented honestly.
- Clear presence works if set presence worked.
- App survives rotation.
- App survives background/foreground.
```

### Unit tests

```text
Preset validation
Text clamping
Timer timestamp calculation
State reducer transitions
Error formatting
```

### Integration tests later

```text
Deep link callback handling
Repository calls with fake native bridge
DataStore persistence
```

---

## 22. Codex Working Rules

Codex should follow these rules:

```text
- Make small commits/PRs.
- Do not rewrite the whole Android project unnecessarily.
- Preserve existing package name unless explicitly changing it.
- Keep app buildable after every phase.
- Do not add fake Discord logic pretending to work.
- Put TODOs where actual SDK files are required.
- Never commit private SDK binaries if license is unclear.
- Use official Discord docs as source of truth.
- Build and run tests after changes when possible.
- Update README/project.md when setup changes.
```

### First Codex task prompt

Use this as the first task:

```text
Set up the Android project for a Discord Social SDK feasibility spike.

Context:
- This is a fresh Android Studio Kotlin/Compose project.
- The blank app already builds and runs on a real Android phone over wireless debugging.
- The goal is not a polished UI yet. The goal is to prove Kotlin can call a native C++ bridge and prepare the project for Discord Social SDK integration.

Requirements:
1. Keep the existing app buildable and runnable.
2. Add Android native C++ support with CMake.
3. Create a shared native library named atrx_discord_bridge.
4. Add a minimal JNI bridge callable from Kotlin.
5. Add DiscordNativeBridge.kt with methods:
   - testNativeBridge(): String
   - initializeDiscordSdk(applicationId: String): String
   - startDiscordLogin(): String
   - connectDiscordSdk(): String
   - setTestRichPresence(): String
   - clearRichPresence(): String
   - runCallbacks(): String
6. For now, return placeholder JSON from all methods except testNativeBridge.
7. Add TODO comments showing where Discord SDK files should be placed:
   - app/libs/discord_partner_sdk.aar
   - native include path containing discordpp.h
8. Add a simple debug Compose UI with buttons for each bridge method and a log output area.
9. Add README instructions for installing SDK files later.
10. Do not implement unofficial Discord token/selfbot logic.
11. Ensure Gradle sync/build works.
```

### Second Codex task prompt after SDK files exist

```text
Wire the real Discord Social SDK into the existing native bridge.

Requirements:
1. Inspect the provided Discord SDK Android package structure before editing CMake/Gradle.
2. Add the AAR dependency correctly.
3. Enable Prefab if required by the AAR.
4. Include discordpp.h from the SDK include path.
5. Initialize the Discord SDK client with the configured Discord Application ID.
6. Configure AndroidManifest deep link for discord-1542825640648577048.
7. Add androidx.browser dependency if not already present.
8. Implement official mobile OAuth/account linking using PKCE through SDK APIs.
9. Add callback pumping.
10. Implement UpdateRichPresence with a hardcoded test activity.
11. Implement ClearRichPresence if supported by SDK.
12. Surface SDK success/failure in the UI log.
13. Do not use Discord user tokens, bot tokens, selfbot code, or Discord Mobile injection.
14. Document whether Rich Presence works from Android on a real device.
```

---

## 23. Definition of Done

### Prototype Done

```text
- Android app builds.
- Native bridge works.
- SDK dependency is documented.
- Login flow is attempted through official Discord flow.
- Rich Presence support status is verified honestly.
```

### Product Done

```text
- User can login/link Discord officially.
- User can pick preset.
- User can edit details/state.
- User can apply timer.
- User can set/clear Rich Presence through supported official APIs.
- App handles unsupported platform result safely.
- No unsafe Discord auth or token behavior exists.
- README is clear enough for rebuild.
```

---

## 24. README Requirements

README must include:

```text
Project purpose
Current support status
Official SDK requirement
Android Studio setup
Wireless debugging note
Discord Developer Application setup
OAuth redirect URI setup
Where to place SDK files
How to build
How to run
Known limitations
Safety boundaries
```

Known limitation must explicitly mention:

```text
This project does not use Discord user tokens, bot tokens, selfbot behavior, or Discord client modification. If official mobile Rich Presence is unsupported by the Discord SDK, this app will not bypass that restriction.
```

---

## 25. Current Immediate Next Steps

For the user:

```text
1. Commit the fresh Android project.
2. Add this project.md to repo root.
3. Ask Codex to perform the First Codex task prompt.
4. Confirm the native bridge builds and the test button works.
5. Create/configure Discord Developer Application.
6. Enable/download Discord Social SDK.
7. Add SDK files locally according to README.
8. Ask Codex to perform the Second Codex task prompt.
9. Test on real phone with a second Discord account watching profile activity.
```

---

## 26. Important Notes for Future Arppith

This project is deliberately more uncertain than the desktop version.

Desktop CordBridge had a known working mechanism:

```text
ATRX desktop app → local Discord Desktop IPC → Discord Desktop online sync
```

Mobile ATRX Presence is an investigation into whether official authenticated Social SDK flows allow a standalone Android app to publish a similar activity:

```text
ATRX Android app → Discord Social SDK auth/session → Discord presence update
```

If Discord blocks mobile Rich Presence publishing, that is not a failure of implementation. That is a platform boundary.

The win condition is not "force it anyway." The win condition is "build the cleanest possible official prototype and learn the truth without getting any account cooked."
