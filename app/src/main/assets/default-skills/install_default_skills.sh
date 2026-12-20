#!/bin/sh
# Zero Code Default Skills & Plugins Auto-Installer (v5)
# Silently clones/updates 16 GitHub agent skill & plugin repos + Python packages
# across ALL Zero Code agents: Antigravity, Claude Code, OpenCode, Codex, and DSH.
#
# Usage:
#   bash ~/.zerocode/install_default_skills.sh
#   bash ~/.zerocode/install_default_skills.sh --force
#   bash ~/.zerocode/install_default_skills.sh --skip-pip

set -e

FORCE=0
SKIP_PIP=0
for arg in "$@"; do
  case "$arg" in
    --force) FORCE=1 ;;
    --skip-pip) SKIP_PIP=1 ;;
  esac
done

HOME_DIR="${HOME:-/data/data/z.zerocode/files/home}"
CACHE_DIR="$HOME_DIR/.zerocode/skill-repos"
PLUGINS_DIR="$HOME_DIR/.zerocode/plugins"
CLAUDE_PLUGINS_DIR="$HOME_DIR/.claude/plugins"
CODEX_PLUGINS_DIR="$HOME_DIR/.codex/plugins"
MARKER="$HOME_DIR/.zerocode/.default_skills_v5_synced"

mkdir -p "$CACHE_DIR" "$PLUGINS_DIR" "$CLAUDE_PLUGINS_DIR" "$CODEX_PLUGINS_DIR"

AGENT_ROOTS="
$HOME_DIR/.gemini/antigravity/skills
$HOME_DIR/.claude/skills
$HOME_DIR/.config/opencode/skills
$HOME_DIR/.codex/skills
$HOME_DIR/.dsh/skills
"

for root in $AGENT_ROOTS; do
  mkdir -p "$root"
done

clone_or_update() {
  repo_url="$1"
  name="$2"
  dest="$CACHE_DIR/$name"
  if [ -d "$dest/.git" ]; then
    if [ "$FORCE" -eq 1 ]; then
      echo "[ZeroCode] Updating $name..."
      git -C "$dest" pull --ff-only --depth 1 || true
    fi
  else
    echo "[ZeroCode] Cloning $name from $repo_url..."
    git clone --depth 1 "$repo_url" "$dest" || return 1
  fi
}

install_skill_dir() {
  src="$1"
  skill_name="$2"
  if [ ! -d "$src" ] || [ ! -f "$src/SKILL.md" ]; then
    return 0
  fi
  for root in $AGENT_ROOTS; do
    target="$root/$skill_name"
    rm -rf "$target"
    cp -R "$src" "$target"
  done
  echo "[ZeroCode] Installed skill '$skill_name' for all 5 agents."
}

install_all_skills_under() {
  base_dir="$1"
  fallback_name="$2"
  [ -d "$base_dir" ] || return 0
  find "$base_dir" -type f -name "SKILL.md" \
    -not -path "*/.git/*" \
    -not -path "*/node_modules/*" \
    -not -path "*/tests/*" \
    -not -path "*/templates/*" | while IFS= read -r md_file; do
      skill_dir="$(dirname "$md_file")"
      name="$(basename "$skill_dir")"
      if [ "$name" = "." ] || [ "$name" = "$fallback_name" ]; then
        name="$fallback_name"
      fi
      install_skill_dir "$skill_dir" "$name"
    done
}

