# Battery Coach

Personal Android app that shows what drains your battery and makes the fix one tap away.
Built from `PRD-Battery-Coach.md`; design and layouts in `docs/DESIGN.md` and the published
mockups (Kiln palette).

## Status

| Milestone | Scope | State |
|---|---|---|
| M0 | Project setup, onboarding, usage access check | Code written |
| M1 | Top apps dashboard + app detail | Code written |
| M2 | Flags + one-tap fix | Code written |
| M3 | Battery log (15-min WorkManager sampling, Room, chart) | Code written |
| M4 | Checklist | Code written (Fix opens the matching settings page; direct change not yet) |
| M5 | Polish, 2-week test | Not started |

The code has not been compiled in this environment (no Android SDK here). Open the folder in
Android Studio and build; see "Build" below.

## Layout

```
app/src/main/java/com/example/batterycoach/
  MainActivity.kt            navigation, bottom bar, resume refresh
  BatteryCoachApp.kt         app singleton: database, usage repo, sampling schedule
  Prefs.kt                   onboarding flag, sampling on/off
  domain/                    pure Kotlin, unit tested
    DrainCalculator.kt       %/h while unplugged (ignores charging and long gaps)
    FlagEngine.kt            flag rules and plain-language reasons
    Models.kt
  data/
    UsageRepository.kt       UsageStatsManager: foreground time, opens, standby buckets
    BatterySampler.kt        WorkManager worker, BatteryManager reading
    BatteryDatabase.kt       Room entity, DAO, database
    ChecklistItems.kt        Settings.* reads and fix intents
  ui/
    theme/Theme.kt           Kiln palette (light "Paper", dark "Kiln at night")
    components/Components.kt KilnCard, Segmented, FlagChip, DrainChart, BatteryTicks, ...
    TodayScreens.kt          Today dashboard, App detail
    LogAndChecklistScreens.kt Battery log, Checklist
    OnboardingAndSettings.kt Onboarding, Settings
app/src/test/                 unit tests for DrainCalculator and FlagEngine
docs/DESIGN.md                design system and screen layouts
```

## Decisions that differ from the PRD

- **Standby buckets.** `UsageStatsManager.getAppStandbyBucket()` only returns the calling app's
  own bucket. Other apps' buckets come from `STANDBY_BUCKET_CHANGED` events in `queryEvents()`.
- **Background time.** Android does not give third-party apps per-app background time. The
  "Active in background" idea from the mockup is not implemented; flags use standby bucket
  and open counts instead.
- **Fonts.** Serif and monospace are the system `FontFamily.Serif` / `Monospace`, so no font
  files are bundled. Swap in bundled fonts later if you want the exact look.
- **Tab glyphs.** Bottom-bar icons are Unicode glyphs to avoid bundling an icon set.
- **Package name.** `com.example.batterycoach` is a placeholder. Rename before sharing.

## Build

1. Install Android Studio (Koala or newer) with the Android 15 (API 35) SDK.
2. File > Open, choose this folder. Let Gradle sync; Android Studio creates the Gradle wrapper.
3. Run the unit tests: `./gradlew testDebugUnitTest` (or the Gradle panel).
4. Build the debug APK: `./gradlew assembleDebug`, then install it on your phone.
5. On the phone, grant Usage access in onboarding (or later from Settings).

## Privacy

No INTERNET permission. Data stays in the app's private database and preferences.
