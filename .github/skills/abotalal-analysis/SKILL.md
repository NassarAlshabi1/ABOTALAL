---
name: "abotalal-analysis"
description: "Perform deep, evidence-backed engineering audits of ABOTALAL / NetCraft (Android, Kotlin, Compose, Room, OkHttp, RouterOS v6, RADIUS cloud, CI/CD) without speculation or false positives."
metadata:
  version: "1.0.0"
  category: "analysis"
  tags: ["abotalal", "netcraft", "audit", "security", "routeros-v6", "room", "concurrency", "architecture", "muse-ai"]
  triggers:
    include: ["audit abotalal", "review netcraft", "deep code review", "security audit", "find bugs", "analyze branch", "check regressions", "abotalal-analysis"]
    exclude: ["simple typo fix only", "visual restyle only without audit"]
  owners: ["@NassarAlshabi1/ABOTALAL"]
---
# ABOTALAL Engineering Analysis

## Purpose
Produce senior-level, **zero-hallucination** engineering review reports grounded in exact source lines and callee verification — strictly read-only until the user approves specific fixes.

## Mandatory Pre-Flight
1. Read [`AGENTS.md`](../../../AGENTS.md) and confirm the active branch + commit (`git rev-parse --short HEAD`).
2. Run the deterministic audit script first:
   ```bash
   python3 .github/skills/abotalal-verification/scripts/audit_abotalal.py
   ```
3. If a previous review exists (e.g. `PROJECT_REVIEW_AR.md`), diff from its reviewed commit to `HEAD` and track every prior item as `FIXED`, `PARTIAL`, `OPEN`, or `REGRESSED`.

## Severity Rubric
- **P0 (Critical):** Active secret leak, remote compromise, silent data loss/corruption on common paths, guaranteed launch crash.
- **P1 (High):** Deterministic crash on supported APIs (24–36), OOM risk in migrations/network, credential-bearing redirects, CI publishing releases from feature branches, broken coroutine cancellation, idle 60fps animation drain.
- **P2 (Medium):** Partial-save before validation, doc-vs-code drift, non-lifecycle Flow collection, magic tab indices, inconsistent internal constants, God-file growth, missing baselines (`app/schemas/*.json`, `gradle.lockfile`).
- **P3 (Low):** Minor redundancy, small hard-coded color regressions, naming polish, unused commented dependencies.

## Layer-by-Layer Audit Checklist

### 1. Security, Privacy & Networking
- **HTTP clients:** Derived from `HttpClients.base.newBuilder()`? Enforces `HttpClients.readBodyCapped(...)`? Sets `.followRedirects(false).followSslRedirects(false)` on every client sending `Authorization`, API keys, or bot tokens?
- **URL validation & Network Security Config:** Does `normalizeBaseUrl` match `app/src/main/res/xml/network_security_config.xml` (e.g., `localhost`, `127.0.0.1`, `::1`)? Does it check `uri.host`, `userInfo`, `query`, `fragment`?
- **HTTP error handling order:** Check `code !in 200..299` carefully when the server returns HTML (e.g. Cloudflare 502/503) so the user gets a clear HTTP error message instead of JSON parse failure.
- **Crypto & secrets:** Uses `CryptoManager.encrypt` / `decryptStrict`? No plaintext fallback on save? `remember` (not `rememberSaveable`) for live secret inputs? `SecureRandom` for generated credentials?
- **TLS & RouterOS API:** `RouterOsTls` pins confirmed with `.commit()`? `MikroTikNativeApi` never retries `isMutationCommand` on `SocketTimeoutException`? Streaming cap in `readSentence()`? `abort()` remains lock-free (never confuses `close()` vs `abort()` on cancellation)?
- **WebView & FileProvider:** `VoucherHtmlWebView` keeps JS disabled, CSP `default-src 'none'`, HTML escaping, and request interception. Every `FileProvider.getUriForFile(...)` target matches `app/src/main/res/xml/file_paths.xml` across **API 24–36**.
- **Logging & Backup:** `L2tpLogger.log` guards itself with `isEnabled(level)`. `backup_rules.xml` and `data_extraction_rules.xml` exclude databases and secret preferences.

### 2. Concurrency & Error Handling
- Every `suspend` function catching `Exception` rethrows `CancellationException`.
- No raw `Dispatchers.IO/Default/Main` inside `ui/` or `MikroTikRepository` (must use `AppDispatchers`).
- No `GlobalScope`, `runBlocking`, or `printStackTrace()`.
- Check synchronous `.commit()` calls — confirm they do not run unexpectedly on the Main thread.
- Track empty `catch` blocks and `!!` non-null assertions (especially in mutation/batch/financial paths).

### 3. Database & Persistence
- Room `exportSchema = true` on both `AppDatabase` and `DesignDatabase`, with JSON schemas committed in `app/schemas/`.
- Migrations stream rows instead of buffering whole tables into memory (`MutableList<MutableMap<...>>`).
- `TypeConverter`s use JSON (not fragile CSV `split(",")`), keeping backward compatibility for legacy rows.

### 4. Architecture, State & RouterOS v6 Honesty
- `MikroTikViewModel.repository` stays `private`. No `I/O` calls inside Composables.
- `collectAsStateWithLifecycle()` everywhere; check `SavedStateHandle` usage and `ShellTab` migration (no new raw `Int` tab indices).
- **Honest UI / State:** No fabricated counts, currency, badges, temperatures, or optimistic "success" messages before real router verification or persistent save completes.
- **RouterOS v6 scope:** Check `RouterOsSupport.kt` consistency (`TARGET_VERSION` vs `SECURITY_MIN_VERSION`). Confirm v7 branches stay gated and no REST/HTTP router path exists.
- Flag God files (>1,000 lines) and whether changes made them larger or extracted clean units.

### 5. Build, ProGuard & CI/CD
- `.github/workflows/build-apk.yml`: verify release signing/publishing is restricted to release tags or explicit manual trigger — never `push: branches: ["**"]`. Check for dead secret env vars.
- `.github/workflows/ci.yml`: verify unit tests, `:l2tp-core:test`, and `lintDebug` run cleanly; track whether `generate-baselines` outputs are committed.
- `app/proguard-rules.pro`: verify no stale comments or blanket `-keep` rules defeating R8 shrinking.

### 6. Compose Performance & Accessibility (Quick Check)
Hand off full visual/UX redesigns to `abotalal-design`, but always flag:
- Unconditional `rememberInfiniteTransition` running while idle.
- Heavy list `map`/`associate` running on the Main thread inside root Composables.
- Chart series dropping consecutive equal values or drifting out of sync across missing fields.
- Missing `LtrText` on technical tokens, TalkBack double-announcements, and `Color(0x...)` regressions.

## False-Positive Prevention Rule
Before reporting **any** issue:
1. Open the callee / helper / XML file it relies on.
2. Confirm the bug is actually reachable in production on supported versions (`minSdk = 24`, `targetSdk = 36`, RouterOS v6).
3. Include the exact snippet proving the claim.

## Output Format
1. Executive summary + current quantitative metrics (from `audit_abotalal.py`).
2. Delta verification table vs. prior review (if applicable).
3. Findings sorted `P0 → P3` with `path:line`, snippet, failure scenario, minimal fix, and required test.
4. **"Verified Clean"** list showing areas inspected with no issues found.
5. Do **not** edit source files unless explicitly asked to fix specific IDs.