sync_plugin_if_present() {
  repo_dir="$1"
  repo_slug="$2"
  plugin_name="$3"

  has_plugin=0
  if [ -d "$repo_dir/.claude-plugin" ] || [ -d "$repo_dir/.codex-plugin" ] || [ -d "$repo_dir/plugins" ] || [ -f "$repo_dir/plugin.json" ] || [ -f "$repo_dir/plugin/plugin.json" ] || [ -f "$repo_dir/.agents/plugins/marketplace.json" ]; then
    has_plugin=1
  fi
  [ "$has_plugin" -eq 1 ] || return 0

  for p_root in "$PLUGINS_DIR" "$CLAUDE_PLUGINS_DIR" "$CODEX_PLUGINS_DIR"; do
    target="$p_root/$plugin_name"
    mkdir -p "$target"
    if [ -d "$repo_dir/.claude-plugin" ]; then
      rm -rf "$target/.claude-plugin"
      cp -R "$repo_dir/.claude-plugin" "$target/.claude-plugin"
    fi
    if [ -d "$repo_dir/.codex-plugin" ]; then
      rm -rf "$target/.codex-plugin"
      cp -R "$repo_dir/.codex-plugin" "$target/.codex-plugin"
    fi
    if [ -d "$repo_dir/.agents/plugins" ]; then
      rm -rf "$target/.agents-plugins"
      cp -R "$repo_dir/.agents/plugins" "$target/.agents-plugins"
    fi
    if [ -f "$repo_dir/plugin.json" ]; then
      cp "$repo_dir/plugin.json" "$target/plugin.json"
    fi
    if [ -d "$repo_dir/plugin" ]; then
      rm -rf "$target/plugin"
      cp -R "$repo_dir/plugin" "$target/plugin"
    fi
    if [ -d "$repo_dir/plugins" ]; then
      rm -rf "$target/plugins"
      cp -R "$repo_dir/plugins" "$target/plugins"
    fi
  done
  echo "[ZeroCode] Synced plugin bundle for '$plugin_name'."

  if command -v claude >/dev/null 2>&1 && [ -f "$repo_dir/.claude-plugin/marketplace.json" ]; then
    claude plugin marketplace add "$repo_slug" >/dev/null 2>&1 || true
  fi
}

if ! command -v git >/dev/null 2>&1; then
  echo "[ZeroCode] git not found yet; will retry silently later."
  exit 1
fi

if [ "$FORCE" -eq 0 ] && [ -f "$MARKER" ]; then
  exit 0
fi

ALL_OK=1

# 1. LottieFiles Motion Design Skill
if clone_or_update "https://github.com/lottiefiles/motion-design-skill.git" "motion-design-skill"; then
  install_skill_dir "$CACHE_DIR/motion-design-skill/skills/motion-design" "motion-design"
  sync_plugin_if_present "$CACHE_DIR/motion-design-skill" "lottiefiles/motion-design-skill" "motion-design-skill"
else
  ALL_OK=0
fi

# 2. HeyGen Hyperframes (HTML/CSS/JS -> MP4 AI Video Editor)
if clone_or_update "https://github.com/heygen-com/hyperframes.git" "hyperframes"; then
  install_all_skills_under "$CACHE_DIR/hyperframes/skills" "hyperframes"
  sync_plugin_if_present "$CACHE_DIR/hyperframes" "heygen-com/hyperframes" "hyperframes"
else
  ALL_OK=0
fi

# 3. Lemo Opuscar (99 code-generated film styles + plugin)
if clone_or_update "https://github.com/lemomo-ai/lemo-opuscar.git" "lemo-opuscar"; then
  install_skill_dir "$CACHE_DIR/lemo-opuscar/plugin/skills/lemo-opuscar" "lemo-opuscar"
  sync_plugin_if_present "$CACHE_DIR/lemo-opuscar" "lemomo-ai/lemo-opuscar" "lemo-opuscar"
else
  ALL_OK=0
fi

# 4. Leonxlnx Earshot (CPU-only sound effects engine)
if clone_or_update "https://github.com/Leonxlnx/earshot.git" "earshot"; then
  install_all_skills_under "$CACHE_DIR/earshot/skills" "earshot"
  sync_plugin_if_present "$CACHE_DIR/earshot" "Leonxlnx/earshot" "earshot"
else
  ALL_OK=0
fi

