---
name: anthropic-skills
description: Official Anthropic Agent Skills collection covering creative & design, development & technical workflows, enterprise communication, and document skills (PDF, DOCX, XLSX, PPTX).
---

# Anthropic Skills (anthropics/skills)

Upstream repository: `https://github.com/anthropics/skills`
Includes both `./skills/` and `.claude-plugin/` marketplace definitions.

## Claude Code Plugin Marketplace
When `claude` CLI is available, Zero Code silently registers the marketplace:
```sh
claude plugin marketplace add anthropics/skills
```

## Full Upstream Sync
Zero Code syncs all skills and plugins silently in the background when online. Manual force sync:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
