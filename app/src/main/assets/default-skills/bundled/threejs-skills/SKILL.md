---
name: threejs-skills
description: Build Three.js 3D scenes, cameras, lighting, PBR materials, HDRI environments, shaders, and smooth procedural animations in code without Blender.
---

# Three.js Skills (CloudAI-X/threejs-skills)

Upstream repository: `https://github.com/CloudAI-X/threejs-skills`

## Core Workflow
- Build clean, modular Three.js scenes with proper lighting rigs (key/fill/rim + HDRI/environment maps), shadow settings, camera framing, and physically based materials.
- Start with a short 8–15 second demo scene before rendering longer sequences so lighting, geometry scale, and animation timing can be verified quickly.
- Avoid clipping/interpenetration between animated objects and always dispose unused geometries/textures.

## Full Upstream Sync
Zero Code syncs the full upstream repository silently in the background when online. Manual force sync:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
