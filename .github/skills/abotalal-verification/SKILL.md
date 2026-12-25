---
name: "abotalal-verification"
description: "Verify fixes and pull requests on ABOTALAL / NetCraft with deterministic static audits, regression tests, Gradle gates, and hostile diff review."
metadata:
  version: "1.0.0"
  category: "verification"
  tags: ["abotalal", "netcraft", "verification", "testing", "lint", "regression", "ci", "muse-ai"]
  triggers:
    include: ["verify fix", "run verification", "check diff", "hostile review", "regression check", "pre-merge check", "abotalal-verification", "audit script"]
    exclude: ["visual mockup only"]
  owners: ["@NassarAlshabi1/ABOTALAL"]
---
# ABOTALAL Verification & Quality Gates

## Purpose
Ensure every change in ABOTALAL / NetCraft is minimal, proven by a real test, free of architectural/security regressions, and honestly reported.

## Step 1 — Run the Deterministic Static Audit
Always run from the repository root (works even without the Android SDK):
```bash
python3 .github/skills/abotalal-verification/scripts/audit_abotalal.py
```
Optional JSON output for tracking deltas between commits:
```bash
python3 .github/skills/abotalal-verification/scripts/audit_abotalal.py --json
```
Compare against the baseline before your edit. **Zero regressions allowed** in:
- `collectAsState(` in `ui/` (must stay `0`)
- `viewModel.repository.` in `ui/` (must stay `0`)
- `Dispatchers.` in `ui/` and `MikroTikRepository.kt` (must stay `0`)
- `GlobalScope`, `runBlocking`, `printStackTrace` (must stay `0`)
- Hard-coded `Color(0x...)` in `DashboardScreen.kt` (must stay `0`) and total in `ui/` (must not increase)
- `OkHttpClient` builders carrying credentials without `followRedirects(false)` / `followSslRedirects(false)`

## Step 2 — Write Targeted Proof Tests
Every bug fix needs a test that **would have failed before the fix**:
- Security / HTTP / URL rules: JVM/Robolectric unit test (e.g., `RadiusCloudClientTest`, `HttpClientsTest`).
- Legacy API 24–28 file paths: assert output directory is inside `file_paths.xml` root (`Download/NetCraft/`).
- Room converters / migrations: round-trip JSON + legacy CSV + empty/corrupt inputs.
- Theme / tokens / contrast: `ThemeContrastTest`, `DesignTokensTest`.
- Navigation / `ShellTab`: `ShellTabTest`.
- Pure presentation / snapshot logic: `DashboardSnapshotTest`, `DashboardPresentationTest`.
- RouterOS commands: mock success, `!trap`, permission denied, timeout (especially verifying mutation commands are **not** retried).

Never delete, weaken, or skip an existing test just to make a build pass.

## Step 3 — Run Repository Verification Gates
Run all gates available in the environment:
```bash
./gradlew :app:testDebugUnitTest --stacktrace
./gradlew :l2tp-core:test --stacktrace
./gradlew :app:lintDebug --stacktrace
git diff --check
```
**Honesty Rule:** If the Android SDK, emulator, or Gradle cache is unavailable in the current environment, report the exact command that could not run and why. Never claim tests or lint passed without real execution output.

## Step 4 — Hostile Self-Critique of `git diff`
Before finalizing any change, review `git diff` adversarially:
1. **Scope check:** Are there any unrelated edits, formatting churn, or unrequested refactors?
2. **Edge cases:** What happens on Android 7–9 (API 24–28), low-RAM phones, `320dp` width, `fontScale = 1.3`, offline/slow network, empty router reply, HTML `502`/`503` reply, or process death?
3. **RouterOS v6 safety:** Did any command word, timeout retry, or mutation guard change?
4. **Concurrency:** Could a `catch (e: Exception)` swallow `CancellationException`? Could `close()` deadlock where `abort()` is needed?
5. **Secrets & UI honesty:** Any secret logged or stored in `rememberSaveable`? Any fake fallback value or premature success toast?

## Final Verdict Format
Close every verification report with:
- Exact gate results (`PASS` / `FAIL` / `SKIPPED (reason)`)
- `git diff --stat`
- Audit metric delta (`before -> after`)
- Verdict: **`[READY TO MERGE]`** or **`[NEEDS CHANGES]`** with exact blockers.
