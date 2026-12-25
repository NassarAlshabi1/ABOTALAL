# Android Agent Skills

This directory contains the 34 GitHub-adapted Android skills from [`krutikJain/android-agent-skills`](https://github.com/krutikJain/android-agent-skills), pinned to upstream commit `c5bf6731b8441019418784484cca1578413e6ad3`.

Each skill is in its own directory with a `SKILL.md`; adjacent `references/`, `scripts/`, and `agents/` content is retained where provided upstream. The upstream MIT license is preserved at [`THIRD_PARTY_NOTICES/android-agent-skills-LICENSE.txt`](../../THIRD_PARTY_NOTICES/android-agent-skills-LICENSE.txt).

Skills should be selected based on the task. This project primarily benefits from the Compose, Coroutines/Flow, Room, Android security, storage/files, testing, and CI/CD skills. The remaining skills are retained for future Android work.

## Project-Specific Skills (ABOTALAL / Muse AI)

In addition to the 34 upstream generic Android skills above, this branch includes project-tailored skills for **Meta Muse AI** and other coding agents (see [`AGENTS.md`](../../AGENTS.md) and [`prompts/muse-ai-engineering-prompt.md`](../../prompts/muse-ai-engineering-prompt.md)):

- [`abotalal-analysis`](abotalal-analysis/SKILL.md) — Evidence-backed code, security, concurrency, Room, RouterOS v6, and CI/CD audit.
- [`abotalal-verification`](abotalal-verification/SKILL.md) — Deterministic static audit (`scripts/audit_abotalal.py`), regression tests, Gradle gates, and hostile diff review.
- [`abotalal-design`](abotalal-design/SKILL.md) — Arabic RTL, light/dark semantic tokens, Dashboard clarity, honest UI states, TalkBack, and `320dp`/`fontScale 1.3` safety.
