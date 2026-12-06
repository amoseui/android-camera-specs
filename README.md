# android-camera-specs
[![build](https://github.com/amoseui/android-camera-specs/actions/workflows/main.yml/badge.svg?branch=main)](https://github.com/amoseui/android-camera-specs/actions/workflows/main.yml)
[![codecov](https://codecov.io/gh/amoseui/android-camera-specs/branch/main/graph/badge.svg?token=oFpsuksGMc)](https://codecov.io/gh/amoseui/android-camera-specs)

## Build

Use JDK 25, Android SDK Platform 37.2, and Build Tools 37.0.0. Set
`ANDROID_HOME` to the SDK directory, then run the same checks as CI.

```sh
./gradlew build jacocoTestCoverageReport detekt
```
