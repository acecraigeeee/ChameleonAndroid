package local.chameleon.app

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

enum class ChameleonTheme(val title: String, val primary: Color, val secondary: Color) {
    SUNSET("Sunset", Color(0xFFFA6B1E), Color(0xFFFF9E24)),
    EMERALD("Emerald", Color(0xFF14B882), Color(0xFF33D499)),
    COBALT("Cobalt", Color(0xFF3B82F6), Color(0xFF38BDF8)),
    ORCHID("Orchid", Color(0xFF945CF5), Color(0xFFED5299));

    val gradient: Brush get() = Brush.horizontalGradient(listOf(primary, secondary))
}

enum class ChameleonMode(val title: String) { AUTO("Auto"), LIGHT("Light"), DARK("Dark") }

enum class AppSection(
    val title: String,
    val shortTitle: String,
    val icon: ImageVector,
    val isList: Boolean = true,
) {
    OVERVIEW("Overview", "Overview", Icons.Rounded.Dashboard, false),
    FOLLOWERS("Followers", "Followers", Icons.Rounded.Group),
    FOLLOWING("Following", "Following", Icons.Rounded.Person),
    NOT_FOLLOWING_BACK("Not Following Back", "Not Back", Icons.Rounded.PersonOff),
    MUTUALS("Mutuals", "Mutuals", Icons.Rounded.SwapHoriz),
    FANS("Fans", "Fans", Icons.Rounded.FavoriteBorder),
    UNFOLLOWERS("Unfollowers", "Unfollowers", Icons.Rounded.PersonRemove),
    NEW_FOLLOWERS("New Followers", "New", Icons.Rounded.PersonAdd),
    PENDING_REQUESTS("Pending Requests", "Pending", Icons.Rounded.HourglassEmpty),
    CLOSE_FRIENDS("Close Friends", "Close", Icons.Rounded.StarOutline),
    RECENTLY_UNFOLLOWED("Recently Unfollowed", "Unfollowed", Icons.Rounded.History),
    WHITELIST("Whitelist", "VIP", Icons.Rounded.Shield),
    DONE("Done", "Done", Icons.Rounded.CheckCircle),
    DEACTIVATED("Deactivated Accounts", "Deactivated", Icons.Rounded.Block),
}

