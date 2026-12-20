---
name: earshot
description: CPU-only sound effects engine (922 procedural sound designs) for coding agents. Always install from GitHub, not PyPI.
---

# Earshot (Leonxlnx)

Upstream repository: `https://github.com/Leonxlnx/earshot`
Skills folder in repo: `skills/`

## Important Installation Note
PyPI's `earshot` package is a **different project**. Always install from GitHub:
```sh
python3 -m pip install "earshot @ git+https://github.com/Leonxlnx/earshot"
```
(Base install is ~350 MB with Python 3.10+; optional FFmpeg enables mp3/ogg/m4a/webm export.)

## Full Upstream Sync
Run in ZeroTerm when online:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
Or via CLI: `npx skills add Leonxlnx/earshot`
