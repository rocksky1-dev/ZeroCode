---
name: watch
description: Inspect and analyze reference videos frame-by-frame to check motion, pacing, visual consistency, lighting, clipping, and render quality.
---

# Watch (bradautomates/claude-video)

Upstream repository: `https://github.com/bradautomates/claude-video`
Skill folder in repo: `skills/watch/`

## Core Workflow
- Extract contact sheets or key frames from a reference or rendered video to verify visual framing, pacing, transitions, and animation bugs before final export.
- Compare rendered frames directly against reference frames in a critique pass to catch clipping, broken lighting, or missing elements.

## Full Upstream Sync
Zero Code syncs the full upstream repository silently in the background when online. Manual force sync:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
