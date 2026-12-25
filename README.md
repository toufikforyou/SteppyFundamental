<img src="docs/logo.png" width="96" alt="Steppy Fundamental logo">

# Steppy Fundamental

**Learn to code, one step at a time.** এক ধাপ এক ধাপ করে কোড শেখো।

Steppy Fundamental takes a learner from the first `print` to real algorithms. Every idea can be done by hand, watched as an animation and then written as code. It works offline, in English and Bangla, on Android and iOS.

![Steppy Fundamental on Android and iPhone](docs/screens.png)

## What it does

- **Path:** short lessons with five kinds of exercise: do it by hand, trace, predict, arrange and write
- **Algorithms:** 12 animated algorithms that run on your own values, step by step
- **Solve:** problems with tests, plus links to Codeforces and LeetCode
- **Watch your code:** replays a learner's own code and stops at the first wrong step
- **Review:** ideas come back after 1, 3, 7 and 21 days
- **Tik the gecko:** loses his tail when a streak breaks and grows it back

Learners write Python. Six algorithms can also be read in JavaScript, C++, Java and Kotlin.

## How it is built

Kotlin Multiplatform holds everything that is not a screen, and each platform has its own native UI.

| Folder | What it holds |
| --- | --- |
| `shared` | Python engine, lessons, algorithms, problems, animations, progress, colors, icons and all text |
| `androidApp` | Android UI in Jetpack Compose |
| `iosApp` | iOS UI in SwiftUI, built from native iOS controls |

## Run it

You need Android Studio, and Xcode for the iPhone app. The app runs on Android 8.0 and iOS 18 or newer.

### Android

1. Open this folder in Android Studio.
2. Wait for the Gradle sync to finish.
3. Pick `androidApp` and a device, then press Run.

From a terminal: `./gradlew :androidApp:installDebug`

### iOS

1. Open `iosApp/SteppyFundamental.xcodeproj` in Xcode.
2. Pick an iPhone simulator, then press Run. Xcode builds the shared Kotlin code by itself.
3. For a real iPhone, choose your team under Signing & Capabilities.

## Test it

```
./gradlew :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

These check that every lesson can be finished, every answer matches what the code really prints, every starter fails and every solution passes.

In Xcode, press Cmd + U to walk through the app and keep a screenshot of each screen.

## Release it

1. Open a pull request into `main`. GitHub tests, lints and builds both apps.
2. When every check is green, squash and merge it.
3. GitHub checks everything again, then publishes both apps under [Releases](https://github.com/toufikforyou/SteppyFundamental/releases).

Versions look like `26.12.1.5`: year, month, release number in that month, build number.

To sign every Android release with the same test key, run this once:

```
scripts/test-signing.sh
```

It creates the key outside the project, saves its password in your Mac's Keychain and stores both as GitHub secrets. Without it, releases use the Android debug key, and a new version will not install over the old one.

Apple has no test key for real iPhones. The `.ipa` must be signed with your own Apple ID before you install it.

## Add content

All content lives in `shared/src/commonMain/kotlin/dev/toufikforyou/steppyfundamental/content`.

| To add | Edit |
| --- | --- |
| A lesson | `Lessons.kt` |
| An algorithm | `Algorithms.kt` |
| A problem | `Problems.kt` |
| Text in the app | `Words.kt` |

## Keep secrets out

Signing keys, `local.properties`, `.env` files and Google service files are ignored by git. Keep passwords and API keys in one of those, never in the source.

## Fonts

The Android app uses Anek Bangla and JetBrains Mono, both under the SIL Open Font License. The iOS app uses the system fonts. The licenses are in `licenses`.
