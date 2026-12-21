# CordBridge Mobile

Android feasibility spike for bringing the CordBridge Rich Presence workflow to mobile through official Discord Social SDK boundaries.

## Current Scope

This first milestone proves that Kotlin can call a native C++ bridge through JNI. The Discord Social SDK is not wired yet, so every Discord operation returns placeholder JSON except `testNativeBridge()`.

Implemented now:

- Jetpack Compose debug screen.
- Native C++ shared library named `atrx_discord_bridge`.
- Kotlin bridge object at `app/src/main/java/com/atrx07/cordbridge/DiscordNativeBridge.kt`.
- CMake build file at `app/src/main/cpp/CMakeLists.txt`.
- Discord Application ID / Client ID reused from desktop: `1542825640648577048`.
- Android deep-link scheme: `discord-1542825640648577048`.

## Build

From the project root:

```powershell
.\gradlew.bat :app:assembleDebug
```

## Local Configuration

The app defaults to the desktop Discord Application ID:

```properties
DISCORD_APPLICATION_ID=1542825640648577048
```

You can override it in `local.properties` or as a Gradle property. The ID is public; do not add client secrets to Android app code.

## Discord SDK Files Later

When the Discord Social SDK package is available, inspect its exact Android layout before changing Gradle or CMake.

Expected placement from `project.md`:

```text
app/libs/discord_partner_sdk.aar
app/src/main/cpp/ or another configured include path containing discordpp.h
```

After the SDK is present:

- Add the AAR dependency in `app/build.gradle.kts`.
- Enable/link Prefab only if the package requires it.
- Add the native include path that contains `discordpp.h`.
- Replace placeholder bridge methods with official SDK initialization, OAuth/account linking, callback pumping, Rich Presence update, and clear presence calls.

## Safety Boundary

This project must stay inside official Discord SDK/OAuth behavior. Do not use Discord user tokens, bot tokens, selfbot gateway code, app injection, or Discord Mobile private storage.
