# AGENTS.md — ABOTALAL (NetCraft) Engineering Contract

This file defines how AI coding agents (including **Meta Muse AI**) must analyze, design, verify, and modify code in this repository.

## Project Facts
- **App / Repo:** ABOTALAL / NetCraft (Android, Kotlin 2.2, Jetpack Compose, Material 3, Room v16, OkHttp, WorkManager, Roborazzi).
- **Modules:** `:app` (`app/src/main/java/com/example/...`, `applicationId = "com.marina.flutter"`) and `:l2tp-core` (pure Kotlin JVM VPN stack).
- **RouterOS Scope:** **v6.x only** (`RouterOsSupport.kt`). Never add REST/HTTP router paths or unguarded v7 commands.
- **Primary Language & Direction:** Arabic (`RTL`) UI with `CairoFontFamily`. Technical values (IPs, ports, MACs, usernames, passwords, URLs, versions, fingerprints) **must** use `LtrText`.

## Mandatory Operating Rules
1. **Separate Review from Fix.** When asked to inspect/audit, stay strictly read-only until the user approves specific items.
2. **Evidence Only — Zero Speculation.** Every finding requires `path/to/file.kt:line`, the exact code excerpt, the concrete failure scenario, and a verification check. Always read the callee before claiming a bug in a caller.
3. **Never Trust Stale Docs Blindly.** Cross-check `docs/*.md` and comments against actual source code; report any drift explicitly.
4. **Minimal Surgical Diffs.** Fix only the requested items. Do not refactor unrelated files, rename packages, or silently change RouterOS v6 behavior.
5. **Respect Repository Seams:**
   - Coroutines: use `AppDispatchers` (`io` / `main` / `default`), never hard-coded `Dispatchers.*`.
   - HTTP: derive from `HttpClients.base.newBuilder()`, enforce streaming byte caps with `HttpClients.readBodyCapped(...)`, and set `.followRedirects(false).followSslRedirects(false)` on any client carrying credentials/tokens.
   - Flow collection: `collectAsStateWithLifecycle()` only (never raw `collectAsState()`).
   - ViewModel boundary: `MikroTikViewModel.repository` stays `private`. UI must never call repositories or run blocking I/O directly.
   - Navigation: prefer typed `ShellTab` with `SavedStateHandle` (avoid adding new raw `Int` tab indices).
   - Secrets & Crypto: `CryptoManager.encrypt` / `decryptStrict` only; never persist plaintext fallbacks; `SecretTextField` for credentials; never log secrets or tokens.
   - Theme & Honest UI: use `netCraftColors()` / `Brand` / `Spacing` / `Radii`; never invent fake counts, currency, badges, or optimistic success states before real verification/save succeeds.
6. **Mandatory Verification Gates** after every code change:
   - `python3 .github/skills/abotalal-verification/scripts/audit_abotalal.py`
   - `./gradlew :app:testDebugUnitTest --stacktrace`
   - `./gradlew :l2tp-core:test --stacktrace`
   - `./gradlew :app:lintDebug --stacktrace`
   - Add a focused unit/Robolectric test that proves the bug is fixed and prevents regression.

## Project-Specific Skills (Use These First)
- **Analysis (Review, Security, Concurrency, DB, RouterOS):** [`.github/skills/abotalal-analysis/SKILL.md`](.github/skills/abotalal-analysis/SKILL.md)
- **Verification (Static Audit, Tests, Lint, CI, Hostile Diff Review):** [`.github/skills/abotalal-verification/SKILL.md`](.github/skills/abotalal-verification/SKILL.md)
- **Design (Arabic RTL, Theme Tokens, Dashboard, Accessibility, Honest UI):** [`.github/skills/abotalal-design/SKILL.md`](.github/skills/abotalal-design/SKILL.md)
- **Master Copy-Paste Prompt for Muse AI:** [`prompts/muse-ai-engineering-prompt.md`](prompts/muse-ai-engineering-prompt.md)

Upstream generic Android skills also live in `.github/skills/android-*` (see `.github/skills/README.md`).
