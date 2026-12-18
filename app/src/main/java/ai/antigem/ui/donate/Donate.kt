package ai.antigem.ui.donate

import ai.antigem.i18n.L
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.widget.Toast

/**
 * Where donations go (Settings → Donate): direct UPI support for SHIVAM KUMAR (Zero Code),
 * and when the optional one-time support ask may show.
 */
object Donate {
    const val UPI_NAME = "SHIVAM KUMAR"
    const val UPI_ID = "shivamkr1@nyes"
    const val UPI_URL = "upi://pay?pa=shivamkr1@nyes&pn=SHIVAM%20KUMAR&cu=INR"

    private const val LINK_VERIFIED = true

    /** Whether the Donate page and the ask exist in this build. */
    val enabled: Boolean = LINK_VERIFIED || ai.antigem.BuildConfig.DEBUG

    class Link(val emoji: String, val name: () -> String, val note: String, val url: String)

    /** Every way to donate, in the order the Donate page shows them; the first is also the ask's button. */
    val links: List<Link> = listOf(
        Link("💙", { "Support via UPI" }, UPI_ID, UPI_URL),
    )

    const val CONTRIBUTORS_URL = "https://github.com/rocksky1-dev/ZeroCode/graphs/contributors"
    const val ISSUES_URL = "https://github.com/rocksky1-dev/ZeroCode/issues/new"

    private const val FILE = "donate_ask"
    private const val K_START = "start"
    private const val K_DAY = "day"
    private const val K_DAYS = "days"
    private const val K_ASKED = "asked"
    private const val K_NEXT = "next"
    private const val K_DONE = "done"

    private const val DAY_MS = 24L * 60 * 60 * 1000
    private const val WAIT_MS = 3 * DAY_MS
    private const val MIN_DAYS_USED = 5
    private const val AGAIN_AFTER_MS = 30 * DAY_MS
    private const val MAX_ASKS = 2

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun copyUpiId(context: Context) {
        runCatching {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cb.setPrimaryClip(ClipData.newPlainText("Zero Code UPI ID", UPI_ID))
            Toast.makeText(context, "UPI ID copied: $UPI_ID", Toast.LENGTH_SHORT).show()
        }
    }

    fun openUpi(context: Context) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(UPI_URL)))
        }.onFailure {
            copyUpiId(context)
            Toast.makeText(context, "No UPI app found — UPI ID copied!", Toast.LENGTH_LONG).show()
        }
    }

    /** Whether the ask may still come some day (not answered, not asked [MAX_ASKS] times). Disk: off the main thread. */
    fun stillAsking(context: Context): Boolean {
        if (!enabled) return false
        val p = prefs(context)
        return !p.getBoolean(K_DONE, false) && p.getInt(K_ASKED, 0) < MAX_ASKS
    }

    fun replyFinished(context: Context): Boolean {
        val p = prefs(context)
        val now = System.currentTimeMillis()
        val today = now / DAY_MS
        val edit = p.edit()
        var changed = false
        if (!p.contains(K_START)) {
            edit.putLong(K_START, now)
            changed = true
        }
        if (p.getLong(K_DAY, -1L) != today) {
            edit.putLong(K_DAY, today).putInt(K_DAYS, p.getInt(K_DAYS, 0) + 1)
            changed = true
        }
        if (changed) edit.apply()
        return stillAsking(context) &&
            now - p.getLong(K_START, now) >= WAIT_MS &&
            p.getInt(K_DAYS, 0) >= MIN_DAYS_USED &&
            now >= p.getLong(K_NEXT, 0L)
    }

    fun asked(context: Context) {
        val p = prefs(context)
        p.edit().putInt(K_ASKED, p.getInt(K_ASKED, 0) + 1).putLong(K_NEXT, System.currentTimeMillis() + AGAIN_AFTER_MS).apply()
    }

    fun answered(context: Context) {
        prefs(context).edit().putBoolean(K_DONE, true).apply()
    }

    fun open(context: Context, url: String) {
        if (url.startsWith("upi://")) {
            openUpi(context)
            return
        }
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    fun shareApp(context: Context) {
        runCatching {
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, L.donate.page.shareText)
            context.startActivity(Intent.createChooser(send, null))
        }
    }
}
