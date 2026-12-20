---
name: rea-video
description: Reverse engineer any reference video shot-by-shot into a structured style guide covering script cadence, camera moves, lighting, textures, transitions, and pacing.
---

# REA Video (JuneYaooo/rea-video)

Upstream repository: `https://github.com/JuneYaooo/rea-video`

## Core Workflow
- Given 2–4 reference clips of a target style, break down each shot: framing, camera movement, lens/DOF feel, color palette, lighting mood, timing/cut rhythm, and audio cues.
- Save the breakdown as a structured Markdown style guide so downstream scene builders (`threejs-skills`, `hyperframes`, `lemo-opuscar`, `shot-director`) match the target style consistently.

## Full Upstream Sync
Zero Code syncs the full upstream repository silently in the background when online. Manual force sync:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
