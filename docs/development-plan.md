# Camera Specs development plan

## Starting point

On 2026-12-06, `main` included the Android 17 build update from #54. The
app lists Camera2 IDs, logical and physical camera types, Camera1 availability,
and Camera2 extension modes. The data module writes a snapshot to Proto
DataStore. The feature module maps it into Compose cards. The schema contains
no device identity, general characteristics, or parent/child relationship.
[Baseline](https://github.com/amoseui/android-camera-specs/commit/2a6bd46f1654f95ae106c8449791b1abde12227b)
· [CI](https://github.com/amoseui/android-camera-specs/actions/runs/47652813460)

## What to carry forward

The tracker contained 18 open and 4 closed issues. The table groups every open
issue by the decision it needs. The four closed issues covered CI (#1), ktlint
(#11), the original CameraX extension check (#13), and a toolchain update
(#20). The current tree uses Spotless with ktlint and implements platform
Camera2 extensions. The historical CameraX check belongs to an older app.
[Issue tracker](https://github.com/amoseui/android-camera-specs/issues?q=is%3Aissue)

| Open issues | Evidence on main | Next decision |
| --- | --- | --- |
| #6 Camera1, #7 Camera2, #19 Camera2 extensions | A legacy flag, ID/type list, and supported extension modes already ship. | Verify enumeration on removable cameras and logical multi-camera devices before adding more properties. |
| #2 Device information, #18 cache build number, #48 store characteristics | The snapshot stores four fields per camera. #2 names model, OS and build ID. #18 also mentions build display and changes to the available keys. | Define device fields separately from cache invalidation. Test reading old snapshots when adding fields. |
| #3 Wireframe, #47 Compose navigation, #52 navigation bar | The current app has one list screen. #45 adds a dependency only. | Start with a list-to-detail interaction. Decide on a navigation bar once there are independent top-level destinations. |
| #8 CameraX, #15 camera permissions | The current manifest requests no camera permission. Draft #16 uses the old CameraX integration. | Identify which extra information needs CameraX or runtime permission and verify the denied path on a device. |
| #31 Multi-module, #22 title | Four modules already exist. #22's body describes a GitHub project experiment. #33 renamed the app. | Review #31's remaining scope and clarify #22 before closing either. |
| #4 Contribution guide and plan, #5 GitHub Pages, #9 icon, #49 open-source licenses | Build instructions, launcher assets and the project license exist. | Document contributions, decide what Pages should publish, and distinguish dependency notices from the project license. |
| #50 Firebase | #51 adds the Google Services plugin and Firebase BOM. | Revisit when a named feature needs a specific Firebase service. |

### PR and branch inventory

All 32 PRs were accounted for. Of these, 29 were merged and three were open.
There were no closed, unmerged PRs. Branch distances below count commits on
each side of the merge base at the audited main commit.
[Pull requests](https://github.com/amoseui/android-camera-specs/pulls?q=is%3Apr)
· [Remote branches](https://github.com/amoseui/android-camera-specs/branches)

| Open PR / remote branch | Behind / ahead | Proposed disposition |
| --- | --- | --- |
| [#16](https://github.com/amoseui/android-camera-specs/pull/16) · `200518-camerax-extensions` | 26 / 1 | Conflicting draft against the old package and restricted CameraX APIs. Retain its front/back extension use case for #8. |
| [#45](https://github.com/amoseui/android-camera-specs/pull/45) · `240207-nav` | 3 / 1 | Mergeable at audit time. Its two added lines reuse the Compose version for Navigation. Select a compatible Navigation version when implementing the first route. |
| [#51](https://github.com/amoseui/android-camera-specs/pull/51) · `240213-firebase` | 2 / 1 | Conflicting build configuration without a Firebase feature. Defer integration. |

The fourth remote branch is `main`. At the start of the audit, the checkout
also had local `main` one commit behind and `261206-update-android-build` at
the original #54 head. Its tree matched the squash merge on remote `main`.

| Merged PRs | What they delivered |
| --- | --- |
| #10, #12, #14, #17, #21 | Original CI, formatting, CameraX prototype and SDK/tool updates |
| #23, #24, #25, #26, #28, #29, #30, #46 | Kotlin/Compose restart, logging, camera cards, types and current single-column layout |
| #32, #33, #34, #35, #36, #37, #40 | App rename, repository tests, module boundaries and naming |
| #38, #39, #41 | Camera2 extension collection and display, Camera1 availability |
| #27, #42, #43, #44, #53, #54 | Quality tooling, CI, documented test skips and build upgrades |

## Delivery order

1. **Device information (#2, selected first).** Show the device model
   (`Build.MODEL`), Android release and API level, and build ID (`Build.ID`)
   above the camera list. These values are available on API 21 and need no
   camera permission or cached data. Keep them visible while cameras load or
   when the list is empty. Verify all three rows against the running device
   in a launch test.

   Implemented and verified locally on an Android 17 QPR2 arm64 emulator.
   The displayed model, OS and build ID matched the emulator's system
   properties, and the camera list remained visible below them.
2. **Reliable camera list.** Preserve the full Camera2 ID string. Limit Camera1
   index matching to valid legacy indices. Add a repository regression with
   numeric and nonnumeric IDs and verify both survive a refresh. Follow up on
   queries for physical-only IDs, unknown extension values, and refreshes on
   recomposition as separate reproducible changes.
3. **A useful Camera2 detail screen.** Pick a camera from the existing list and
   show facing and hardware level. Specify unavailable values and preserve the
   selected string ID through navigation and Back. Verify on an emulator and
   a physical multi-camera device.
4. **Persist a verifiable snapshot.** Extend the proto with stable field
   numbers, define freshness across OS builds and camera connection changes,
   and test upgrade from an existing snapshot.
5. **Broaden coverage where measured.** Compare Camera1, Camera2 and CameraX
   capabilities on real hardware. Add permissions only for operations that
   require them. Finish contribution and license information before publishing.

For each increment, run the affected tests first, then the repository CI
command in the [build instructions](../README.md). Record which SDKs and
hardware were exercised. Keep the three historical PRs available for
comparison until their replacements have been verified.
