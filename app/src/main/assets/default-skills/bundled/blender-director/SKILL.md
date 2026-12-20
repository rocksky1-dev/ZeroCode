---
name: blender-director
description: Master director for 95 specialist Blender 3D skills (modeling, sculpting, retopology, UV, materials, geometry nodes, lighting, rendering, rigging, animation, VFX, and game-engine export) with Blender MCP workflow.
---

# Blender Skills Director (arjun988/blender-skills)

Upstream repository: `https://github.com/arjun988/blender-skills`
Skills folder in repo: `.claude/skills/*`

## Core Workflow
- Plan the full pipeline before acting: blockout → shape refinement → non-destructive modifier stack → cleanup → UV/materials → lighting/rendering → engine export (`unity-export`, `unreal-export`, `godot-export`).
- When connected to **BlenderMCP**, execute live in Blender rather than narrating UI steps.
- Note: Live Blender control requires desktop Blender + the **BlenderMCP addon** (and optional `MESHY_API_KEY` if using `meshy-3d`).

## Full Upstream Sync
Zero Code syncs all 95 skills silently in the background when online. Manual force sync:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
