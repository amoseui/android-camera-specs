# Contributing to Camera Specs

Use the [development plan](docs/development-plan.md) to find an area of work.
Before starting, check the [open issues](https://github.com/amoseui/android-camera-specs/issues)
and [open pull requests](https://github.com/amoseui/android-camera-specs/pulls)
for existing work on the same behavior.

## Make a change

1. Start a branch from the current `main`. Use the [build instructions](README.md#build)
   to set up the Android SDK and JDK.
2. Put platform camera queries and their repository tests in `:data:camera2`.
   Camera cards and display logic live in `:feature:cameraid`. The app module
   hosts the activity and end-to-end UI tests.
3. Add a regression test for the behavior you change. Robolectric can exercise
   multiple Android releases and synthetic camera IDs. For vendor-specific
   camera features, record the device, API level and what you observed.
4. Run the [CI checks](README.md#build). For changes to the launch screen or
   navigation, also run `./gradlew :app:connectedDebugAndroidTest` with an
   emulator or Android device connected.

## Open a pull request

Use an English title and short bullets for the change and its test results.
Reference the issue, list any hardware-dependent behavior that still needs
verification, and link the base PR if your branch depends on another change.
For list or detail UI changes, see the [screen wireframes](docs/wireframes.md).
