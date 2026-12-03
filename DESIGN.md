# F5 Tweaker — TE-OS Design System Specification

> Derived from **TE-OS — Design Language** (`Industrial Suite Design System`) and adapted for Android Jetpack Compose mobile ergonomics on Poco F5 (`marble`).

---

## 1. Design Philosophy

F5 Tweaker follows **Tactile Industrial Minimalism** paired with **Structural Grid Brutalism**:

- **Materials:** Brushed anodized aluminum (`#F8F9FC` → `#E1E2E6`) in light mode, matte obsidian (`#111416` → `#323538`) in dark mode, and always-dark OLED telemetry panels (`#111416`).
- **Depth without Blur:** Hierarchy comes from tonal surface stepping and `1.dp` hairline structural borders (`outlineVariant`) rather than drop shadows or glassmorphism (`backdrop-blur` is never used).
- **Tactile Feedback:** Interactive buttons, segmented thumbs, and preset cards use 3D keycap extrusion (`1.dp` border + `3.dp–4.dp` solid bottom lip) that physically depresses (`90ms` damped) paired with a `CLOCK_TICK` haptic detent.
- **Mobile Ergonomics:** Primary interactive controls maintain `44.dp–48.dp` touch targets, `16.dp` page margins, edge-to-edge system bar insets, and a 4-destination `64.dp` bottom navigation bar.

---

## 2. Color Tokens (`app/src/main/java/com/ailab/f5tweaker/theme/Color.kt`, `Theme.kt`)

### Hardware & Semantic Accents

| Token | Hex | Usage |
| :--- | :--- | :--- |
| `TeSignalOrange` | `#FF3D00` | Physical LEDs, active switch tracks, active tab indicator bars, performance mode |
| `TeSignalBlue` | `#3B7DD8` | Balanced profile indicator, display/render icon wells |
| `TeIndustrialYellow` | `#FFC700` | Custom profile telemetry state, warning keycaps |
| `TeSuccess` / `TeSuccessDark` | `#15803D` / `#4ADE80` | Battery/endurance LEDs, Shizuku active LED, network icon well |
| `TeWarning` | `#B45309` | Caution borders |
| `TeInfo` | `#005DB6` | Informational icon accents |

### Light Mode (Anodized Aluminum)

| Role | Token | Hex | Notes |
| :--- | :--- | :--- | :--- |
| Background / Surface | `TeLightBackground` / `TeLightSurface` | `#F8F9FC` | Main canvas |
| Card Surface | `TeLightSurfaceContainerLowest` | `#FFFFFF` | Primary panel cards (`TeOsPanelCard`), top/bottom bar |
| Recessed Track / Footer | `TeLightSurfaceContainerLow` | `#F3F3F7` | Alert modal footer, inactive preset keycaps |
| Icon Well / Track | `TeLightSurfaceContainer` | `#EDEEF1` | Segmented control track, `TeOsIconWell` |
| Disabled Control | `TeLightSurfaceContainerHigh` | `#E7E8EB` | Disabled keycaps |
| Off Switch Track | `TeLightSurfaceContainerHighest` | `#E1E2E6` | Inactive `TeOsHardwareSwitch` track |
| Primary Action | `TeLightPrimary` / `onPrimary` | `#B02700` / `#FFFFFF` | WCAG AA text contrast on primary keycaps & active nav |
| Error / Destructive | `TeLightError` / `TeLightErrorContainer` | `#BA1A1A` / `#FFDAD6` | Joyose caution & Shizuku offline banners |
| Hairline Border | `TeLightOutlineVariant` | `#C5C6CA` | `1.dp` structural borders & dividers |
| Keycap Border | `TeLightOutline` | `#75777A` | Crisp secondary keycap outline |
| Neutral Body / Muted Text | `TeOsTheme.colors.textSecondary` / `textMuted` | `#45474A` / `#5C5E61`–`#75777A` | **Use instead of M3 `onSurfaceVariant` (`#5E3F38`) on neutral surfaces** |

> **Important Light-Mode Rule:** TE-OS maps M3 `surfaceVariant` to `#FFDAD2` and `onSurfaceVariant` to `#5E3F38`. Always use `TeOsTheme.colors.textSecondary` (`#45474A`) and `TeOsTheme.colors.textMuted` (`#75777A`) for neutral descriptions and metadata on aluminum surfaces.

### Dark Mode (Matte Obsidian)

