package ai.antigem.ui.miniapps

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.format.Formatter
import ai.antigem.SafeComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import ai.antigem.BuildConfig
import ai.antigem.data.miniapps.MiniAppStore
import ai.antigem.data.miniapps.MiniApps
import ai.antigem.data.preferences.AuthPreferences
import ai.antigem.theme.GeminiTheme
import ai.antigem.theme.isSystemInDarkThemeRobust
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ai.antigem.i18n.L

/**
 * "Get apps": the mini apps published in AntiGem's mini app repository (a GitHub repo with signed packages and a
 * catalog). Install, update or open each; installing goes through the normal install screen (signature, version,
 * permissions), after the download was checked against the catalog.
 */
class MiniAppStoreActivity : SafeComponentActivity() {
    companion object {
        /** Debug builds: another catalog URL (e.g. http://127.0.0.1:8099/antigem-mini-apps.json through adb reverse). */
        const val EXTRA_CATALOG = "catalog"
    }

    private val prefs by lazy { AuthPreferences(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val catalog = intent.getStringExtra(EXTRA_CATALOG)?.takeIf { BuildConfig.DEBUG } ?: MiniAppStore.CATALOG
        setContent {
            val initial = remember { prefs.getThemeModeSync() }
            val mode by prefs.themeMode.collectAsState(initial = initial)
            val systemDark = isSystemInDarkThemeRobust()
            GeminiTheme(darkTheme = when (mode) { "DARK" -> true; "LIGHT" -> false; else -> systemDark }) {
                StoreScreen(catalog, onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoreScreen(catalogUrl: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var catalog by remember { mutableStateOf<MiniAppStore.Catalog?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    // bumped after an install / uninstall elsewhere: the buttons follow what's installed
    var tick by remember { mutableIntStateOf(0) }
    var installing by remember { mutableStateOf<InstallSource?>(null) }
    var replace by remember { mutableStateOf<Pair<MiniAppStore.Entry, String>?>(null) }

    fun load() = scope.launch {
        loading = true
        runCatching { MiniAppStore.load(catalogUrl) }
            .onSuccess { catalog = it; error = null }
            .onFailure { error = it.message ?: L.miniapps.miniAppStoreActivity.couldntLoadTheCatalog }
        withContext(Dispatchers.IO) { MiniApps.scan(context) }
        loading = false
        tick++
    }
    LaunchedEffect(Unit) { load() }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val o = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) tick++ }
        owner.lifecycle.addObserver(o)
        onDispose { owner.lifecycle.removeObserver(o) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(L.miniapps.miniAppStoreActivity.getMiniApps, modifier = Modifier.semantics { heading() })
                        Text(catalog?.name ?: "Zero Code mini apps", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0EA5E9), fontWeight = FontWeight.Medium)
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, L.common.back) } },
                actions = {
                    IconButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(MiniAppStore.PAGE))) } }) {
                        Icon(Icons.AutoMirrored.Outlined.OpenInNew, L.miniapps.miniAppStoreActivity.openTheRepository)
                    }
                    IconButton(enabled = !loading, onClick = { load() }) { Icon(Icons.Outlined.Refresh, L.common.refresh) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { pad ->
        val c = catalog
        when {
            c == null && loading -> Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.semantics { contentDescription = L.common.loading }) }
            c == null -> Column(
                Modifier.fillMaxSize().padding(pad).padding(32.dp),
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Outlined.CloudOff, null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(L.miniapps.miniAppStoreActivity.couldntLoadTheApps, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite })
                Text(error.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
                Button(onClick = { load() }, modifier = Modifier.padding(top = 16.dp)) { Text(L.common.tryAgain) }
            }
            c.apps.isEmpty() -> Box(Modifier.fillMaxSize().padding(pad).padding(32.dp), contentAlignment = Alignment.Center) {
                Text(L.miniapps.miniAppStoreActivity.noAppsInThisCatalogYet, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = pad.calculateTopPadding() + 4.dp, bottom = pad.calculateBottomPadding() + 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (error != null) item { Text(error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(4.dp).semantics { liveRegion = LiveRegionMode.Polite }) }
                items(c.apps, key = { it.id }) { e ->
                    val (state, detail) = remember(e, tick) { MiniAppStore.state(context, e) }
                    StoreCard(e, state, detail,
                        onInstall = { installing = InstallSource.FromStore(e) },
                        onOpen = { MiniAppActivity.launch(context, e.id) },
                        onReplace = { replace = e to detail.orEmpty() })
                }
            }
        }
    }
    installing?.let { src -> key(src) { PackageInstaller(src) { installing = null; scope.launch { withContext(Dispatchers.IO) { MiniApps.scan(context) }; tick++ } } } }
    replace?.let { (e, folder) ->
        AlertDialog(
            onDismissRequest = { replace = null },
            title = { Text(L.miniapps.miniAppStoreActivity.replaceTheDevelopmentCopy) },
            text = {
                Text("~/mini-apps/$folder has the same id (${e.id}), so the published ${e.name} can't be installed next to it. " +
                    "Delete that folder and its data, then install the published app?")
            },
            confirmButton = {
                TextButton(onClick = {
                    replace = null
                    scope.launch {
                        withContext(Dispatchers.IO) { java.io.File(MiniApps.appsDir(context), folder).deleteRecursively(); MiniApps.scan(context) }
                        tick++
                        installing = InstallSource.FromStore(e)
                    }
                }) { Text(L.miniapps.miniAppStoreActivity.deleteAndInstall, color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { replace = null }) { Text(L.common.cancel) } },
        )
    }
}