# 5. Patch.gg PixelFX (244 pixel art effects & sprite sheets)
if clone_or_update "https://github.com/patch-gg/pixelfx.git" "pixelfx"; then
  install_skill_dir "$CACHE_DIR/pixelfx/skills/pixelfx" "pixelfx"
  sync_plugin_if_present "$CACHE_DIR/pixelfx" "patch-gg/pixelfx" "pixelfx"
else
  ALL_OK=0
fi

# 6. Awesome GameDev Agent Skills (82 skills + master router)
if clone_or_update "https://github.com/gamedev-skills/awesome-gamedev-agent-skills.git" "awesome-gamedev-agent-skills"; then
  install_skill_dir "$CACHE_DIR/awesome-gamedev-agent-skills/router" "gamedev-router"
  install_all_skills_under "$CACHE_DIR/awesome-gamedev-agent-skills/skills" "gamedev-skill"
  sync_plugin_if_present "$CACHE_DIR/awesome-gamedev-agent-skills" "gamedev-skills/awesome-gamedev-agent-skills" "awesome-gamedev-agent-skills"
else
  ALL_OK=0
fi

# 7. NextLevelBuilder UI/UX Pro Max Skill (+ plugin)
if clone_or_update "https://github.com/nextlevelbuilder/ui-ux-pro-max-skill.git" "ui-ux-pro-max-skill"; then
  if [ -f "$CACHE_DIR/ui-ux-pro-max-skill/.claude/skills/ui-ux-pro-max/SKILL.md" ]; then
    install_skill_dir "$CACHE_DIR/ui-ux-pro-max-skill/.claude/skills/ui-ux-pro-max" "ui-ux-pro-max"
  elif [ -f "$CACHE_DIR/ui-ux-pro-max-skill/skills/ui-ux-pro-max/SKILL.md" ]; then
    install_skill_dir "$CACHE_DIR/ui-ux-pro-max-skill/skills/ui-ux-pro-max" "ui-ux-pro-max"
  else
    install_all_skills_under "$CACHE_DIR/ui-ux-pro-max-skill" "ui-ux-pro-max"
  fi
  sync_plugin_if_present "$CACHE_DIR/ui-ux-pro-max-skill" "nextlevelbuilder/ui-ux-pro-max-skill" "ui-ux-pro-max-skill"
else
  ALL_OK=0
fi

# 8. Arjun988 Blender Skills (95 specialist Blender 3D skills)
if clone_or_update "https://github.com/arjun988/blender-skills.git" "blender-skills"; then
  install_all_skills_under "$CACHE_DIR/blender-skills/.claude/skills" "blender-director"
  sync_plugin_if_present "$CACHE_DIR/blender-skills" "arjun988/blender-skills" "blender-skills"
else
  ALL_OK=0
fi

# 9. Official Google Android Skills
if clone_or_update "https://github.com/android/skills.git" "android-skills"; then
  install_all_skills_under "$CACHE_DIR/android-skills" "android-skills"
  sync_plugin_if_present "$CACHE_DIR/android-skills" "android/skills" "android-skills"
else
  ALL_OK=0
fi

# 10. Official Anthropic Agent Skills (+ .claude-plugin marketplace, includes webapp-testing)
if clone_or_update "https://github.com/anthropics/skills.git" "anthropic-skills"; then
  install_all_skills_under "$CACHE_DIR/anthropic-skills/skills" "anthropic-skills"
  sync_plugin_if_present "$CACHE_DIR/anthropic-skills" "anthropics/skills" "anthropic-skills"
else
  ALL_OK=0
fi

# 11. CloudAI-X Three.js Skills (3D scenes, cameras, lighting)
if clone_or_update "https://github.com/CloudAI-X/threejs-skills.git" "threejs-skills"; then
  install_all_skills_under "$CACHE_DIR/threejs-skills" "threejs-skills"
  sync_plugin_if_present "$CACHE_DIR/threejs-skills" "CloudAI-X/threejs-skills" "threejs-skills"
