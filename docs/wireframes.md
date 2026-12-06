# Camera list and detail

The list helps someone identify a camera on their device. Selecting a card
opens the characteristics for that exact camera ID. These sketches describe
the list and detail flow in [#45](https://github.com/amoseui/android-camera-specs/pull/45).
Values are illustrative.

```text
Camera Specs
──────────────────────────────
Model: Example phone
OS: Android 17 (API 37)
Build ID: EXAMPLE.001

┌────────────────────────────┐
│ Camera ID 0        Logical │
│ Camera1: true              │
│ HDR   Night                │
└────────────────────────────┘
┌────────────────────────────┐
│ Camera ID usb-front        │
│ Normal                     │
│ Camera1: false             │
└────────────────────────────┘
```

```text
←  Camera details
──────────────────────────────
Camera ID usb-front

Lens facing: External
Hardware level: Unavailable
```

- Keep the selected Camera2 ID intact, including letters and punctuation.
- Display each characteristic independently. A missing hardware level can
  appear alongside a known lens direction.
- Keep the selection on rotation. System Back and the top-bar Up button
  return to the previous list position.
