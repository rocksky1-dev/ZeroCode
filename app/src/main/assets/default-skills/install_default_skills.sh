#!/bin/sh
# Zero Code Default Creative, Motion, Video, Pixel, Audio, GameDev & UI/UX Skills Installer
# Installs all 7 GitHub agent skill repos + librosa Python audio library
# across ALL Zero Code agents: Antigravity, Claude Code, OpenCode, Codex, and DSH.
# Designed to run silently in the background on app startup (or manually via --force).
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
MARKER="$HOME_DIR/.zerocode/.default_skills_v2_synced"

mkdir -p "$CACHE_DIR"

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

# Discovers every SKILL.md inside a base path and installs its parent folder cleanly.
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

if ! command -v git >/dev/null 2>&1; then
  echo "[ZeroCode] git not found yet; will retry silently later."
  exit 1
fi

if [ "$FORCE" -eq 0 ] && [ -f "$MARKER" ]; then
  exit 0
fi

# Track whether all repos succeeded before writing the completion marker
ALL_OK=1

# 1. LottieFiles Motion Design Skill
if clone_or_update "https://github.com/lottiefiles/motion-design-skill.git" "motion-design-skill"; then
  install_skill_dir "$CACHE_DIR/motion-design-skill/skills/motion-design" "motion-design"
else
  ALL_OK=0
fi

# 2. HeyGen Hyperframes (HTML/CSS/JS -> MP4 AI Video Editor, multiple skills/)
if clone_or_update "https://github.com/heygen-com/hyperframes.git" "hyperframes"; then
  install_all_skills_under "$CACHE_DIR/hyperframes/skills" "hyperframes"
else
  ALL_OK=0
fi

# 3. Lemo Opuscar (99 code-generated film styles)
if clone_or_update "https://github.com/lemomo-ai/lemo-opuscar.git" "lemo-opuscar"; then
  install_skill_dir "$CACHE_DIR/lemo-opuscar/plugin/skills/lemo-opuscar" "lemo-opuscar"
else
  ALL_OK=0
fi

# 4. Leonxlnx Earshot (CPU-only sound effects engine for coding agents)
if clone_or_update "https://github.com/Leonxlnx/earshot.git" "earshot"; then
  install_all_skills_under "$CACHE_DIR/earshot/skills" "earshot"
else
  ALL_OK=0
fi

# 5. Patch.gg PixelFX (244 pixel art effects & sprite sheets in code)
if clone_or_update "https://github.com/patch-gg/pixelfx.git" "pixelfx"; then
  install_skill_dir "$CACHE_DIR/pixelfx/skills/pixelfx" "pixelfx"
else
  ALL_OK=0
fi

# 6. Awesome GameDev Agent Skills (82 skills + master router)
if clone_or_update "https://github.com/gamedev-skills/awesome-gamedev-agent-skills.git" "awesome-gamedev-agent-skills"; then
  install_skill_dir "$CACHE_DIR/awesome-gamedev-agent-skills/router" "gamedev-router"
  install_all_skills_under "$CACHE_DIR/awesome-gamedev-agent-skills/skills" "gamedev-skill"
else
  ALL_OK=0
fi

# 7. NextLevelBuilder UI/UX Pro Max Skill
if clone_or_update "https://github.com/nextlevelbuilder/ui-ux-pro-max-skill.git" "ui-ux-pro-max-skill"; then
  # Pick the first canonical skill folder found in the repo
  if [ -f "$CACHE_DIR/ui-ux-pro-max-skill/.claude/skills/ui-ux-pro-max/SKILL.md" ]; then
    install_skill_dir "$CACHE_DIR/ui-ux-pro-max-skill/.claude/skills/ui-ux-pro-max" "ui-ux-pro-max"
  elif [ -f "$CACHE_DIR/ui-ux-pro-max-skill/skills/ui-ux-pro-max/SKILL.md" ]; then
    install_skill_dir "$CACHE_DIR/ui-ux-pro-max-skill/skills/ui-ux-pro-max" "ui-ux-pro-max"
  else
    install_all_skills_under "$CACHE_DIR/ui-ux-pro-max-skill" "ui-ux-pro-max"
  fi
else
  ALL_OK=0
fi

# 8. Python audio packages: librosa + earshot (GitHub URL required; PyPI earshot is a different project)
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
  echo "[ZeroCode] Done! All default skills synced silently for all 5 agents."
else
  echo "[ZeroCode] Partial sync; will retry missing repos silently on next launch."
  exit 1
fi
