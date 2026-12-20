---
name: minecraft-agent-skills
description: 13 Minecraft AI agent skills covering modding (NeoForge/Fabric/Forge), Paper/Bukkit/Spigot plugins, datapacks, commands/NBT/RCON, worldgen, resource packs, server admin, WorldEdit, and EssentialsX.
---

# Minecraft Agent Skills (Jahrome907/minecraft-agent-skills)

Upstream repository: `https://github.com/Jahrome907/minecraft-agent-skills`
Canonical skills path: `.agents/skills/*`
Dual-target plugin bundle: `plugins/minecraft-codex-skills/` (Codex + Claude Code)

## Included Skills (13)
`minecraft-modding`, `minecraft-plugin-dev`, `minecraft-datapack`, `minecraft-commands-scripting`, `minecraft-multiloader`, `minecraft-testing`, `minecraft-ci-release`, `minecraft-world-generation`, `minecraft-resource-pack`, `minecraft-imagegen`, `minecraft-server-admin`, `minecraft-worldedit-ops`, `minecraft-essentials-ops`.

## Full Upstream Sync
Zero Code syncs all 13 skills AND the dual-target Codex/Claude plugin bundle silently in the background when online. Manual force sync:
```sh
bash ~/.zerocode/install_default_skills.sh --force
```