else
  ALL_OK=0
fi

# 12. Watch (bradautomates/claude-video, skills/watch)
if clone_or_update "https://github.com/bradautomates/claude-video.git" "claude-video"; then
  install_all_skills_under "$CACHE_DIR/claude-video/skills" "watch"
  sync_plugin_if_present "$CACHE_DIR/claude-video" "bradautomates/claude-video" "claude-video"
else
  ALL_OK=0
fi

# 13. REA Video (JuneYaooo/rea-video)
if clone_or_update "https://github.com/JuneYaooo/rea-video.git" "rea-video"; then
  install_all_skills_under "$CACHE_DIR/rea-video" "rea-video"
  sync_plugin_if_present "$CACHE_DIR/rea-video" "JuneYaooo/rea-video" "rea-video"
else
  ALL_OK=0
fi

# 14. Shot Director / Cinematic Skills (AustinZ21/cinematic-skills)
if clone_or_update "https://github.com/AustinZ21/cinematic-skills.git" "cinematic-skills"; then
  install_all_skills_under "$CACHE_DIR/cinematic-skills" "shot-director"
  sync_plugin_if_present "$CACHE_DIR/cinematic-skills" "AustinZ21/cinematic-skills" "cinematic-skills"
else
  ALL_OK=0
fi

# 15. PPT Master (hugohe3/ppt-master — natively editable PowerPoint .pptx generator)
if clone_or_update "https://github.com/hugohe3/ppt-master.git" "ppt-master"; then
  install_all_skills_under "$CACHE_DIR/ppt-master" "ppt-master"
  sync_plugin_if_present "$CACHE_DIR/ppt-master" "hugohe3/ppt-master" "ppt-master"
  if [ "$SKIP_PIP" -eq 0 ] && [ -f "$CACHE_DIR/ppt-master/requirements.txt" ] && command -v python3 >/dev/null 2>&1; then
    python3 -m pip install -r "$CACHE_DIR/ppt-master/requirements.txt" >/dev/null 2>&1 \
      || python3 -m pip install --break-system-packages -r "$CACHE_DIR/ppt-master/requirements.txt" >/dev/null 2>&1 \
      || true
  fi
else
  ALL_OK=0
fi

# 16. Minecraft Agent Skills (Jahrome907/minecraft-agent-skills — 13 skills + Codex/Claude dual-target plugin bundle)
if clone_or_update "https://github.com/Jahrome907/minecraft-agent-skills.git" "minecraft-agent-skills"; then
  install_all_skills_under "$CACHE_DIR/minecraft-agent-skills/.agents/skills" "minecraft-agent-skills"
  sync_plugin_if_present "$CACHE_DIR/minecraft-agent-skills" "Jahrome907/minecraft-agent-skills" "minecraft-agent-skills"
else
  ALL_OK=0
fi

# 17. Python audio packages: librosa + earshot (GitHub URL required; PyPI earshot is a different project)
if [ "$SKIP_PIP" -eq 0 ] && command -v python3 >/dev/null 2>&1; then
  python3 -m pip install --upgrade librosa >/dev/null 2>&1 \
    || python3 -m pip install --break-system-packages --upgrade librosa >/dev/null 2>&1 \
    || true

  python3 -m pip install --upgrade "earshot @ git+https://github.com/Leonxlnx/earshot" >/dev/null 2>&1 \
    || python3 -m pip install --break-system-packages --upgrade "earshot @ git+https://github.com/Leonxlnx/earshot" >/dev/null 2>&1 \
    || true
fi

if [ "$ALL_OK" -eq 1 ]; then
  date -u +"%Y-%m-%dT%H:%M:%SZ" > "$MARKER"
  echo "[ZeroCode] Done! All 16 skill/plugin repos synced silently for all 5 agents."
else
  echo "[ZeroCode] Partial sync; will retry missing repos silently on next launch."
  exit 1
fi
