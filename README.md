# android-camera-specs
[![build](https://github.com/amoseui/android-camera-specs/actions/workflows/main.yml/badge.svg?branch=main)](https://github.com/amoseui/android-camera-specs/actions/workflows/main.yml)
[![codecov](https://codecov.io/gh/amoseui/android-camera-specs/branch/main/graph/badge.svg?token=oFpsuksGMc)](https://codecov.io/gh/amoseui/android-camera-specs)

## Build

Use JDK 25, Android SDK Platform 37.2, and Build Tools 37.0.0. Set
`ANDROID_HOME` to the SDK directory, then run the same checks as CI.

```sh
./gradlew build jacocoTestCoverageReport detekt
```

## Development

See the [development plan](docs/development-plan.md) for the issue and branch
inventory, the first milestone, and the proposed order of work.

For module ownership, tests and pull requests, see [Contributing](CONTRIBUTING.md).
