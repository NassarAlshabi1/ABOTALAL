#!/usr/bin/env python3
"""Deterministic static engineering audit for ABOTALAL / NetCraft.

Runs with Python stdlib only (no Android SDK required) so AI agents such as
Muse AI can gather exact, reproducible evidence before reviewing or after
fixing code.
"""
from __future__ import annotations

import argparse
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[4]
APP_JAVA = ROOT / "app" / "src" / "main" / "java" / "com" / "example"
UI_DIR = APP_JAVA / "ui"
TEST_DIR = ROOT / "app" / "src" / "test"
SCHEMAS_DIR = ROOT / "app" / "schemas"
REPO_FILE = APP_JAVA / "data" / "repository" / "MikroTikRepository.kt"
DASHBOARD_FILE = UI_DIR / "screens" / "DashboardScreen.kt"
BUILD_APK_YML = ROOT / ".github" / "workflows" / "build-apk.yml"


def iter_kt_files(directory: Path) -> list[Path]:
    if not directory.exists():
        return []
    return sorted(p for p in directory.rglob("*.kt") if p.is_file())


def count_pattern(files: list[Path], pattern: str) -> tuple[int, dict[str, int]]:
    regex = re.compile(pattern)
    total = 0
    per_file: dict[str, int] = {}
    for path in files:
        text = path.read_text(encoding="utf-8", errors="replace")
        hits = len(regex.findall(text))
        if hits:
            total += hits
            per_file[str(path.relative_to(ROOT))] = hits
    return total, dict(sorted(per_file.items(), key=lambda kv: (-kv[1], kv[0])))


def check_red_flags() -> list[dict[str, str]]:
    flags: list[dict[str, str]] = []

    if BUILD_APK_YML.exists():
        text = BUILD_APK_YML.read_text(encoding="utf-8", errors="replace")
        if re.search(r'branches:\s*\[\s*["\']?\*\*["\']?\s*\]', text) and "gh release create" in text:
            flags.append({
                "severity": "P1",
                "id": "ci-release-on-all-branches",
                "file": ".github/workflows/build-apk.yml",
                "detail": "Triggers signed APK release publication on push to all branches (**).",
            })
        if "KIYARA_API_KEY" in text:
            flags.append({
                "severity": "P2",
                "id": "ci-dead-secret",
                "file": ".github/workflows/build-apk.yml",
                "detail": "Passes KIYARA_API_KEY env var despite unused embedded provider keys.",
            })

    radius_client = APP_JAVA / "data" / "radius" / "RadiusCloudClient.kt"
    if radius_client.exists():
        text = radius_client.read_text(encoding="utf-8", errors="replace")
        if "followRedirects(false)" not in text or "followSslRedirects(false)" not in text:
            flags.append({
                "severity": "P1",
                "id": "radius-redirects-enabled",
                "file": "app/src/main/java/com/example/data/radius/RadiusCloudClient.kt",
                "detail": "Admin-token OkHttp client does not explicitly disable HTTP/SSL redirects.",
            })
        nsc = ROOT / "app" / "src" / "main" / "res" / "xml" / "network_security_config.xml"
        # Only code counts: a comment explaining why ::1 is rejected
        # must not read as allowing it.
        code = "\n".join(
            line for line in text.splitlines()
            if not line.strip().startswith("//")
        )
        if '"::1"' in code and nsc.exists() and "::1" not in nsc.read_text(encoding="utf-8", errors="replace"):
            flags.append({
                "severity": "P2",
                "id": "radius-ipv6-loopback-mismatch",
                "file": "app/src/main/java/com/example/data/radius/RadiusCloudClient.kt",
                "detail": "normalizeBaseUrl allows ::1 loopback, but network_security_config.xml omits ::1.",
            })

    support_file = APP_JAVA / "core" / "routeros" / "RouterOsSupport.kt"
    if support_file.exists():
        text = support_file.read_text(encoding="utf-8", errors="replace")
        target = re.search(r'TARGET_VERSION\s*:\s*String\s*=\s*"([^"]+)"', text)
        sec_min = re.search(r'SECURITY_MIN_VERSION\s*:\s*String\s*=\s*"([^"]+)"', text)
        if target and sec_min:
            t_parts = tuple(int(x) for x in target.group(1).split(".") if x.isdigit())
            s_parts = tuple(int(x) for x in sec_min.group(1).split(".") if x.isdigit())
            if t_parts and s_parts and t_parts < s_parts:
                flags.append({
                    "severity": "P2",
                    "id": "routeros-target-below-security-floor",
                    "file": "app/src/main/java/com/example/core/routeros/RouterOsSupport.kt",
                    "detail": f"TARGET_VERSION ({target.group(1)}) is below SECURITY_MIN_VERSION ({sec_min.group(1)}).",
                })

    l2tp_logger = APP_JAVA / "l2tp" / "L2tpLogger.kt"
    if l2tp_logger.exists():
        text = l2tp_logger.read_text(encoding="utf-8", errors="replace")
        if "if (!isEnabled(level)) return" not in text:
            flags.append({
                "severity": "P1",
                "id": "l2tp-logger-unguarded",
                "file": "app/src/main/java/com/example/l2tp/L2tpLogger.kt",
                "detail": "L2tpLogger.log() does not enforce isEnabled(level).",
            })

    schema_jsons = list(SCHEMAS_DIR.rglob("*.json")) if SCHEMAS_DIR.exists() else []
    if not schema_jsons:
        flags.append({
            "severity": "P2",
            "id": "missing-room-schemas",
            "file": "app/schemas/",
            "detail": "No exported Room JSON schema files committed.",
        })

    lockfiles = list(ROOT.glob("gradle.lockfile")) + list(ROOT.glob("*/gradle.lockfile"))
    if not lockfiles:
        flags.append({
            "severity": "P2",
            "id": "missing-gradle-lockfiles",
            "file": "build.gradle.kts",
            "detail": "No gradle.lockfile files committed; dependency locking is inactive.",
        })

    return flags