private val AccentGreen = Color(0xFF16A34A)
private val AccentRose = Color(0xFFE11D48)
private val AccentSky = Color(0xFF0284C7)
private val AccentAmber = Color(0xFFD97706)
private val AvatarPalette = listOf(
    Color(0xFFFA6B1E),
    Color(0xFF14B882),
    Color(0xFF3B82F6),
    Color(0xFF945CF5),
    Color(0xFFEC4899),
    Color(0xFF0EA5E9),
    Color(0xFFEAB308),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            ChameleonAppRoot()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChameleonAppRoot() {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = remember { context.getSharedPreferences("chameleon_prefs", Context.MODE_PRIVATE) }
    val store = remember { LocalDataStore(context.filesDir) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var theme by remember {
        mutableStateOf(
            ChameleonTheme.entries.find { it.name == prefs.getString("theme", "SUNSET") } ?: ChameleonTheme.SUNSET
        )
    }
    var mode by remember {
        mutableStateOf(
            ChameleonMode.entries.find { it.name == prefs.getString("mode", "AUTO") } ?: ChameleonMode.AUTO
        )
    }
    var copyWithAt by remember { mutableStateOf(prefs.getBoolean("copyWithAt", false)) }
    var showDates by remember { mutableStateOf(prefs.getBoolean("showDates", true)) }
    val dailyGoal by remember { mutableIntStateOf(prefs.getInt("dailyGoal", 30)) }
    var proPlan by remember { mutableStateOf(prefs.getString("proPlan", "") ?: "") }
    var serverUrl by remember {
        mutableStateOf(prefs.getString("serverUrl", "http://127.0.0.1:8787") ?: "http://127.0.0.1:8787")
    }
    var updateRepo by remember {
        mutableStateOf(
            prefs.getString("updateRepo", "acecraigeeee/ChameleonAndroid") ?: "acecraigeeee/ChameleonAndroid"
        )
    }
    var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var updateStatus by remember { mutableStateOf<String?>(null) }
    var checkingUpdate by remember { mutableStateOf(false) }
    val chameleonId = remember {
        val existing = prefs.getString("chameleonId", "") ?: ""
        if (existing.isNotEmpty()) existing else {
            val raw = UUID.randomUUID().toString().replace("-", "").uppercase(Locale.US)
            val created = "CHM-${raw.take(4)}-${raw.drop(4).take(4)}"
            prefs.edit().putString("chameleonId", created).apply()
            created
        }
    }

    var snapshots by remember { mutableStateOf(store.loadSnapshots()) }
    var accountStates by remember { mutableStateOf(store.loadAccountStates()) }
    var accountUsername by remember { mutableStateOf(snapshots.firstOrNull()?.accountUsername ?: "") }
    var followers by remember { mutableStateOf(snapshots.firstOrNull()?.followers ?: emptyList()) }
    var following by remember { mutableStateOf(snapshots.firstOrNull()?.following ?: emptyList()) }
    var pending by remember { mutableStateOf(snapshots.firstOrNull()?.pendingRequests ?: emptyList()) }
    var closeFriends by remember { mutableStateOf(snapshots.firstOrNull()?.closeFriends ?: emptyList()) }
    var recentlyUnfollowed by remember { mutableStateOf(snapshots.firstOrNull()?.recentlyUnfollowed ?: emptyList()) }
    var baselineSnapshotId by remember { mutableStateOf(snapshots.getOrNull(1)?.id) }

    var activeSection by remember { mutableStateOf(AppSection.OVERVIEW) }
    var sortOrder by remember { mutableStateOf(AccountSortOrder.NAME_AZ) }
    var searchQuery by remember { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }
    var showProSheet by remember { mutableStateOf(false) }
    var inspectedEntry by remember { mutableStateOf<AccountEntry?>(null) }

    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var doneToday by remember { mutableIntStateOf(prefs.getInt("done_$todayKey", 0)) }
    var actionTimestamps by remember { mutableStateOf(emptyList<Long>()) }
    var paceNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var dismissedWarnAtCount by remember { mutableIntStateOf(-1) }

    LaunchedEffect(actionTimestamps) {
        while (actionTimestamps.isNotEmpty()) {
            kotlinx.coroutines.delay(10_000L)
            paceNowMs = System.currentTimeMillis()
        }
    }
    val paceStatus = remember(actionTimestamps, paceNowMs) {
        PaceTracker.evaluate(actionTimestamps, paceNowMs)
    }

    fun recordPaceAction() {
        val now = System.currentTimeMillis()
        paceNowMs = now
        actionTimestamps = PaceTracker.record(actionTimestamps, now)
        val status = PaceTracker.evaluate(actionTimestamps, now)
        if (!status.isTooFast) dismissedWarnAtCount = -1
    }

    val accountKey = AccountEntry.normalize(accountUsername).ifEmpty { "default" }
    val currentState = accountStates[accountKey] ?: AccountProfileState()

    val diff = remember(followers, following, pending, closeFriends, recentlyUnfollowed, baselineSnapshotId, snapshots) {
        val prev = snapshots.find { it.id == baselineSnapshotId }
        FollowerDiff.compute(
            Snapshot(
                label = "Working",
                accountUsername = accountUsername.ifBlank { null },
                followers = followers,
                following = following,
                pendingRequests = pending,
                closeFriends = closeFriends,
                recentlyUnfollowed = recentlyUnfollowed,
            ),
            prev,
        )
    }

    // Cache sorted lists once per state change so drawer/tabs stay smooth on budget CPUs (e.g. Samsung A03).
    val sectionEntries = remember(diff, currentState, sortOrder) {
        val hidden = currentState.doneUsernames + currentState.deactivatedUsernames
        val pool = (
            diff.following + diff.followers + diff.unfollowers +
                diff.pendingRequests + diff.closeFriends + diff.recentlyUnfollowed
            ).associateBy { it.normalizedUsername }
        fun resolve(keys: Set<String>) = keys.map { pool[it] ?: AccountEntry(it) }

        buildMap<AppSection, List<AccountEntry>> {
            put(AppSection.OVERVIEW, emptyList())
            put(AppSection.FOLLOWERS, sortOrder.sort(diff.followers.filter { it.normalizedUsername !in hidden }))
            put(AppSection.FOLLOWING, sortOrder.sort(diff.following.filter { it.normalizedUsername !in hidden }))
            put(
                AppSection.NOT_FOLLOWING_BACK,
                sortOrder.sort(
                    diff.notFollowingBack.filter {
                        it.normalizedUsername !in hidden && it.normalizedUsername !in currentState.whitelistedUsernames
                    }
                ),
            )
            put(AppSection.MUTUALS, sortOrder.sort(diff.mutuals.filter { it.normalizedUsername !in hidden }))
            put(AppSection.FANS, sortOrder.sort(diff.fans.filter { it.normalizedUsername !in hidden }))
            put(AppSection.UNFOLLOWERS, sortOrder.sort(diff.unfollowers.filter { it.normalizedUsername !in hidden }))
            put(AppSection.NEW_FOLLOWERS, sortOrder.sort(diff.newFollowers.filter { it.normalizedUsername !in hidden }))
            put(AppSection.PENDING_REQUESTS, sortOrder.sort(diff.pendingRequests.filter { it.normalizedUsername !in hidden }))
            put(AppSection.CLOSE_FRIENDS, sortOrder.sort(diff.closeFriends.filter { it.normalizedUsername !in hidden }))
            put(AppSection.RECENTLY_UNFOLLOWED, sortOrder.sort(diff.recentlyUnfollowed.filter { it.normalizedUsername !in hidden }))
            put(AppSection.WHITELIST, sortOrder.sort(resolve(currentState.whitelistedUsernames)))
            put(AppSection.DONE, sortOrder.sort(resolve(currentState.doneUsernames)))
            put(AppSection.DEACTIVATED, sortOrder.sort(resolve(currentState.deactivatedUsernames)))
        }
    }

    fun entriesFor(section: AppSection): List<AccountEntry> = sectionEntries[section].orEmpty()

    fun updateState(transform: (AccountProfileState) -> AccountProfileState) {
        val next = accountStates.toMutableMap()
        next[accountKey] = transform(currentState)
        accountStates = next
        scope.launch(Dispatchers.IO) { store.saveAccountStates(next) }
    }

    fun markDone(entry: AccountEntry) {
        val k = entry.normalizedUsername
        recordPaceAction()
        updateState { it.copy(doneUsernames = it.doneUsernames + k) }
        doneToday += 1
        prefs.edit().putInt("done_$todayKey", doneToday).apply()
        scope.launch {
            val res = snackbarHostState.showSnackbar(
                "Marked @${entry.username} Done",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short,
            )
            if (res == SnackbarResult.ActionPerformed) {
                updateState { it.copy(doneUsernames = it.doneUsernames - k) }
            }
        }
    }

    fun toggleWhitelist(entry: AccountEntry) {
        val k = entry.normalizedUsername
        val removing = k in currentState.whitelistedUsernames
        updateState {
            it.copy(whitelistedUsernames = if (removing) it.whitelistedUsernames - k else it.whitelistedUsernames + k)
        }
    }

    fun moveToDeactivated(entry: AccountEntry) {
        val k = entry.normalizedUsername
        updateState { it.copy(deactivatedUsernames = it.deactivatedUsernames + k) }
    }

    fun restoreEntry(entry: AccountEntry, fromDeactivated: Boolean) {
        val k = entry.normalizedUsername
        updateState {
            if (fromDeactivated) it.copy(deactivatedUsernames = it.deactivatedUsernames - k)
            else it.copy(doneUsernames = it.doneUsernames - k)
        }
    }

    fun openEntrySafely(entry: AccountEntry) {
        recordPaceAction()
        if (!openInstagram(context, entry)) {
            scope.launch {
                snackbarHostState.showSnackbar("No app found to open Instagram link")
            }
        }
    }

    fun checkForUpdates(silentIfUpToDate: Boolean) {
        val repo = updateRepo.trim().removePrefix("https://github.com/").trim('/')
        if (!repo.contains('/')) {
            if (!silentIfUpToDate) updateStatus = "Enter GitHub repo as owner/repo"
            return
        }
        checkingUpdate = true
        if (!silentIfUpToDate) updateStatus = "Checking GitHub Releases..."
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val conn = (URL("https://api.github.com/repos/$repo/releases/latest").openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 8_000
                        readTimeout = 8_000
                        setRequestProperty("Accept", "application/vnd.github+json")
                    }
                    if (conn.responseCode !in 200..299) {
                        error("HTTP ${conn.responseCode}")
                    }
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    AppUpdateChecker.parseGitHubRelease(body, BuildConfig.VERSION_NAME)
                }
            }
            checkingUpdate = false
            result.onSuccess { info ->
                availableUpdate = info
                if (info != null) {
                    updateStatus = "Update v${info.versionName} available"
                } else if (!silentIfUpToDate) {
                    updateStatus = "You're on the latest version (v${BuildConfig.VERSION_NAME})"
                }
            }.onFailure { err ->
                if (!silentIfUpToDate) {
                    updateStatus = "Update check failed: ${err.message}"
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (updateRepo.isNotBlank()) checkForUpdates(silentIfUpToDate = true)
    }

    fun saveSnapshot() {
        val label = SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date())
        val snap = Snapshot(
            label = label,
            accountUsername = accountUsername.ifBlank { null },
            followers = followers,
            following = following,
            pendingRequests = pending,
            closeFriends = closeFriends,
            recentlyUnfollowed = recentlyUnfollowed,
        )
        val prevTop = snapshots.firstOrNull()?.id
        val updated = listOf(snap) + snapshots
        snapshots = updated
        if (baselineSnapshotId == null) baselineSnapshotId = prevTop
        scope.launch(Dispatchers.IO) { store.saveSnapshots(updated) }
        scope.launch { snackbarHostState.showSnackbar("Saved snapshot $label") }
    }

    val importPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (uris.size == 1 && getDisplayName(context, uris[0]).lowercase(Locale.US).endsWith(".zip")) {
                        val bytes = context.contentResolver.openInputStream(uris[0])?.use { it.readBytes() } ?: return@withContext
                        val archiveName = getDisplayName(context, uris[0]).substringBeforeLast('.')
                        val ds = InstagramImporter.importZipBytes(bytes, archiveName)
                        withContext(Dispatchers.Main) {
                            if (!ds.accountUsername.isNullOrBlank()) accountUsername = ds.accountUsername
                            if (ds.followers.isNotEmpty()) followers = ds.followers
                            if (ds.following.isNotEmpty()) following = ds.following
                            if (ds.pendingRequests.isNotEmpty()) pending = ds.pendingRequests
                            if (ds.closeFriends.isNotEmpty()) closeFriends = ds.closeFriends
                            if (ds.recentlyUnfollowed.isNotEmpty()) recentlyUnfollowed = ds.recentlyUnfollowed
                        }
                    } else {
                        val newF = mutableListOf<AccountEntry>()
                        val newG = mutableListOf<AccountEntry>()
                        for (u in uris) {
                            val name = getDisplayName(context, u).lowercase(Locale.US)
                            val text = context.contentResolver.openInputStream(u)?.bufferedReader()?.use { it.readText() } ?: continue
                            val parsed = if (name.endsWith(".txt") || name.endsWith(".csv")) {
                                InstagramImporter.parsePlainText(text)
                            } else {
                                InstagramImporter.parseInstagramJson(text)
                            }
                            if (name.contains("following")) newG.addAll(parsed) else newF.addAll(parsed)
                        }
                        withContext(Dispatchers.Main) {
                            if (newF.isNotEmpty()) followers = AccountEntry.deduplicated(newF)
                            if (newG.isNotEmpty()) following = AccountEntry.deduplicated(newG)
                        }
                    }
                }
                snackbarHostState.showSnackbar("Imported ${followers.size} followers, ${following.size} following")
            } catch (e: Exception) {
                snackbarHostState.showSnackbar("Import error: ${e.message}")
            }
        }
    }

    var pendingExportText by remember { mutableStateOf("") }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null && pendingExportText.isNotEmpty()) {
            scope.launch(Dispatchers.IO) {
                context.contentResolver.openOutputStream(uri)?.use { it.write(pendingExportText.toByteArray()) }
            }
            scope.launch { snackbarHostState.showSnackbar("Exported successfully") }
        }
    }

    val isDark = when (mode) {
        ChameleonMode.AUTO -> isSystemInDarkTheme()
        ChameleonMode.LIGHT -> false
        ChameleonMode.DARK -> true
    }

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    val colors = if (isDark) {
        darkColorScheme(
            primary = theme.primary,
            onPrimary = Color.White,
            secondary = theme.secondary,
            background = Color(0xFF0E0E13),
            surface = Color(0xFF17171F),
            surfaceVariant = Color(0xFF23232E),
            outlineVariant = Color(0xFF2B2B38),
        )
    } else {
        lightColorScheme(
            primary = theme.primary,
            onPrimary = Color.White,
            secondary = theme.secondary,
            background = Color(0xFFF5F6FA),
            surface = Color.White,
            surfaceVariant = Color(0xFFECEEF5),
            outlineVariant = Color(0xFFE1E4EE),
        )
    }

    val drawerState = rememberDrawerState(androidx.compose.material3.DrawerValue.Closed)
    val launchImport = {
        importPicker.launch(arrayOf("application/zip", "application/json", "text/plain", "text/csv", "*/*"))
    }
    val hasData = followers.isNotEmpty() || following.isNotEmpty()

    MaterialTheme(colorScheme = colors) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .widthIn(max = 288.dp),
                    drawerContainerColor = colors.surface,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 16.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(theme.gradient),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("C", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            Column {
                                Text("Chameleon", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (accountUsername.isBlank()) "Local · Offline" else "@$accountUsername",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                scope.launch { drawerState.close() }
                                launchImport()
                            },
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Import ZIP / JSON", maxLines = 1)
                        }
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = colors.outlineVariant)
                        Spacer(Modifier.height(8.dp))
                        AppSection.entries.forEach { sec ->
                            val selected = activeSection == sec
                            NavigationDrawerItem(
                                label = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            sec.title,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontSize = 14.sp,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (sec.isList) {
                                            Text(
                                                "${entriesFor(sec).size}",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                },
                                icon = { Icon(sec.icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                selected = selected,
                                shape = RoundedCornerShape(14.dp),
                                onClick = {
                                    activeSection = sec
                                    scope.launch { drawerState.close() }
                                },
                                modifier = Modifier.padding(vertical = 1.dp),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                scope.launch { drawerState.close() }
                                showProSheet = true
                            },
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                if (proPlan.isEmpty()) "Upgrade to Pro (₱99/wk)" else "Pro: $proPlan",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            },
        ) {
            Scaffold(
                containerColor = colors.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = colors.background,
                            scrolledContainerColor = colors.surface,
                        ),
                        title = {
                            Column {
                                Text(
                                    if (activeSection == AppSection.OVERVIEW && accountUsername.isNotBlank()) {
                                        "@$accountUsername"
                                    } else {
                                        activeSection.title
                                    },
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (activeSection.isList) {
                                    Text(
                                        "${entriesFor(activeSection).size} accounts",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else if (accountUsername.isNotBlank()) {
                                    Text(
                                        "Overview · Offline",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Rounded.Menu, contentDescription = "Menu")
                            }
                        },
                        actions = {
                            if (hasData) {
                                IconButton(onClick = { saveSnapshot() }) {
                                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save Snapshot")
                                }
                            }
                            IconButton(onClick = { showSettings = true }) {
                                Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                            }
                        },
                    )
                },
                bottomBar = {
                    Column {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.7f))
                        NavigationBar(containerColor = colors.surface, tonalElevation = 0.dp) {
                            listOf(
                                AppSection.OVERVIEW,
                                AppSection.NOT_FOLLOWING_BACK,
                                AppSection.FOLLOWERS,
                                AppSection.DONE,
                            ).forEach { sec ->
                                NavigationBarItem(
                                    selected = activeSection == sec,
                                    onClick = { activeSection = sec },
                                    icon = { Icon(sec.icon, contentDescription = sec.title) },
                                    label = {
                                        Text(
                                            sec.shortTitle,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontSize = 11.sp,
                                            fontWeight = if (activeSection == sec) FontWeight.SemiBold else FontWeight.Normal,
                                        )
                                    },
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    availableUpdate?.let { update ->
                        UpdateAvailableBanner(
                            theme = theme,
                            update = update,
                            onUpdateClick = {
                                val opened = runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(update.downloadUrl)))
                                }.isSuccess
                                if (!opened) {
                                    scope.launch { snackbarHostState.showSnackbar("Could not open download link") }
                                }
                            },
                            onDismiss = { availableUpdate = null },
                        )
                    }
                    val showPaceBanner = paceStatus.isTooFast && dismissedWarnAtCount != actionTimestamps.size
                    if (showPaceBanner) {
                        PaceWarningBanner(
                            message = paceStatus.warningMessage.orEmpty(),
                            onDismiss = { dismissedWarnAtCount = actionTimestamps.size },
                        )
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        if (activeSection == AppSection.OVERVIEW) {
                            OverviewScreen(
                                theme = theme,
                                hasData = hasData,
                                sectionCounts = sectionEntries.mapValues { it.value.size },
                                doneToday = doneToday,
                                dailyGoal = dailyGoal,
                                paceStatus = paceStatus,
                                notBackPreview = entriesFor(AppSection.NOT_FOLLOWING_BACK).take(6),
                                allPool = entriesFor(AppSection.NOT_FOLLOWING_BACK) +
                                    entriesFor(AppSection.MUTUALS) +
                                    entriesFor(AppSection.FANS),
                                onImport = launchImport,
                                onNavigate = { activeSection = it },
                                onOpenProfile = { openEntrySafely(it) },
                                onInspect = { inspectedEntry = it },
                                onMarkDone = { markDone(it) },
                            )
                        } else {
                            val trimmedQuery = searchQuery.trim().lowercase(Locale.US)
                            val list = entriesFor(activeSection).filter {
                                trimmedQuery.isEmpty() || it.normalizedUsername.contains(trimmedQuery)
                            }
                            AccountListScreen(
                                section = activeSection,
                                entries = list,
                                whitelisted = currentState.whitelistedUsernames,
                                searchQuery = searchQuery,
                                onSearchChange = { searchQuery = it },
                                sortOrder = sortOrder,
                                onSortChange = { sortOrder = it },
                                showDates = showDates,
                                onImport = launchImport,
                                onExportCsv = {
                                    pendingExportText = ListExporter.toCsv(entriesFor(activeSection))
                                    val slug = activeSection.title.lowercase(Locale.US).replace(" ", "_")
                                    exportLauncher.launch("$slug.csv")
                                },
                                onCopy = {
                                    copyText(context, if (copyWithAt) "@${it.username}" else it.username)
                                    scope.launch { snackbarHostState.showSnackbar("Copied @${it.username}") }
                                },
                                onOpen = { openEntrySafely(it) },
                                onInspect = { inspectedEntry = it },
                                onToggleWhitelist = { toggleWhitelist(it) },
                                onDone = {
                                    when (activeSection) {
                                        AppSection.DONE -> restoreEntry(it, fromDeactivated = false)
                                        AppSection.DEACTIVATED -> restoreEntry(it, fromDeactivated = true)
                                        else -> markDone(it)
                                    }
                                },
                                onDeactivated = { moveToDeactivated(it) },
                            )
                        }
                    }
                }
            }
        }

        inspectedEntry?.let { entry ->
            val isVip = entry.normalizedUsername in currentState.whitelistedUsernames
            val isDone = entry.normalizedUsername in currentState.doneUsernames
            val isDeactivated = entry.normalizedUsername in currentState.deactivatedUsernames

            ModalBottomSheet(
                onDismissRequest = { inspectedEntry = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = colors.surface,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        UserAvatar(username = entry.username, size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "@${entry.username}",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                entry.profileUrl,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (entry.timestamp != null) {
                                Text(
                                    "Export date: ${formatTimestampShort(entry.timestamp)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { openEntrySafely(entry) },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open IG", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                copyText(context, if (copyWithAt) "@${entry.username}" else entry.username)
                                scope.launch { snackbarHostState.showSnackbar("Copied @${entry.username}") }
                                inspectedEntry = null
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy", maxLines = 1)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                toggleWhitelist(entry)
                                inspectedEntry = null
                            },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(if (isVip) "Remove VIP" else "Whitelist", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                if (isDone) restoreEntry(entry, fromDeactivated = false)
                                else if (isDeactivated) restoreEntry(entry, fromDeactivated = true)
                                else markDone(entry)
                                inspectedEntry = null
                            },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(if (isDone || isDeactivated) "Restore" else "Mark Done", maxLines = 1)
                        }
                    }
                    if (!isDeactivated) {
                        OutlinedButton(
                            onClick = {
                                moveToDeactivated(entry)
                                inspectedEntry = null
                            },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Move to Deactivated", maxLines = 1)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }

        if (showSettings) {
            ModalBottomSheet(
                onDismissRequest = { showSettings = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = colors.surface,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text("Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                copyText(context, chameleonId)
                                scope.launch { snackbarHostState.showSnackbar("Copied Chameleon ID") }
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Chameleon ID", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(chameleonId, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy ID", modifier = Modifier.size(18.dp))
                        }
                    }

                    Text("Appearance", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ChameleonMode.entries.forEach { m ->
                            FilterChip(
                                selected = mode == m,
                                onClick = {
                                    mode = m
                                    prefs.edit().putString("mode", m.name).apply()
                                },
                                label = { Text(m.title) },
                            )
                        }
                    }

                    Text("Accent Theme", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ChameleonTheme.entries.forEach { t ->
                            FilterChip(
                                selected = theme == t,
                                onClick = {
                                    theme = t
                                    prefs.edit().putString("theme", t.name).apply()
                                },
                                leadingIcon = {
                                    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(t.primary))
                                },
                                label = { Text(t.title) },
                            )
                        }
                    }

                    HorizontalDivider(color = colors.outlineVariant)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Copy with @", fontWeight = FontWeight.Medium)
                            Text("Include @ prefix when copying", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = copyWithAt, onCheckedChange = {
                            copyWithAt = it
                            prefs.edit().putBoolean("copyWithAt", it).apply()
                        })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show export dates", fontWeight = FontWeight.Medium)
                            Text("Display timestamp under usernames", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = showDates, onCheckedChange = {
                            showDates = it
                            prefs.edit().putBoolean("showDates", it).apply()
                        })
                    }
                    OutlinedTextField(
                        value = serverUrl,
                        onValueChange = {
                            serverUrl = it
                            prefs.edit().putString("serverUrl", it).apply()
                        },
                        label = { Text("PayMongo Server URL") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    HorizontalDivider(color = colors.outlineVariant)
                    Text("App Updates (GitHub Releases)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(
                        "Installed version: v${BuildConfig.VERSION_NAME}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = updateRepo,
                        onValueChange = {
                            updateRepo = it
                            prefs.edit().putString("updateRepo", it).apply()
                        },
                        label = { Text("GitHub Repo (owner/repo)") },
                        placeholder = { Text("e.g. myuser/ChameleonAndroid") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { checkForUpdates(silentIfUpToDate = false) },
                        enabled = !checkingUpdate,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(if (checkingUpdate) "Checking..." else "Check for Updates")
                    }
                    updateStatus?.let { msg ->
                        Text(msg, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    availableUpdate?.let { update ->
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(update.downloadUrl)))
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Update App to v${update.versionName}")
                        }
                    }
                    Text(
                        "Privacy: 100% local on-device storage. No Instagram password, cookies, or tracking.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        if (showProSheet) {
            PayMongoProSheet(
                theme = theme,
                serverUrl = serverUrl,
                chameleonId = chameleonId,
                activePlan = proPlan,
                onActivated = { plan ->
                    proPlan = plan
                    prefs.edit().putString("proPlan", plan).apply()
                },
                onDismiss = { showProSheet = false },
            )
        }
    }
}

@Composable
private fun UpdateAvailableBanner(
    theme: ChameleonTheme,
    update: AppUpdateInfo,
    onUpdateClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        color = theme.primary.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, theme.primary.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(theme.primary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.SystemUpdateAlt, contentDescription = null, tint = theme.primary, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Update available · v${update.versionName}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (update.notes.isNotBlank()) {
                    Text(
                        update.notes,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Button(
                onClick = onUpdateClick,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(34.dp),
            ) {
                Text("Update", fontSize = 12.sp, maxLines = 1)
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Dismiss update", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun PaceWarningBanner(message: String, onDismiss: () -> Unit) {
    Surface(
        color = AccentAmber.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(20.dp))
            Text(
                message,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Dismiss warning", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun OverviewScreen(
    theme: ChameleonTheme,
    hasData: Boolean,
    sectionCounts: Map<AppSection, Int>,
    doneToday: Int,
    dailyGoal: Int,
    paceStatus: PaceStatus,
    notBackPreview: List<AccountEntry>,
    allPool: List<AccountEntry>,
    onImport: () -> Unit,
    onNavigate: (AppSection) -> Unit,
    onOpenProfile: (AccountEntry) -> Unit,
    onInspect: (AccountEntry) -> Unit,
    onMarkDone: (AccountEntry) -> Unit,
) {
    var quickQuery by remember { mutableStateOf("") }
    val searchHits = remember(quickQuery, allPool) {
        val q = quickQuery.trim().lowercase(Locale.US)
        if (q.isEmpty()) emptyList()
        else allPool.distinctBy { it.normalizedUsername }.filter { it.normalizedUsername.contains(q) }.take(6)
    }

    val quickSections = remember {
        listOf(
            AppSection.MUTUALS,
            AppSection.FANS,
            AppSection.UNFOLLOWERS,
            AppSection.NEW_FOLLOWERS,
            AppSection.PENDING_REQUESTS,
            AppSection.CLOSE_FRIENDS,
            AppSection.WHITELIST,
            AppSection.DEACTIVATED,
        )
    }

    val borderStroke = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (hasData) {
            item {
                OutlinedTextField(
                    value = quickQuery,
                    onValueChange = { quickQuery = it },
                    placeholder = { Text("Search any account...", maxLines = 1) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (quickQuery.isNotEmpty()) {
                            IconButton(onClick = { quickQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (searchHits.isNotEmpty()) {
            items(searchHits, key = { it.normalizedUsername }) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onInspect(entry) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = borderStroke,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        UserAvatar(username = entry.username, size = 32.dp)
                        Text(
                            "@${entry.username}",
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text("View", color = theme.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (!hasData) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = borderStroke,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(theme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = theme.primary, modifier = Modifier.size(28.dp))
                        }
                        Text("Import your Instagram export", fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text(
                            "Select your Instagram data ZIP or followers/following JSON files. Everything stays 100% offline on this phone.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        item {
            ImportCtaBanner(theme = theme, hasData = hasData, onClick = onImport)
        }

        item {
            val progress = (doneToday.toFloat() / dailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = borderStroke,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(0xFFFF7A18).copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFFF7A18),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            if (paceStatus.isTooFast) "Pace: Fast (${paceStatus.perMinute}/min)"
                            else "Unlimited · ${paceStatus.perMinute}/min",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = if (paceStatus.isTooFast) AccentAmber else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "$doneToday today (no cap)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = theme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard(
                    title = "Followers",
                    count = sectionCounts[AppSection.FOLLOWERS] ?: 0,
                    icon = Icons.Rounded.Group,
                    accent = theme.primary,
                    modifier = Modifier.weight(1f),
                ) { onNavigate(AppSection.FOLLOWERS) }
                KpiCard(
                    title = "Following",
                    count = sectionCounts[AppSection.FOLLOWING] ?: 0,
                    icon = Icons.Rounded.Person,
                    accent = AccentSky,
                    modifier = Modifier.weight(1f),
                ) { onNavigate(AppSection.FOLLOWING) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard(
                    title = "Not Back",
                    count = sectionCounts[AppSection.NOT_FOLLOWING_BACK] ?: 0,
                    icon = Icons.Rounded.PersonOff,
                    accent = AccentRose,
                    modifier = Modifier.weight(1f),
                ) { onNavigate(AppSection.NOT_FOLLOWING_BACK) }
                KpiCard(
                    title = "Done",
                    count = sectionCounts[AppSection.DONE] ?: 0,
                    icon = Icons.Rounded.CheckCircle,
                    accent = AccentGreen,
                    modifier = Modifier.weight(1f),
                ) { onNavigate(AppSection.DONE) }
            }
        }

        if (hasData) {
            item {
                Text("Quick Lists", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    quickSections.forEach { sec ->
                        val count = sectionCounts[sec] ?: 0
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = borderStroke,
                            modifier = Modifier.clickable { onNavigate(sec) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(sec.icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = theme.primary)
                                Text(sec.shortTitle, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                                Text("$count", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        if (notBackPreview.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Up Next to Review", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text(
                        "See all",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.primary,
                        modifier = Modifier.clickable { onNavigate(AppSection.NOT_FOLLOWING_BACK) }.padding(4.dp),
                    )
                }
            }
            items(notBackPreview, key = { it.normalizedUsername }) { entry ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = borderStroke,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        UserAvatar(username = entry.username, size = 36.dp)
                        Text(
                            "@${entry.username}",
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).clickable { onInspect(entry) },
                        )
                        IconButton(onClick = { onOpenProfile(entry) }) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open Instagram", tint = theme.primary, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { onMarkDone(entry) }) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Mark Done", tint = AccentGreen, modifier = Modifier.size(21.dp))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun ImportCtaBanner(theme: ChameleonTheme, hasData: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.gradient)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (hasData) "Import New Export" else "Import Instagram ZIP / JSON",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "Supports ZIP, JSON, TXT, CSV · 100% offline",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 11.5.sp,
                maxLines = 1,
            )
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun KpiCard(
    title: String,
    count: Int,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("$count", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
                Text(
                    title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun UserAvatar(username: String, size: Dp = 38.dp) {
    val clean = AccountEntry.normalize(username)
    val letter = clean.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val bg = AvatarPalette[abs(clean.hashCode()) % AvatarPalette.size]
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape((size.value * 0.34f).dp))
            .background(bg.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            letter,
            color = bg,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.42f).sp,
        )
    }
}

@Composable
private fun AccountListScreen(
    section: AppSection,
    entries: List<AccountEntry>,
    whitelisted: Set<String>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    sortOrder: AccountSortOrder,
    onSortChange: (AccountSortOrder) -> Unit,
    showDates: Boolean,
    onImport: () -> Unit,
    onExportCsv: () -> Unit,
    onCopy: (AccountEntry) -> Unit,
    onOpen: (AccountEntry) -> Unit,
    onInspect: (AccountEntry) -> Unit,
    onToggleWhitelist: (AccountEntry) -> Unit,
    onDone: (AccountEntry) -> Unit,
    onDeactivated: (AccountEntry) -> Unit,
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val borderStroke = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search...", maxLines = 1) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(20.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    unfocusedBorderColor = Color.Transparent,
                ),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
            )
            Box {
                OutlinedButton(
                    onClick = { sortMenuExpanded = true },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(50.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(sortOrder.label, fontSize = 12.sp, maxLines = 1)
                }
                DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                    AccountSortOrder.entries.forEach { opt ->
                        DropdownMenuItem(
                            text = { Text(opt.label) },
                            onClick = {
                                onSortChange(opt)
                                sortMenuExpanded = false
                            },
                        )
                    }
                }
            }
            if (entries.isNotEmpty()) {
                FilledTonalIconButton(
                    onClick = onExportCsv,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(Icons.Rounded.FileDownload, contentDescription = "Export CSV", modifier = Modifier.size(20.dp))
                }
            }
        }

        if (entries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        section.icon,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                    Text(
                        if (searchQuery.isNotBlank()) "No matches for \"$searchQuery\"" else "No accounts in ${section.title}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    if (searchQuery.isBlank() &&
                        section != AppSection.DONE &&
                        section != AppSection.WHITELIST &&
                        section != AppSection.DEACTIVATED
                    ) {
                        Button(onClick = onImport, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Import ZIP / JSON")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(entries, key = { it.normalizedUsername }) { entry ->
                    AccountListRow(
                        section = section,
                        entry = entry,
                        isVip = entry.normalizedUsername in whitelisted,
                        showDates = showDates,
                        borderStroke = borderStroke,
                        onInspect = { onInspect(entry) },
                        onOpen = { onOpen(entry) },
                        onCopy = { onCopy(entry) },
                        onToggleWhitelist = { onToggleWhitelist(entry) },
                        onDone = { onDone(entry) },
                        onDeactivated = { onDeactivated(entry) },
                    )
                }
                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }
}

@Composable
private fun AccountListRow(
    section: AppSection,
    entry: AccountEntry,
    isVip: Boolean,
    showDates: Boolean,
    borderStroke: BorderStroke,
    onInspect: () -> Unit,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onToggleWhitelist: () -> Unit,
    onDone: () -> Unit,
    onDeactivated: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onInspect)
                .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UserAvatar(username = entry.username, size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "@${entry.username}",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val dateText = if (showDates && entry.timestamp != null) formatTimestampShort(entry.timestamp) else ""
                if (dateText.isNotEmpty() || isVip) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (isVip) {
                            Text(
                                "Whitelisted",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AccentAmber,
                            )
                        }
                        if (dateText.isNotEmpty()) {
                            Text(
                                dateText,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            // Keep actions compact so usernames stay readable on 360dp screens (e.g. Samsung A03).
            IconButton(onClick = onOpen, modifier = Modifier.size(40.dp)) {
                Icon(
                    Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "Open Instagram",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = onDone, modifier = Modifier.size(40.dp)) {
                Icon(
                    if (section == AppSection.DONE || section == AppSection.DEACTIVATED) {
                        Icons.Rounded.Restore
                    } else {
                        Icons.Rounded.CheckCircle
                    },
                    contentDescription = if (section == AppSection.DONE || section == AppSection.DEACTIVATED) "Restore" else "Done",
                    tint = AccentGreen,
                    modifier = Modifier.size(21.dp),
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "More actions", modifier = Modifier.size(20.dp))
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Copy username") },
                        leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            menuExpanded = false
                            onCopy()
                        },
                    )
                    if (section != AppSection.DONE && section != AppSection.DEACTIVATED) {
                        DropdownMenuItem(
                            text = { Text(if (isVip) "Remove Whitelist" else "Add to Whitelist") },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = if (isVip) AccentAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleWhitelist()
                            },
                        )
                    }
                    if (section != AppSection.DEACTIVATED) {
                        DropdownMenuItem(
                            text = { Text("Mark Deactivated") },
                            leadingIcon = { Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            onClick = {
                                menuExpanded = false
                                onDeactivated()
                            },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PayMongoProSheet(
    theme: ChameleonTheme,
    serverUrl: String,
    chameleonId: String,
    activePlan: String,
    onActivated: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var weekly by remember { mutableStateOf(false) }
    var keyInput by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Chameleon Pro (PayMongo)", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("GCash · Maya · QRPh · Card", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(2.dp, if (weekly) theme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                        .clickable { weekly = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Weekly", fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text("₱99 / wk", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = theme.primary, maxLines = 1)
                    }
                }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(2.dp, if (!weekly) theme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                        .clickable { weekly = false },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Monthly · Best", fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("₱199 / mo", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = theme.primary, maxLines = 1)
                    }
                }
            }

            Button(
                onClick = {
                    scope.launch {
                        status = "Opening PayMongo checkout..."
                        val urlStr = withContext(Dispatchers.IO) {
                            runCatching {
                                val conn = (URL("${serverUrl.trimEnd('/')}/api/checkout").openConnection() as HttpURLConnection).apply {
                                    requestMethod = "POST"
                                    doOutput = true
                                    setRequestProperty("Content-Type", "application/json")
                                }
                                val body = JSONObject().put("plan", if (weekly) "weekly" else "monthly").put("chameleonId", chameleonId).toString()
                                conn.outputStream.use { it.write(body.toByteArray()) }
                                val resp = conn.inputStream.bufferedReader().readText()
                                JSONObject(resp).optString("checkoutUrl", "")
                            }.getOrNull()
                        }
                        if (!urlStr.isNullOrBlank()) {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(urlStr))) }
                            status = "Complete payment in browser, then paste your license key below."
                        } else {
                            status = "Could not reach PayMongo server at $serverUrl"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(if (weekly) "Pay ₱99 / 1 week" else "Pay ₱199 / 1 month")
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            OutlinedTextField(
                value = keyInput,
                onValueChange = { keyInput = it },
                label = { Text("License Key") },
                placeholder = { Text("CHM-XXXX-XXXX-XXXX") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedButton(
                onClick = {
                    scope.launch {
                        val active = withContext(Dispatchers.IO) {
                            runCatching {
                                val conn = (URL("${serverUrl.trimEnd('/')}/api/verify").openConnection() as HttpURLConnection).apply {
                                    requestMethod = "POST"
                                    doOutput = true
                                    setRequestProperty("Content-Type", "application/json")
                                }
                                conn.outputStream.use { it.write(JSONObject().put("licenseKey", keyInput.trim()).toString().toByteArray()) }
                                val json = JSONObject(conn.inputStream.bufferedReader().readText())
                                if (json.optBoolean("active")) json.optString("planName", "Pro") else null
                            }.getOrNull()
                        }
                        if (active != null) {
                            onActivated(active)
                            status = "Activated: $active"
                        } else {
                            status = "Invalid or expired license key."
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Activate License")
            }
            if (activePlan.isNotEmpty()) Text("Active: $activePlan", color = AccentGreen, fontWeight = FontWeight.SemiBold)
            status?.let { Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Spacer(Modifier.height(10.dp))
        }
    }
}

private fun copyText(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("username", text))
}

private fun openInstagram(context: Context, entry: AccountEntry): Boolean {
    val uri = Uri.parse(entry.profileUrl)
    val appIntent = Intent(Intent.ACTION_VIEW, uri).setPackage("com.instagram.android")
    if (runCatching { context.startActivity(appIntent) }.isSuccess) return true
    return runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }.isSuccess
}

private fun getDisplayName(context: Context, uri: Uri): String {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) return c.getString(0) ?: ""
    }
    return uri.lastPathSegment ?: ""
}