| Role | Token | Hex | Notes |
| :--- | :--- | :--- | :--- |
| Background / Surface | `TeDarkBackground` / `TeDarkSurface` | `#111416` | Main canvas & OLED monitor background |
| Deepest Recessed | `TeDarkSurfaceContainerLowest` | `#0C0E11` | Keycap extrusion lip (`TeKeycapLipNeutralDark`) |
| Card / Chrome Surface | `TeDarkSurfaceContainerLow` | `#191C1E` | Primary panel cards, top/bottom bar, modal body |
| Control Track | `TeDarkSurfaceContainer` | `#1D2022` | Segmented control track, `TeOsIconWell`, modal footer |
| Raised Keycap | `TeDarkSurfaceContainerHigh` | `#282A2D` | Secondary 3D keycap face |
| Off Switch Track | `TeDarkSurfaceContainerHighest` | `#323538` | Inactive `TeOsHardwareSwitch` track |
| Primary Action | `TeDarkPrimary` / `onPrimary` | `#FFB4A2` / `#621100` | High-contrast primary keycap & active nav |
| Hairline Border | `TeDarkOutlineVariant` | `#323538` | `1.dp` structural borders & dividers |
| Keycap Border | `TeDarkOutline` | `#8F9194` | Secondary keycap outline |
| Neutral Body / Muted Text | `TeOsTheme.colors.textSecondary` / `textMuted` | `#C5C6CA` / `#8F9194` | Secondary copy & mono specs |

### 3D Keycap Extrusion Lips

- `TeKeycapLipPrimary`: `#621100`
- `TeKeycapLipNeutralLight`: `#AAABAE` / `TeKeycapLipTertiaryLight`: `#C5C6CA`
- `TeKeycapLipNeutralDark`: `#0C0E11`
- `TeKeycapLipErrorLight`: `#690005` / `TeKeycapLipErrorDark`: `#410002`
- `TeKeycapLipWarning`: `#735800`

---

## 3. Typography & Fonts (`Type.kt`, `app/src/main/res/font/`)

All fonts are bundled as static `.ttf` files in `app/src/main/res/font/` for offline reliability on debloated MIUI/HyperOS builds:

- **Headings & Display (`RedHatTextFontFamily`):** `red_hat_text_{regular,medium,semibold,bold}.ttf`
- **Body & UI Copy (`InstrumentSansFontFamily`):** `instrument_sans_{regular,medium,semibold,bold}.ttf`
- **Technical Readouts, Badges & Keycaps (`RedHatMonoFontFamily`):** `red_hat_mono_{regular,medium,semibold}.ttf` — always configured with `fontFeatureSettings = "tnum"` (tabular numerals).

| Style Token | Font Family | Size / Line Height | Weight | Letter Spacing |
| :--- | :--- | :--- | :--- | :--- |
| `MaterialTheme.typography.displayLarge` | Red Hat Text | `32sp / 36sp` | 500 | `-0.5sp` |
| `MaterialTheme.typography.displayMedium` | Red Hat Text | `28sp / 32sp` | 500 | `-0.25sp` |
| `MaterialTheme.typography.headlineLarge` | Red Hat Text | `28sp / 34sp` | 500 | `-0.25sp` |
| `MaterialTheme.typography.headlineMedium` | Red Hat Text | `22sp / 28sp` | 500 | `0sp` |
| `MaterialTheme.typography.titleLarge` | Red Hat Text | `18sp / 24sp` | 600 | `0sp` |
| `MaterialTheme.typography.titleMedium` | Instrument Sans | `16sp / 22sp` | 600 | `0sp` |
| `MaterialTheme.typography.bodyLarge` | Instrument Sans | `16sp / 24sp` | 400 | `0sp` |
| `MaterialTheme.typography.bodyMedium` | Instrument Sans | `14sp / 20sp` | 400 | `0sp` |
| `MaterialTheme.typography.bodySmall` | Instrument Sans | `13sp / 18sp` | 400 | `0.1sp` |
| `MaterialTheme.typography.labelLarge` | Instrument Sans | `14sp / 20sp` | 600 | `0.1sp` |
| `MaterialTheme.typography.labelMedium` | Red Hat Mono (`tnum`) | `12sp / 16sp` | 500 | `0.4sp` |
| `MaterialTheme.typography.labelSmall` | Red Hat Mono (`tnum`) | `11sp / 14sp` | 500 | `0.5sp` |
| `TeOsTheme.mono.monoMd` | Red Hat Mono (`tnum`) | `13sp / 18sp` | 500 | `0sp` |
| `TeOsTheme.mono.monoSm` | Red Hat Mono (`tnum`) | `11sp / 16sp` | 400 | `0.2sp` |
| `TeOsTheme.mono.monoButton` | Red Hat Mono (`tnum`) | `14sp / 20sp` | 600 | `0.1sp` |
| `TeOsTheme.mono.oledValue` | Red Hat Mono (`tnum`) | `22sp / 28sp` | 500 | `0sp` |

---

## 4. Layout, Spacing, Shapes & Motion

