# Third-party notices — liquid glass integration

The Android liquid-glass renderer in `shared/src/androidMain/kotlin/com/vyro/shared/ui/glass/backdrop/` contains source adapted from the following projects:

- **Kyant0/backdrop v2.0.0** — https://github.com/Kyant0/backdrop
  Copyright 2025 Kyant0. Licensed under the Apache License, Version 2.0.
- **Kyant0/AndroidLiquidGlass (kmp branch)** — https://github.com/Kyant0/AndroidLiquidGlass
  Copyright 2025 Kyant0. Licensed under the Apache License, Version 2.0. The catalog button, toggle, slider, and navigation samples were adapted and their package/import paths updated.
- **Convx project additions** — the files that retain Convx GPL-3.0 headers, including backdrop pooling/freeze/static-region helpers and selected catalog utilities, remain under the GNU General Public License v3.0. Their original notices are preserved in the source files.

The copied source has been package-renamed to `com.vyro.shared.ui.glass.backdrop` and adapted to VYRO's source-set layout. `NavTransitionFreeze.kt` was intentionally not imported because it depends on Convx's navigation implementation.

The VYRO project remains under the license in the root `LICENSE` file.
