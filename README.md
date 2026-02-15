# Arami Launcher

A minimalist, open-source Android launcher for mindful phone usage.

**Arami** (from Guarani *arami* = gentle sky) is a GPLv3-licensed launcher inspired by [Niagara Launcher](https://niagaralauncher.com/) and [Minimalist Phone](https://www.minimalistphone.com/).

## Features

- **Text-only app list** with optional icon + text mode
- **Alphabet wave scroller** for fast app navigation (Niagara-style)
- **Monochrome mode** — grayscale app icons for reduced visual stimulation
- **Home screen** with clock (3 styles) and date over system wallpaper
- **Gestures** — swipe up for apps, long-press for settings
- **Private Space support** — lock/unlock Android 15+ private profiles
- **Hide apps** — long-press to hide apps from the main list
- **Quick access bar** — Phone, Camera, Browser shortcuts at bottom
- **Settings** — theme (light/dark/system), clock style, font size, display mode
- **Material You** dynamic theming

## Requirements

- Android 15+ (API 35+)
- Android SDK with platform 36 and build-tools 36.0.0

## Build

```bash
# Clone
git clone https://github.com/diraol/arami-launcher.git
cd arami-launcher

# Create local.properties
echo "sdk.dir=/path/to/your/Android/Sdk" > local.properties

# Build libre (F-Droid) variant
./gradlew assembleLibreDebug

# Build full (Play Store) variant
./gradlew assembleFullDebug

# Run tests
./gradlew testLibreDebugUnitTest
```

The APK will be at `app/build/outputs/apk/libre/debug/app-libre-debug.apk`.

## Architecture

Multi-module MVVM + Clean Architecture:

```
app                    → Application, MainActivity, Navigation
core/common            → DI, extensions, utilities
core/ui                → Theme, shared Compose components
core/domain            → Models, use cases, repository interfaces
core/data              → Room DB, DataStore, repository implementations
core/systemapi         → Android API wrappers (LauncherApps, UserManager, etc.)
feature/home           → Home screen with clock, wallpaper, gestures
feature/applist        → App drawer with search and alphabet scroller
feature/settings       → Settings screen
feature/privatespace   → Private Space lock/unlock and app list
```

**Tech stack:** Kotlin, Jetpack Compose, Material 3, Hilt, Room, Preferences DataStore, Navigation Compose.

## Build Flavors

| Flavor | Distribution | Description |
|--------|-------------|-------------|
| `libre` | F-Droid | No proprietary dependencies |
| `full` | Play Store | Identical for now; future proprietary-optional features |

## License

This project is licensed under the [GNU General Public License v3.0](LICENSE).

## Contributing

Contributions are welcome! Please open an issue or submit a pull request.
