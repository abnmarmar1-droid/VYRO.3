# VYRO liquid-glass integration

This change brings Convx's reusable backdrop renderer into VYRO without replacing VYRO's player, navigation, data, or app identity.

## What is included

- Android source port of the Kyant0 backdrop renderer: blur, vibrancy, lens refraction, highlights, shadows, backdrop layers, and helper modifiers.
- Catalog primitives retained for reuse: `LiquidButton`, `LiquidToggle`, `LiquidSlider`, and liquid bottom tabs.
- A VYRO common API in `shared/src/commonMain/kotlin/com/vyro/shared/ui/glass/GlassBackdrop.kt`.
- Android implementation in `shared/src/androidMain/kotlin/com/vyro/shared/ui/glass/GlassBackdrop.android.kt`.
- Desktop/iOS Skiko fallback in `shared/src/skikoMain/kotlin/com/vyro/shared/ui/glass/GlassBackdrop.skiko.kt`.
- The floating navigation pill now samples the page behind it and draws a translucent blurred/refractive surface on supported Android versions.
- Softer theme surface fills, refined switch colors, and a glass rim on the shared modal bottom sheet. Existing VYRO icon-button wrappers, player controls, player artwork backgrounds, and card borders were kept.

## Android API levels

The backdrop bridge checks platform support at runtime. RenderEffect blur is used on Android 12+ (API 31+); runtime-shader lens refraction is used on Android 13+ (API 33+). Older Android versions keep a translucent tinted surface and edge highlight instead of invoking unavailable APIs. The VYRO Android minimum remains unchanged.

## Main integration points

- `AdaptiveNavigationScaffold.kt` creates the backdrop state and marks the screen content as its source.
- `FloatingNavigationBar.kt` draws the floating pill with `liquidGlassSurface(...)`.
- `GlassTheme.kt`, `ExpressiveSwitch.kt`, and `ModalBottomSheet.kt` refine the existing app-wide glass styling.

## Build note

The source archive was statically checked, but a Gradle build could not be run in the editing environment: the required Gradle 9.9.2 distribution was not cached and network access was unavailable; the project also requests JDK 25, while the available runtime was JDK 21. Run the project's Android compile task on a machine with the project's required JDK and Android SDK before release.
