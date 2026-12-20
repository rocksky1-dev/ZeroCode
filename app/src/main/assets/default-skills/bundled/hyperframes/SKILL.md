---
name: hyperframes
description: Open-source AI video editor (HeyGen Hyperframes) that builds HTML/CSS/JS compositions and renders them to MP4 using FFmpeg and Node.js 22.19+.
---

# Hyperframes (HeyGen)

Upstream repository: `https://github.com/heygen-com/hyperframes`
Skills folder in repo: `skills/` (core set: `hyperframes`, `hyperframes-cli`, `hyperframes-registry`, `media-use`, `reverse-any-video`, `style-sampling`; on-demand: `figma`, `slideshow`, `remotion-to-hyperframes`, `agent-wrapped`).

## Requirements
- Node.js 22.19+
- FFmpeg installed on PATH

## Full Upstream Sync
Run in ZeroTerm when online to install all published Hyperframes skills:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
Or via CLI: `npx skills add heygen-com/hyperframes` / `npx hyperframes skills update`
