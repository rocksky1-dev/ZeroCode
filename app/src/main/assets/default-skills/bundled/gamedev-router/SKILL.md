---
name: gamedev-router
description: Master router for 82 game development skills across 12 engines (Godot, Unity, Unreal, Bevy, Phaser, three.js, Roblox, PixiJS, Ebitengine, etc.) plus Game Loop playtest refinement.
---

# Awesome GameDev Agent Skills Router

Upstream repository: `https://github.com/gamedev-skills/awesome-gamedev-agent-skills`

## How It Works
- Detect the project's engine from project files (`project.godot` → Godot, `*.uproject` → Unreal, Unity assets, `package.json` → Phaser/three.js/PixiJS, etc.) and keep the pinned version.
- Route to the right engine + discipline + genre skills (e.g., `game-feel`, `physics-tuning`, `level-design`, `game-ai`, `input-systems`, `platformer`, `roguelike`, `fps-shooter`, `tower-defense`, `card-game`, `survival-crafting`).
- For building a full game from scratch, run the Game Loop: scaffold playable slice → playtest → fix bottlenecks/exploits → refine feel/juice/visuals → verify controls.

## Full Upstream Sync
Zero Code automatically syncs the full upstream repository silently in the background when online. To force an update manually:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
Or via CLI: `npx skills add gamedev-skills/awesome-gamedev-agent-skills -y`
