---
name: ppt-master
description: Turn documents, notes, or topics into real, natively editable PowerPoint (.pptx) decks with native shapes, charts, tables, transitions/morph, animations, speaker notes, and optional custom .pptx templates.
---

# PPT Master (hugohe3/ppt-master)

Upstream repository: `https://github.com/hugohe3/ppt-master`
Local clone path (when synced): `~/.zerocode/skill-repos/ppt-master`

## Requirements
- Python 3.10–3.14
- Dependencies installed via `pip install -r ~/.zerocode/skill-repos/ppt-master/requirements.txt`

## Core Workflow
- Keep slides **natively editable** (real PowerPoint shapes, charts, and tables — not flattened slide images).
- Use the repo's local workflow inside `~/.zerocode/skill-repos/ppt-master` to generate SVG slide drafts, embed charts/tables/images, add speaker notes, and export `.pptx`.

## Full Upstream Sync
Zero Code syncs `ppt-master` and its Python requirements silently in the background when online. Manual force sync:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
