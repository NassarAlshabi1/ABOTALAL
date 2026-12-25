---
name: "abotalal-design"
description: "Design, critique, and refine ABOTALAL / NetCraft Jetpack Compose screens with Arabic RTL polish, semantic light/dark tokens, Dashboard clarity, honest UI states, TalkBack accessibility, and 320dp/fontScale overflow safety."
metadata:
  version: "1.0.0"
  category: "design"
  tags: ["abotalal", "netcraft", "design", "compose", "rtl", "arabic", "dark-mode", "dashboard", "accessibility", "muse-ai"]
  triggers:
    include: ["redesign dashboard", "improve screen design", "abotalal design", "ui critique", "rtl layout fix", "dark mode fix", "abotalal-design", "make screen cleaner"]
    exclude: ["database migration only", "network timeout bug only", "ci yaml only"]
  owners: ["@NassarAlshabi1/ABOTALAL"]
---
# ABOTALAL Design & UX Engineering

## Purpose
Keep every screen in ABOTALAL / NetCraft visually calm, cohesive, honest, accessible, and rock-solid across both Light and Dark themes in Arabic RTL.

## Design System Source of Truth
Always read and reuse these files before inventing values:
- Brand & contrast palette: [`Brand.kt`](../../../app/src/main/java/com/example/ui/theme/Brand.kt)
- Semantic light/dark colors (`netCraftColors()`): [`AppColors.kt`](../../../app/src/main/java/com/example/ui/theme/AppColors.kt)
- Spacing, Radii, Shapes & Elevation: [`DesignTokens.kt`](../../../app/src/main/java/com/example/ui/theme/DesignTokens.kt)
- Typography (`CairoFontFamily`): [`Type.kt`](../../../app/src/main/java/com/example/ui/theme/Type.kt)
- Shared components: [`AppComponents.kt`](../../../app/src/main/java/com/example/ui/components/designsystem/AppComponents.kt)
- Bidi / secret / feedback components: `LtrText.kt`, `SecretTextField.kt`, `Feedback.kt` (`AppFeedback`)

## Non-Negotiable UI Rules
1. **Zero hard-coded `Color(0x...)` inside screens.** Always pair container and foreground tokens (`primaryContainer` + `onPrimaryContainer`, `cardBg` + `textPrimary`, `cardBorder`). Never mix old teal hexes with the active theme palette.
2. **Dark-mode symmetry.** Never accept a light-only color parameter and silently override it only in dark mode. Pass semantic tokens directly so the API contract stays honest in both themes.
3. **Arabic RTL + `LtrText`.** Wrap every IP, port, CIDR, MAC address, username, password, URL, SHA-256 fingerprint, RouterOS version, and numeric ID with `LtrText`.
4. **Honest UI states.** Every data-backed section must explicitly support:
   - Loading (progress indicator, never fake numbers)
   - Empty (clear message + next action)
   - Error (real reason + retry)
   - Disconnected / Stale (visible badge/timestamp instead of invented zeroes)
   - Partial success (report accepted vs. failed counts accurately)
5. **Accessibility & Small-Screen Stress Check:**
   - Touch targets `>= 48.dp` (`Spacing.touchTarget`).
   - Decorative icons paired with visible text must use `contentDescription = null` (prevent TalkBack double-reading).
   - Bounded text uses `maxLines` + `overflow = TextOverflow.Ellipsis`.
   - Must not clip, wrap awkwardly, or push actions off-screen at **width `320dp`** and **`fontScale = 1.3`**.
6. **Motion & Performance:**
   - Never mount `rememberInfiniteTransition` unconditionally at screen root; isolate spinning icons into a conditional child composable shown only while `isRefreshing == true`.
   - Compute derived snapshots (`DashboardSnapshot`, filtering, sorting) in `ViewModel` on `AppDispatchers.default`, never inside root Composable bodies.
   - Keep live chart series (CPU/RAM) in `ViewModel` or ring buffers on one shared time axis without dropping consecutive equal values.
7. **Navigation & Feedback:**
   - Use `AppFeedback` snackbars for operation results (avoid stray system toasts or fake banners).
   - Wire navigation with typed `ShellTab` rather than adding new magic `Int` tab indices.
   - Keep dialogs in a separate `*Dialogs.kt` file when a screen grows beyond ~800–1,000 lines.

## Dashboard Redesign Blueprint
When redesigning `DashboardScreen.kt`:
1. **Compact Header:** Router name/host (`LtrText`), connection status badge, single refresh icon button (`RefreshSpinIcon`).
2. **Primary KPI Grid (2×2):** Flat `cardBg` cards with subtle `cardBorder`, strong tabular value contrast, and concise Arabic labels (showing `"غير متاح"` when unknown).
3. **Calm Quick Actions:** Single prioritized row/grid using paired semantic container/onContainer icon chips (no rainbow pastel clutter).
4. **Live Health & Charts:** Synchronized CPU/RAM charts with clear timestamps and RouterOS v6 security floor banner (`RouterOsSupport.securityWarning`).
5. **Progressive Disclosure:** Move secondary/dense panels (neighbors, card lookup, activity feed, dialogs) into collapsible sections, dedicated tabs, or `DashboardDialogs.kt`.

## Design Review & Verification Output
Before writing code, present:
1. Current visual/structural problems with exact `file:line`.
2. Proposed layout hierarchy + state matrix (loading / empty / error / offline / stale).
3. Planned file split (if >800 lines).
After editing, verify contrast/tokens (`ThemeContrastTest`, `DesignTokensTest`), snapshot tests (Roborazzi if applicable), and `audit_abotalal.py`.