def run_audit() -> dict[str, object]:
    app_files = iter_kt_files(APP_JAVA)
    ui_files = iter_kt_files(UI_DIR)
    test_files = iter_kt_files(TEST_DIR)
    repo_files = [REPO_FILE] if REPO_FILE.exists() else []
    dashboard_files = [DASHBOARD_FILE] if DASHBOARD_FILE.exists() else []

    total_lines = sum(len(p.read_text(encoding="utf-8", errors="replace").splitlines()) for p in app_files)
    largest_files = sorted(
        (
            (len(p.read_text(encoding="utf-8", errors="replace").splitlines()), str(p.relative_to(ROOT)))
            for p in app_files
        ),
        reverse=True,
    )[:10]

    color_ui_total, color_ui_files = count_pattern(ui_files, r"Color\(0x")
    color_dash_total, _ = count_pattern(dashboard_files, r"Color\(0x")
    collect_raw_total, collect_raw_files = count_pattern(ui_files, r"\.collectAsState\(")
    repo_leak_total, repo_leak_files = count_pattern(ui_files, r"viewModel\.repository\.")
    disp_ui_total, disp_ui_files = count_pattern(ui_files, r"\bDispatchers\.(IO|Default|Main)\b")
    disp_repo_total, _ = count_pattern(repo_files, r"\bDispatchers\.(IO|Default|Main)\b")
    bang_bang_total, bang_bang_files = count_pattern(app_files, r"!!")
    empty_catch_total, empty_catch_files = count_pattern(app_files, r"catch\s*\([^)]*\)\s*\{\s*\}")
    dash_int_nav_total, _ = count_pattern(dashboard_files, r"navigateToTab\(\d+\)")
    saved_state_total, _ = count_pattern(app_files, r"\bSavedStateHandle\b")
    global_scope_total, _ = count_pattern(app_files, r"\bGlobalScope\b")
    run_blocking_total, _ = count_pattern(app_files, r"\brunBlocking\b")
    print_stack_total, _ = count_pattern(app_files, r"\.printStackTrace\(")
    test_annotations_total, _ = count_pattern(test_files, r"@Test\b")

    return {
        "metrics": {
            "app_kotlin_lines": total_lines,
            "app_kotlin_files": len(app_files),
            "unit_test_files": len(test_files),
            "unit_test_annotations": test_annotations_total,
            "color_hex_in_ui": color_ui_total,
            "color_hex_in_dashboard": color_dash_total,
            "raw_collectAsState_in_ui": collect_raw_total,
            "viewModel_repository_leaks_in_ui": repo_leak_total,
            "raw_dispatchers_in_ui": disp_ui_total,
            "raw_dispatchers_in_repository": disp_repo_total,
            "dashboard_magic_int_nav": dash_int_nav_total,
            "saved_state_handle_refs": saved_state_total,
            "non_null_assertions": bang_bang_total,
            "empty_catch_blocks": empty_catch_total,
            "global_scope": global_scope_total,
            "run_blocking": run_blocking_total,
            "print_stack_trace": print_stack_total,
        },
        "top_hotspots": {
            "largest_files": [{"lines": n, "file": f} for n, f in largest_files],
            "color_hex_in_ui": dict(list(color_ui_files.items())[:10]),
            "raw_collectAsState_in_ui": collect_raw_files,
            "viewModel_repository_leaks_in_ui": repo_leak_files,
            "raw_dispatchers_in_ui": disp_ui_files,
            "non_null_assertions": dict(list(bang_bang_files.items())[:10]),
            "empty_catch_blocks": empty_catch_files,
        },
        "red_flags": check_red_flags() + (
            [{
                "severity": "P2",
                "id": "empty-catch-above-baseline",
                "file": "app/src/main/java",
                "detail": f"Empty catch blocks {empty_catch_total} exceed the audited baseline 26; justify each new one or handle the error.",
            }] if empty_catch_total > 26 else []
        ) + (
            [{
                "severity": "P2",
                "id": "non-null-assertions-returned",
                "file": "app/src/main/java",
                "detail": f"{bang_bang_total} !! sites; the audited baseline is zero.",
            }] if bang_bang_total > 0 else []
        ),
    }