@Composable
private fun GlassStoreActionPill(
    label: String,
    primary: Boolean,
    onClick: () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val skyLight = Color(0xFF38BDF8)
    val skyBlue = Color(0xFF0EA5E9)
    val skyDeep = Color(0xFF0284C7)
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .shadow(
                elevation = if (primary) 8.dp else 3.dp,
                shape = shape,
                ambientColor = skyBlue.copy(alpha = if (primary) 0.35f else 0.14f),
                spotColor = skyBlue.copy(alpha = if (primary) 0.48f else 0.20f)
            )
            .clip(shape)
            .background(
                if (primary) Brush.verticalGradient(listOf(skyLight, skyBlue, skyDeep))
                else Brush.verticalGradient(
                    if (isDark) listOf(Color(0x40FFFFFF), Color(0x1E0EA5E9))
                    else listOf(Color(0xFFFFFFFF), Color(0xFFEAF6FF))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    if (primary) listOf(Color.White.copy(alpha = 0.78f), skyLight.copy(alpha = 0.45f))
                    else listOf(Color.White.copy(alpha = if (isDark) 0.32f else 0.95f), skyBlue.copy(alpha = 0.38f))
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (primary) Color.White else if (isDark) Color(0xFFE0F2FE) else skyDeep
        )
    }
}

@Composable
private fun StoreCard(e: MiniAppStore.Entry, state: MiniAppStore.State, detail: String?, onInstall: () -> Unit, onOpen: () -> Unit, onReplace: () -> Unit) {
    val context = LocalContext.current
    val perms = remember(e) { MiniAppStore.permissionTitles(e) }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val skyBlue = Color(0xFF0EA5E9)
    val skyLight = Color(0xFF38BDF8)
    val cardShape = RoundedCornerShape(22.dp)
    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(
            1.1.dp,
            Brush.verticalGradient(
                if (isDark) listOf(Color.White.copy(alpha = 0.24f), skyLight.copy(alpha = 0.22f), Color.White.copy(alpha = 0.08f))
                else listOf(Color.White.copy(alpha = 0.96f), skyLight.copy(alpha = 0.32f), Color.White.copy(alpha = 0.65f))
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = cardShape,
                ambientColor = skyBlue.copy(alpha = if (isDark) 0.22f else 0.14f),
                spotColor = skyBlue.copy(alpha = if (isDark) 0.30f else 0.20f)
            )
            .background(
                brush = Brush.verticalGradient(
                    if (isDark) listOf(Color(0xE60F1C2E), Color(0xDC0B1726))
                    else listOf(Color(0xF5F8FCFF), Color(0xE8EAF5FF))
                ),
                shape = cardShape
            )
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(56.dp)
                        .shadow(4.dp, RoundedCornerShape(16.dp), ambientColor = skyBlue.copy(alpha = 0.25f), spotColor = skyBlue.copy(alpha = 0.32f))
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.dp, Color.White.copy(alpha = if (isDark) 0.25f else 0.85f), RoundedCornerShape(16.dp))
                        .clearAndSetSemantics { },
                    contentAlignment = Alignment.Center
                ) {
                    Text(e.name.take(1).uppercase(), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    if (e.iconUrl != null) AsyncImage(model = e.iconUrl, contentDescription = null, modifier = Modifier.size(56.dp))
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(e.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.semantics { heading() })
                    Text("${e.developer} · ${e.version} · ${Formatter.formatShortFileSize(context, e.size)}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box(Modifier.padding(start = 8.dp)) {
                    when (state) {
                        MiniAppStore.State.INSTALL -> GlassStoreActionPill(L.common.install, primary = true, onClick = onInstall)
                        MiniAppStore.State.UPDATE -> GlassStoreActionPill(L.common.update, primary = true, onClick = onInstall)
                        MiniAppStore.State.OPEN -> GlassStoreActionPill(L.common.open, primary = false, onClick = onOpen)
                        MiniAppStore.State.DEV_COPY -> GlassStoreActionPill(L.common.replace, primary = false, onClick = onReplace)
                        MiniAppStore.State.OTHER_DEVELOPER -> {}
                    }
                }
            }
            if (e.description.isNotBlank()) Text(e.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 10.dp))
            if (perms.isNotEmpty()) Text(L.miniapps.miniAppStoreActivity.asksForValue(perms.joinToString(", ")), style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
            val note = when (state) {
                MiniAppStore.State.UPDATE -> "Installed: $detail → ${e.version}"
                MiniAppStore.State.OPEN -> L.common.installed
                MiniAppStore.State.DEV_COPY -> L.miniapps.miniAppStoreActivity.aDevelopmentCopyIsInMini(detail)
                MiniAppStore.State.OTHER_DEVELOPER -> "Installed from another developer ($detail): uninstall it to get this one"
                MiniAppStore.State.INSTALL -> null
            }
            note?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace,
                    color = if (state == MiniAppStore.State.OTHER_DEVELOPER || state == MiniAppStore.State.DEV_COPY) MaterialTheme.colorScheme.error else skyBlue,
                    modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}
