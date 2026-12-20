---
name: ui-ux-pro-max
description: Professional UI/UX design intelligence across 22 frameworks (React, Next.js, Vue, Tailwind, iOS, Android, Flutter, SwiftUI, etc.) with style moods, color/typography systems, layouts, and anti-pattern rules.
---

# UI/UX Pro Max

Upstream repository: `https://github.com/nextlevelbuilder/ui-ux-pro-max-skill`

## Core Design Intelligence
- Match layout patterns, color moods, typography personality, and motion effects to the actual product domain instead of generic templates.
- Enforce production safety: natural heading wrapping, reflow without clipping at narrow widths/text scaling, accessible chip/badge labels (never rely on color alone), and reduced-motion respect.
- Prevent common anti-patterns (random neon gradients on utility/finance UIs, cluttered cards, missing focus states, inconsistent spacing scales).
- Check the synced upstream folder for the full BM25 search helper (`scripts/search.py`) and CSV pattern/style datasets when present.

## Full Upstream Sync
Zero Code automatically syncs the full upstream repository silently in the background when online. To force an update manually:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
Or via CLI: `gh skill install nextlevelbuilder/ui-ux-pro-max-skill .claude/skills/ui-ux-pro-max`
