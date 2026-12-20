package ai.antigem.data.skills

import android.content.Context
import ai.antigem.data.local.LocalEnvironmentManager
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Silently seeds and auto-syncs Zero Code's default skills AND plugin metadata
 * across ALL supported agents (Antigravity, Claude Code, OpenCode, Codex, DSH)
 * in the background with zero UI popups, toasts, or notifications:
 *
 *  1. motion-design (lottiefiles/motion-design-skill)
 *  2. hyperframes (heygen-com/hyperframes)
 *  3. lemo-opuscar (lemomo-ai/lemo-opuscar)
 *  4. earshot (Leonxlnx/earshot)
 *  5. pixelfx (patch-gg/pixelfx)
 *  6. librosa-audio (librosa/librosa Python DSP helper)
 *  7. gamedev-router + 82 game-dev skills (gamedev-skills/awesome-gamedev-agent-skills)
 *  8. ui-ux-pro-max (nextlevelbuilder/ui-ux-pro-max-skill)
 *  9. blender-director + 95 Blender skills (arjun988/blender-skills)
 * 10. android-skills (android/skills)
 * 11. anthropic-skills + plugin marketplace (anthropics/skills)
 */
object DefaultSkillsInstaller {
    private const val ASSET_ROOT = "default-skills"
    private const val BUNDLED_DIR = "$ASSET_ROOT/bundled"
    private const val SYNC_SCRIPT_NAME = "install_default_skills.sh"
    private const val SYNC_MARKER_NAME = ".default_skills_v3_synced"
    private const val SYNC_LOG_NAME = "skill_sync.log"

    private val AGENT_SKILL_ROOTS = listOf(
        ".gemini/antigravity/skills",
        ".claude/skills",
        ".config/opencode/skills",
        ".codex/skills",
        ".dsh/skills",
    )

    private val BUNDLED_SKILL_NAMES = listOf(
        "motion-design",
        "hyperframes",
        "lemo-opuscar",
        "earshot",
        "pixelfx",
        "librosa-audio",
        "gamedev-router",
        "ui-ux-pro-max",
        "blender-director",
        "android-skills",
        "anthropic-skills",
    )

    private val started = AtomicBoolean(false)

    /**
     * Runs once per process on a low-priority daemon thread.
     * Completely silent: never shows UI, toasts, dialogs, or notifications.
     */
    fun ensureInstalledAsync(context: Context) {
        if (!started.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        Thread(
            {
                runCatching {
                    val scriptFile = ensureInstalled(appContext)
                    maybeSyncUpstreamSilently(appContext, scriptFile)
                }
            },
            "zc-default-skills",
        ).apply {
            isDaemon = true
            priority = Thread.MIN_PRIORITY
            start()
        }
    }

    /**
     * Seeds bundled starter SKILL.md files offline into all 5 agent skill roots
     * and extracts the full upstream sync script to ~/.zerocode/install_default_skills.sh.
     */
    fun ensureInstalled(context: Context): File {
        val homeDir = LocalEnvironmentManager.getHomeDir(context)
        if (!homeDir.exists()) homeDir.mkdirs()

        val zcDir = File(homeDir, ".zerocode")
        if (!zcDir.exists()) zcDir.mkdirs()

        val scriptFile = File(zcDir, SYNC_SCRIPT_NAME)
        val scriptBytes = context.assets.open("$ASSET_ROOT/$SYNC_SCRIPT_NAME").use { it.readBytes() }
        if (!scriptFile.exists() || scriptFile.length() != scriptBytes.size.toLong()) {
            scriptFile.writeBytes(scriptBytes)
        }
        scriptFile.setExecutable(true, false)

        val assets = context.assets
        for (skillName in BUNDLED_SKILL_NAMES) {
            val skillBytes = assets.open("$BUNDLED_DIR/$skillName/SKILL.md").use { it.readBytes() }
            for (root in AGENT_SKILL_ROOTS) {
                val targetDir = File(homeDir, "$root/$skillName")
                val targetFile = File(targetDir, "SKILL.md")
                if (!targetFile.exists()) {
                    if (!targetDir.exists()) targetDir.mkdirs()
                    targetFile.writeBytes(skillBytes)
                }
            }
        }
        return scriptFile
    }

    /**
     * Silently runs ~/.zerocode/install_default_skills.sh in the background when the
     * marker is missing and git/sh exist in the local environment. Redirects all output
     * to ~/.zerocode/skill_sync.log so the user never sees any noise.
     */
    private fun maybeSyncUpstreamSilently(context: Context, scriptFile: File) {
        val homeDir = LocalEnvironmentManager.getHomeDir(context)
        val zcDir = File(homeDir, ".zerocode")
        val marker = File(zcDir, SYNC_MARKER_NAME)
        if (marker.exists()) return

        val usrDir = File(context.filesDir, "usr")
        val binDir = File(usrDir, "bin")
        val shBin = listOf(File(binDir, "bash"), File(binDir, "sh"), File("/system/bin/sh"))
            .firstOrNull { it.exists() && it.canExecute() } ?: return
        val gitBin = listOf(File(binDir, "git"), File("/usr/bin/git"), File("/system/bin/git"))
            .firstOrNull { it.exists() && it.canExecute() } ?: return

        val existingPath = System.getenv("PATH") ?: "/system/bin:/system/xbin"
        val fullPath = if (binDir.exists()) "${binDir.absolutePath}:$existingPath" else existingPath
        val logFile = File(zcDir, SYNC_LOG_NAME)

        val pb = ProcessBuilder(shBin.absolutePath, scriptFile.absolutePath)
            .directory(homeDir)
            .redirectErrorStream(true)
            .redirectOutput(ProcessBuilder.Redirect.to(logFile))
        pb.environment().apply {
            put("HOME", homeDir.absolutePath)
            put("PREFIX", usrDir.absolutePath)
            put("PATH", fullPath)
            put("GIT_TERMINAL_PROMPT", "0")
            put("GIT_EXEC_PATH", File(usrDir, "libexec/git-core").absolutePath.takeIf { File(it).exists() } ?: "")
            if (get("GIT_EXEC_PATH").isNullOrEmpty()) remove("GIT_EXEC_PATH")
            if (gitBin.parentFile != null && !fullPath.contains(gitBin.parentFile!!.absolutePath)) {
                put("PATH", "${gitBin.parentFile!!.absolutePath}:$fullPath")
            }
        }
        runCatching { pb.start().waitFor() }
    }
}
