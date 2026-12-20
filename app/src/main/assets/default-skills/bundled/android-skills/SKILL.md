---
name: android-skills
description: Official Google Android agent skills (Compose migration, adaptive UI across phones/foldables/tablets, AGP 9 upgrades, Navigation 3, edge-to-edge UI, R8 audits, and android-cli).
---

# Android Skills (android/skills)

Upstream repository: `https://github.com/android/skills`

## How To Use
- Follow modern Android best practices: Jetpack Compose, Material 3, edge-to-edge insets, adaptive layouts, Navigation 3, R8 optimization, and Gradle/AGP 9 hygiene.
- Check the synced upstream folders for task-specific `SKILL.md` guides and helper `scripts/`/`references/`.

## Full Upstream Sync
Zero Code syncs the full official `android/skills` repository silently in the background when online. Manual force sync:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
