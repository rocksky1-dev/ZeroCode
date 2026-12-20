---
name: motion-design
description: Universal motion design principles from LottieFiles for UI animations, transitions, timing, easing, choreography, and Lottie/vector motion.
---

# Motion Design (LottieFiles)

Upstream repository: `https://github.com/lottiefiles/motion-design-skill`
Skill folder in repo: `skills/motion-design/`

## Core Principles
- Use clear physical easing curves (ease-out for entrances, ease-in for exits, spring physics for interactive controls).
- Anchor motion to user intent and spatial continuity: animate from the trigger or resting position, avoid jarring opacity snaps.
- Keep micro-interactions snappy (150–300ms), layout transitions balanced (250–450ms), and hero choreography staggered cleanly.
- Maintain accessibility by respecting reduced-motion preferences and avoiding continuous distracting loops unless decorative/requested.

## Full Upstream Sync
Run in ZeroTerm when online to pull the complete `director/`, `patterns/`, and `reference/` guides:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
Or via CLI: `npx skills add LottieFiles/motion-design-skill`