def print_text(report: dict[str, object]) -> None:
    metrics = report["metrics"]
    hotspots = report["top_hotspots"]
    flags = report["red_flags"]

    print("=== ABOTALAL Static Engineering Audit ===")
    for key, value in metrics.items():
        print(f"{key}: {value}")

    print("\n=== Red Flags ===")
    if not flags:
        print("None")
    else:
        for flag in flags:
            print(f"[{flag['severity']}] {flag['id']} ({flag['file']}): {flag['detail']}")

    print("\n=== Largest Files (Top 10) ===")
    for item in hotspots["largest_files"]:
        print(f"{item['lines']:6d}  {item['file']}")

    if hotspots["color_hex_in_ui"]:
        print("\n=== Hard-coded Color(0x...) in ui/ (Top 10) ===")
        for file_path, hits in hotspots["color_hex_in_ui"].items():
            print(f"{hits:4d}  {file_path}")

    if hotspots["empty_catch_blocks"]:
        print("\n=== Empty catch blocks ===")
        for file_path, hits in hotspots["empty_catch_blocks"].items():
            print(f"{hits:4d}  {file_path}")


def main() -> int:
    parser = argparse.ArgumentParser(description="Run deterministic static checks on ABOTALAL.")
    parser.add_argument("--json", action="store_true", help="Emit JSON output.")
    args = parser.parse_args()
    report = run_audit()
    if args.json:
        print(json.dumps(report, indent=2, ensure_ascii=False))
    else:
        print_text(report)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