### Spacing Rhythm
- **Base Unit:** `4.dp` (`4.dp`, `8.dp`, `12.dp`, `16.dp`, `20.dp`, `24.dp`, `32.dp`, `48.dp`).
- **Page Margins:** `16.dp` horizontal screen padding, `20.dp` vertical spacing between sections, `16.dp` internal card padding.
- **Touch Targets:** Minimum `44.dp–48.dp` on all buttons, switches, and segmented tabs.

### Shapes (`Shape.kt`)
- `TeOsShapes.Xs` (`2.dp`): Status badges, OLED meter bars, switch grip ridges.
- `TeOsShapes.Sm` (`4.dp`): Recessed `TeOsIconWell`, hardware switches, active segmented keycaps.
- `TeOsShapes.Default` (`6.dp`): `TeOsPanelCard`, `TeOsKeycapButton`, `TeOsSegmentedControl` track, `TeOsOledMonitorCard`, `TeOsAlertBanner`.
- `TeOsShapes.Md` (`8.dp`): `TeOsAlertDialog` modal container.
- `CircleShape`: LED dots only (`TeOsLedDot`).

### Motion & Haptics (`Motion.kt`)
Motion is immediate and mechanically damped — **zero elastic bounce**:
- `MicroFeedbackDurationMs = 90ms` (`CubicBezierEasing(0.2f, 0f, 0f, 1f)`) — 3D keycap depression (`3.dp` `offsetY`).
- `StateChangeDurationMs = 140ms` (`EaseOut`) — Hardware switch slide, OLED meter bar color transitions.
- `SurfaceEnterDurationMs = 220ms` / `SurfaceExitDurationMs = 150ms` — Dialogs and banners.
- Call `view.performTeOsDetent()` (`HapticFeedbackConstants.CLOCK_TICK`) on keycap clicks, segment selections, switch toggles, and bottom tab changes.

---

## 5. Component Inventory (`app/src/main/java/com/ailab/f5tweaker/ui/components/`)

| File | Components | Usage |
| :--- | :--- | :--- |
| `TeOsButtons.kt` | `TeOsKeycapButton`, `TeOsIconKeycap`, `TeOsSelectableKeycapCard` | Primary/Secondary/Tertiary/Destructive/Warning 3D tactile buttons (`4.dp` lip) and preset grid keycaps |
| `TeOsControls.kt` | `TeOsSegmentedControl`, `TeOsHardwareSwitch` | Recessed 3-option profile selector with raised keycap thumb; `52x30.dp` rectangular rocker switch |
| `TeOsSurfaces.kt` | `TeOsPanelCard`, `TeOsHairlineDivider`, `TeOsSectionHeader`, `TeOsSectionFooter`, `TeOsLedDot`, `TeOsStatusBadge`, `TeOsIconWell` | `1.dp` bordered containers, indexed section headers (`01 · TITLE`), LED badges, `36.dp` icon wells |
| `TeOsOledMonitorCard.kt` | `TeOsOledMonitorCard` | Always-dark OLED telemetry readout (`MASTER TELEMETRY`, Hz/toggle counter, 6-bar hardware meter) |
| `TeOsFeedback.kt` | `TeOsAlertBanner`, `TeOsAlertDialog` | Shizuku status/error banner and Joyose destructive confirmation dialog |
| `TeOsBottomBar.kt` | `TeOsBottomBar`, `TeOsBottomNavItem` | `64.dp` 4-destination bottom navigation bar with top Signal Orange active bar |

---

## 6. Iconography & Copy Voice

- **Icons:** Use `Icons.Outlined.*` (and `Icons.AutoMirrored.Outlined.*` where applicable) at `20.dp` inside `TeOsIconWell`, or `22.dp` in `TeOsBottomBar`. Reserve `Icons.Filled.*` strictly for the active destination in `TeOsBottomBar`.
- **Copy Tone:** Direct, technical, specification-grade. No marketing adjectives or casual exclamations.
- **Units & Numbers:** Always uppercase units in `Red Hat Mono` (`60 HZ`, `90 HZ`, `120 HZ`, `0.5X`, `256 MB–384 MB`, `SKIAVK`, `04/10 TOGGLES ON`).
- **Action Labels:** Verb-first outcomes (`Grant Shizuku Access`, `Disable Joyose`, `Keep Enabled`) — never `OK` or `Submit`.

---

## 7. Checklist for Future UI Changes

1. Wrap new screens in `F5TweakerTheme` and read extended tokens via `TeOsTheme.colors` and `TeOsTheme.mono` (never hardcode hex colors or raw `FontFamily`).
2. Use `TeOsPanelCard` + `TeOsHairlineDivider` instead of Material `ElevatedCard` or shadow elevation.
3. Put secondary body text in `TeOsTheme.colors.textSecondary` and mono metadata in `TeOsTheme.colors.textMuted`.
4. Ensure all new interactive targets are at least `44.dp` tall and trigger `view.performTeOsDetent()` on state changes.
5. Include Light and Dark `@Preview` composables for every new screen or reusable component.
