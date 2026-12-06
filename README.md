# android-camera-specs
[![build](https://github.com/amoseui/android-camera-specs/actions/workflows/main.yml/badge.svg?branch=main)](https://github.com/amoseui/android-camera-specs/actions/workflows/main.yml)
[![codecov](https://codecov.io/gh/amoseui/android-camera-specs/branch/main/graph/badge.svg?token=oFpsuksGMc)](https://codecov.io/gh/amoseui/android-camera-specs)

## Build

Use JDK 25, Android SDK Platform 37.2, and Build Tools 37.0.0. Set
`ANDROID_HOME` to the SDK directory, then run the same checks as CI.

```sh
./gradlew build jacocoTestCoverageReport detekt
```

### Optional release crash reporting

Public checkouts and CI build without Firebase configuration. To enable automatic
fatal crash reports, register the Android app `com.amoseui.cameraspecs` in your
Firebase project, place its `google-services.json` at `app/google-services.json`
(ignored by Git), and run `./gradlew :app:assembleRelease`. Only configured
release APKs include the Crashlytics SDK. Debug builds and unit tests run without it.

To check the build without sending a report, inspect the release runtime dependencies.
Expect `firebase-crashlytics:19.4.4` with the configuration file and no match without it.

```sh
./gradlew :app:dependencyInsight --configuration releaseRuntimeClasspath --dependency firebase-crashlytics
```

To verify delivery, use a Firebase test project you are authorized to send reports
to. Install a locally signed release APK for that project on a recent Android
emulator or test device. Open the app and trigger a crash from adb.

```sh
adb shell am crash com.amoseui.cameraspecs
```

Reopen the app with network access so it can upload the report. Check the test
project's Crashlytics dashboard for a new fatal issue for this app version.

## Development

See the [development plan](docs/development-plan.md) for the issue and branch
inventory, the first milestone, and the proposed order of work.
