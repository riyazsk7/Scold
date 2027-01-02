package com.scold.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.BuildConfig
import com.scold.app.data.model.ScoldSettings
import com.scold.app.ui.components.DockItemSpec
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidGlassDock
import com.scold.app.ui.components.PlayerActionRegistry
import com.scold.app.ui.components.PlayerPreviewCard
import com.scold.app.ui.components.ScoldBrandMark
import com.scold.app.ui.components.ScoldToastPill
import com.scold.app.ui.components.ToastPillRegistry
import com.scold.app.ui.components.adaptiveGlassSheen
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private enum class SettingsSection(
    val group: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val keywords: String
) {
    Appearance(
        "Personalize",
        "Appearance",
        "Surface theme, glass refraction, palette & font",
        Icons.Rounded.Palette,
        "dark light system theme accent dynamic color background amoled font size density language grid badge refraction glass gradient"
    ),
    Dock(
        "Personalize",
        "Dock & Navigation",
        "Style, indicator, slide physics & animations",
        Icons.Rounded.Tune,
        "dock navigation pill bar indicator lens glow dot slide ios 27 expand icon stretch haptics opacity corner radius margin border labels gear"
    ),
    Home(
        "Personalize",
        "Home Screen",
        "Hero banner, cards, categories & discovery region",
        Icons.Rounded.Home,
        "home screen preview hero cinematic editorial minimal card poster backdrop square radius rank numbers badges view more continue watching favorites sort categories region country"
    ),
    Details(
        "Personalize",
        "Details & Episodes",
        "Layout presets, episode cards & spoiler shield",
        Icons.Rounded.GridView,
        "details layout poster ledger key art stage classic episodes vertical horizontal reverse newest open spoilers hide unwatched"
    ),
    Search(
        "Personalize",
        "Search Screen",
        "Search bar, suggestions, grid & filter badges",
        Icons.Rounded.Search,
        "search screen preview bar style radius grid columns corner radius provider chips recent searches suggestions sort filter badges live typing"
    ),
    Library(
        "Personalize",
        "Library Screen",
        "Layout mode, default tab, counts & badges",
        Icons.Rounded.Bookmark,
        "library screen saved history downloads preview grid list layout columns corner radius tab counts sort row badges"
    ),
    Player(
        "Playback & Media",
        "Video Player",
        "Preview, layouts, icon positions & sliders",
        Icons.Rounded.PlayCircle,
        "default player preview layout cinema minimal netflix apple tv seek bar button shape opacity icon position top center bottom brightness volume slider gesture quality auto hardware acceleration speed aspect ratio seek step double tap orientation next episode resume"
    ),
    SubtitlesAudio(
        "Playback & Media",
        "Subtitles & Audio",
        "Languages, sync offset & caption style",
        Icons.Rounded.Subtitles,
        "subtitle audio language auto sync offset font color opacity outline track"
    ),
    Streaming(
        "Playback & Media",
        "Streaming & Network",
        "Wi-Fi/mobile quality, buffer, DoH & retries",
        Icons.Rounded.Wifi,
        "streaming wifi mobile data saver buffer low latency timeout retry dns cloudflare google user agent"
    ),
    Downloads(
        "Playback & Media",
        "Downloads",
        "Quality, Wi-Fi guard & offline storage",
        Icons.Rounded.Download,
        "download location quality wifi only notification auto manage storage clear"
    ),
    Privacy(
        "System & Data",
        "Privacy",
        "History, cache, temp files & data controls",
        Icons.Rounded.Security,
        "privacy search history watch history cache temp files analytics diagnostics"
    ),
    Notifications(
        "System & Data",
        "Notifications",
        "Downloads, new content, playback & updates",
        Icons.Rounded.Notifications,
        "notifications alerts download playback update new content system"
    ),
    StoragePerformance(
        "System & Data",
        "Storage & Performance",
        "120Hz mode, cache size, battery & cleanup",
        Icons.Rounded.Speed,
        "storage cache size 120hz refresh rate fps performance battery optimization background activity"
    ),
    Extensions(
        "System & Data",
        "Extensions",
        "Repositories, sources, mirror & .cs3 plugins",
        Icons.Rounded.Extension,
        "extensions plugins cs3 repo repository sources manage mirror autoload"
    ),
    About(
        "System & Data",
        "About",
        "Scold info, updates, licenses, logs & reset",
        Icons.Rounded.Info,
        "app version update licenses terms privacy policy about scold github reset default diagnostics logs"
    )
}

private data class TargetSettingsCard(
    val cardTitle: String? = null,
    val token: Int = 0
)

private val LocalTargetSettingsCard = compositionLocalOf { TargetSettingsCard() }

private data class SettingSearchEntry(
    val label: String,
    val section: SettingsSection,
    val keywords: String,
    val cardTitle: String
)

private val ALL_SETTING_ENTRIES = listOf(
    // Appearance
    SettingSearchEntry("UI Surface Theme (Liquid Glass / Solid)", SettingsSection.Appearance, "ui surface theme liquid glass solid translucent blur", "UI Surface Theme"),
    SettingSearchEntry("Theme & Mode (Dark / Light / AMOLED)", SettingsSection.Appearance, "theme mode dark light system amoled palette accent color", "Theme & Palette"),
    SettingSearchEntry("Liquid Glass & Haze Engine", SettingsSection.Appearance, "liquid glass haze translucent blur tone opacity surface border performance profile", "Theme & Palette"),
    SettingSearchEntry("Font Size & Density", SettingsSection.Appearance, "font size scale text density compact typography", "Typography & Layout"),
    SettingSearchEntry("Header Brand Logo", SettingsSection.Appearance, "header brand logo wordmark mark", "Header Brand Logo"),
    SettingSearchEntry("Reload / Loading Icon Style", SettingsSection.Appearance, "reload loading spinner icon animation pull refresh", "Pull-to-Refresh Icon"),
    SettingSearchEntry("Startup Animation Style", SettingsSection.Appearance, "startup splash intro launch opening animation preview", "Opening Animation"),
    SettingSearchEntry("App Icon (Multiple Launcher Icons)", SettingsSection.Appearance, "app icon launcher logo style amoled crimson gold arctic violet", "App Icon"),
    // Dock & Navigation
    SettingSearchEntry("Dock Style", SettingsSection.Dock, "dock pill bar unified minimal split capsule cyber soft glass floating tray", "Style & Indicator"),
    SettingSearchEntry("Dock Size", SettingsSection.Dock, "dock size compact standard large", "Style & Indicator"),
    SettingSearchEntry("Active Indicator Style", SettingsSection.Dock, "indicator liquid lens glow pill dot bar ring aurora underline", "Style & Indicator"),
    SettingSearchEntry("Tab Open Animation", SettingsSection.Dock, "tab animation icon expand ios 27 slide fade", "Style & Indicator"),
    SettingSearchEntry("Show Tab Labels", SettingsSection.Dock, "dock labels names text", "Behavior & Elements"),
    SettingSearchEntry("Elastic Liquid Stretch", SettingsSection.Dock, "elastic liquid stretch mercury droplet", "Behavior & Elements"),
    SettingSearchEntry("Jelly Indicator Animation (On/Off)", SettingsSection.Dock, "jelly wobble squish spring indicator animation", "Behavior & Elements"),
    SettingSearchEntry("Popup Pill / Toast Style", SettingsSection.Dock, "popup pill toast snackbar design notification dynamic island glow neon aurora", "Popup Pill / Toast Style"),
    SettingSearchEntry("Show Settings Gear", SettingsSection.Dock, "settings gear icon dock long press", "Behavior & Elements"),
    SettingSearchEntry("Dock Haptic Feedback", SettingsSection.Dock, "haptic vibration tick", "Behavior & Elements"),
    SettingSearchEntry("Dock Opacity, Radius, Margin & Border", SettingsSection.Dock, "opacity corner radius bottom offset horizontal margin border thickness", "Glass & Geometry"),
    // Home Screen
    SettingSearchEntry("Show Hero Banner", SettingsSection.Home, "hero banner carousel home", "Hero Banner"),
    SettingSearchEntry("All Sources Banner", SettingsSection.Home, "all sources banner selected source hero carousel home", "Hero Banner"),
    SettingSearchEntry("Hero Style (Showcase / Cinematic / Editorial / Minimal)", SettingsSection.Home, "hero style showcase cinematic editorial minimal", "Hero Banner"),
    SettingSearchEntry("Hero Height & Vignette", SettingsSection.Home, "hero height compact standard immersive full vignette darkness", "Hero Banner"),
    SettingSearchEntry("Hero Slide Indicator & Auto-Slide", SettingsSection.Home, "indicator pill dash dots hidden auto slide interval", "Hero Banner"),
    SettingSearchEntry("Hero Title Mode & Watch Now Button", SettingsSection.Home, "title mode logo text watch now button glass outline theme accent", "Hero Banner"),
    SettingSearchEntry("Hero Peek Side Cards & Border", SettingsSection.Home, "peek side cards border spacing corner radius", "Hero Banner"),
    SettingSearchEntry("Keep Watching Style", SettingsSection.Home, "keep watching continue wide backdrop portrait", "Headers, Top Bar & Spacing"),
    SettingSearchEntry("Card Style, Size & Badges", SettingsSection.Home, "card poster backdrop square size radius quality rating rank top 10", "Card Design & Badges"),
    SettingSearchEntry("Categories Bar & Visible Pills", SettingsSection.Home, "categories bar pills movies tv shows originals sports anime live sort liquid glass", "Categories Bar & Sorting"),
    SettingSearchEntry("Default Home Section & Sorting", SettingsSection.Home, "default section content sorting rating year title", "Categories Bar & Sorting"),
    SettingSearchEntry("Default Source", SettingsSection.Home, "default home source movie database provider persist switch source", "Categories Bar & Sorting"),
    SettingSearchEntry("Top Source Pill & Search Shortcut", SettingsSection.Home, "source pill position scale search button vignette auto hide brand logo", "Headers, Top Bar & Spacing"),
    SettingSearchEntry("Sections & Visibility", SettingsSection.Home, "continue watching watchlist favorites row visibility", "Sections & Visibility"),
    // Search Screen
    SettingSearchEntry("Search Bar Style & Corner Radius", SettingsSection.Search, "search bar style liquid glass solid outline radius preview", "Search Bar & Header"),
    SettingSearchEntry("Search Grid Columns & Badges", SettingsSection.Search, "search grid columns poster corner radius rating provider badges default sort", "Results Grid & Badges"),
    // Library Screen
    SettingSearchEntry("Library Layout (Grid / List) & Default Tab", SettingsSection.Library, "library layout grid list saved history downloads default tab preview", "Layout & Tabs"),
    SettingSearchEntry("Library Columns, Sort Row & Badges", SettingsSection.Library, "library columns corner radius tab counts sort row rating provider badges", "Cards & Badges"),
    // Video Player
    SettingSearchEntry("Player Layout Design (8 Layouts)", SettingsSection.Player, "player layout cinema glass stremio nuvio youtube netflix prime video minimal apple tv", "Player Design & Layout"),
    SettingSearchEntry("Pause/Play & Skip Button Design", SettingsSection.Player, "pause play skip button design classic solid glass ring minimal capsule split halo soft square outlined", "Player Design & Layout"),
    SettingSearchEntry("Seek Bar Style", SettingsSection.Player, "seek bar style neon pulse frosted glass capsule white accent glow thin line segmented youtube netflix prime stremio", "Player Design & Layout"),
    SettingSearchEntry("Button Shape & Control Bar Style", SettingsSection.Player, "button shape circle rounded square minimal control bar", "Player Design & Layout"),
    SettingSearchEntry("Auto-Hide Controls & Opacity", SettingsSection.Player, "auto hide timeout opacity scrim darkness", "Player Design & Layout"),
    SettingSearchEntry("Center Play Size & Icon Scale", SettingsSection.Player, "center play size scale icon seek bar thickness", "Player Design & Layout"),
    SettingSearchEntry("Brightness & Volume Sliders / Gestures", SettingsSection.Player, "brightness volume slider gesture sensitivity notification shade", "Brightness & Volume Sliders"),
    SettingSearchEntry("Icon Positions (Top / Bottom)", SettingsSection.Player, "icon positions reorder top bottom bar", "Icon Positions (Top · Bottom)"),
    SettingSearchEntry("Display Elements & Buffering Spinner", SettingsSection.Player, "title logo rating quality source pill timestamp remaining buffering spinner", "Display Elements"),
    SettingSearchEntry("Direct Play & Source Lock", SettingsSection.Player, "direct play movies series continue watching remember source sticky", "Direct Play & Source Lock"),
    SettingSearchEntry("Hardware Acceleration & Playback Engine", SettingsSection.Player, "hardware decoding engine quality", "Engine & Quality"),
    SettingSearchEntry("Playback Behavior & Speed", SettingsSection.Player, "speed seek step double tap orientation resume autoplay next", "Playback Behavior"),
    // Subtitles & Audio
    SettingSearchEntry("Automatic Subtitles & Preferred Language", SettingsSection.SubtitlesAudio, "subtitle audio language auto english hindi japanese", "Languages & Tracks"),
    SettingSearchEntry("Subtitle Style, Size, Color & Offset", SettingsSection.SubtitlesAudio, "subtitle font size color outline background sync offset", "Subtitle Appearance & Sync"),
    // Streaming & Network
    SettingSearchEntry("Wi-Fi & Mobile Streaming Quality", SettingsSection.Streaming, "wifi mobile data quality 4k 1080p 720p saver auto adjust", "Streaming Quality"),
    SettingSearchEntry("Buffering Profile, DoH DNS & Timeout", SettingsSection.Streaming, "buffer low latency dns cloudflare google timeout retries user agent", "Buffering & Network"),
    // Downloads
    SettingSearchEntry("Download Quality & Wi-Fi Only", SettingsSection.Downloads, "download quality wifi only notification", "Download Preferences"),
    SettingSearchEntry("Download Storage Location & Usage", SettingsSection.Downloads, "download storage location usage clear", "Storage Location & Usage"),
    // Privacy
    SettingSearchEntry("Privacy Controls", SettingsSection.Privacy, "privacy analytics diagnostics", "Privacy Controls"),
    SettingSearchEntry("Clear Search & Watch History", SettingsSection.Privacy, "clear search history watch history cache temp", "Clear Data"),
    // Notifications
    SettingSearchEntry("Notification Preferences", SettingsSection.Notifications, "notifications alerts updates new content downloads", "Notification Preferences"),
    // Storage & Performance
    SettingSearchEntry("120Hz High Refresh Rate & Performance Mode", SettingsSection.StoragePerformance, "120hz refresh rate fps battery balanced performance", "Display & Smoothness"),
    SettingSearchEntry("Storage Usage & Clear Cache / Temp", SettingsSection.StoragePerformance, "storage cache size temp clear", "Storage Usage"),
    SettingSearchEntry("Auto-Clear Cache When Limit Reached", SettingsSection.StoragePerformance, "auto clear cache limit mb gb storage", "Storage Usage"),
    SettingSearchEntry("Battery Optimization Exemption", SettingsSection.StoragePerformance, "battery optimization background", "Battery Optimization"),
    // Extensions
    SettingSearchEntry("Manage Sources & Repositories (.cs3)", SettingsSection.Extensions, "extensions plugins cs3 repo repository reload", "Manage Sources & Repositories"),
    SettingSearchEntry("Extension Settings & Mirror Fallback", SettingsSection.Extensions, "autoload repo updates mirror jsdelivr directory url", "Extension Settings"),
    // About & Account
    SettingSearchEntry("App Update & What's New", SettingsSection.About, "update apk version check whats new changelog release notes", "App Update"),
    SettingSearchEntry("Backup, Sync & Export / Import", SettingsSection.About, "sync export import backup file auto sync", "Account & Cloud Sync"),
    SettingSearchEntry("Legal, Licenses & Credits", SettingsSection.About, "licenses terms privacy policy about credits", "Legal & Credits"),
    // Motion & Haptics (Zangetsu / handset-store)
    SettingSearchEntry("Reduced Motion & Instant Transitions", SettingsSection.Appearance, "reduced motion accessibility snap animations disable", "Motion & Tactility"),
    SettingSearchEntry("Staggered List Animations", SettingsSection.Appearance, "stagger list reveal entrance animation cards", "Motion & Tactility"),
    SettingSearchEntry("Global Haptic Feedback", SettingsSection.Appearance, "haptic vibration feedback tactile touch", "Motion & Tactility"),
    SettingSearchEntry("Progressive Status-Bar Blur", SettingsSection.Appearance, "status bar progressive blur haze top edge frost", "Motion & Tactility"),
    // Details & Episodes (Euthopiar / Zangetsu / streamlah)
    SettingSearchEntry("Details Page Layout Style", SettingsSection.Details, "details layout classic poster ledger key art stage", "Layout & Presentation"),
    SettingSearchEntry("Episode List Orientation", SettingsSection.Details, "episode layout vertical horizontal carousel cards", "Episodes & Spoilers"),
    SettingSearchEntry("Reverse Episode Order by Default", SettingsSection.Details, "reverse episodes newest first default sort", "Episodes & Spoilers"),
    SettingSearchEntry("Open Series on Episodes Tab", SettingsSection.Details, "open details episodes tab default", "Episodes & Spoilers"),
    SettingSearchEntry("Hide Unwatched Episode Spoilers", SettingsSection.Details, "hide spoilers blur thumbnail plot unwatched episodes", "Episodes & Spoilers"),
    // Home Discovery & Search
    SettingSearchEntry("Content Discovery Region", SettingsSection.Home, "content region country locale india us uk japan korea global", "Discovery & Region"),
    SettingSearchEntry("Search Suggestions & History Chips", SettingsSection.Search, "search suggestions history chips recent toggle", "Suggestions & Discovery"),
    // Advanced Player Controls (streamlah / Euthopiar)
    SettingSearchEntry("Skip Intro Button Duration", SettingsSection.Player, "skip intro opening op seconds button", "Smart Playback Controls"),
    SettingSearchEntry("Hold-to-Boost Playback Speed", SettingsSection.Player, "hold long press boost speed 2x 1.5x 2.5x 3x", "Smart Playback Controls"),
    SettingSearchEntry("End-Time Finish Clock", SettingsSection.Player, "end time clock finish ends at hh:mm duration", "Smart Playback Controls"),
    SettingSearchEntry("Pause Details Overlay Card", SettingsSection.Player, "pause details overlay title episode delay", "Smart Playback Controls"),
    SettingSearchEntry("Still Watching Prompt", SettingsSection.Player, "still watching prompt binge episode limit", "Smart Playback Controls"),
    SettingSearchEntry("Skip Filler & Recap Episodes", SettingsSection.Player, "skip filler recap anime episodes next", "Smart Playback Controls"),
    SettingSearchEntry("Remember Player Brightness (2h)", SettingsSection.Player, "remember brightness override memory two hours", "Smart Playback Controls"),
    SettingSearchEntry("Dialogue Volume Boost", SettingsSection.Player, "volume boost loudness enhancer audio gain", "Smart Playback Controls"),
    SettingSearchEntry("Auto-Skip Outro Window", SettingsSection.Player, "auto skip outro up next countdown seconds", "Smart Playback Controls"),
    SettingSearchEntry("Rewind Back-Buffer Duration", SettingsSection.Player, "rewind back buffer duration seconds instant seek", "Smart Playback Controls"),
    SettingSearchEntry("Show Raw Provider Stream Names", SettingsSection.Player, "raw stream names unformatted provider filename", "Smart Playback Controls"),
    // Caption Studio (Euthopiar)
    SettingSearchEntry("Caption Studio Font & Styling", SettingsSection.SubtitlesAudio, "subtitle font sans display mono serif bold edge shadow raised depressed position top elevated", "Caption Studio"),
    // Concurrent Downloads (Zangetsu / streamlah)
    SettingSearchEntry("Max Concurrent Downloads", SettingsSection.Downloads, "max concurrent parallel downloads queue limit", "Download Queue")
)

private data class ConfirmAction(
    val title: String,
    val message: String,
    val confirmLabel: String,
    val onConfirm: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: ScoldUiState,
    onClose: () -> Unit = {},
    onUpdateSettings: ((ScoldSettings) -> ScoldSettings) -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onSaveCloudSyncConfig: (String, String) -> Unit = { _, _ -> },
    onClearAuthError: () -> Unit = {},
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onExportBackupJson: () -> String,
    onImportBackupJson: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onResetPreferredSource: () -> Unit,
    onReloadAllPlugins: () -> Unit,
    onClearAllDownloads: () -> Unit,
    onClearSearchHistory: () -> Unit,
    onClearWatchHistory: () -> Unit,
    onClearCache: () -> Unit,
    onClearTempFiles: () -> Unit,
    onResetSettings: () -> Unit,
    onRefreshStorageStats: () -> Unit,
    onPreviewStartupAnimation: () -> Unit = {},
    onOpenRepos: () -> Unit = {},
    onCheckAppUpdates: () -> Unit = {},
    onStartAppUpdateDownload: () -> Unit = {},
    onCancelAppUpdateDownload: () -> Unit = {},
    onInstallAppUpdate: () -> Unit = {},
    onOpenAppUpdateDialog: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeSection by remember { mutableStateOf<SettingsSection?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var targetCard by remember { mutableStateOf(TargetSettingsCard()) }

    var showAuthDialog by remember { mutableStateOf(false) }
    var showCloudConfigDialog by remember { mutableStateOf(false) }
    var showErrorLogDialog by remember { mutableStateOf(false) }
    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingConfirm by remember { mutableStateOf<ConfirmAction?>(null) }

    // Real file Export (Storage Access Framework -> .json file)
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = onExportBackupJson()
                    val out = context.contentResolver.openOutputStream(uri)
                        ?: error("Could not open file for writing")
                    out.bufferedWriter(Charsets.UTF_8).use { writer ->
                        writer.write(json)
                    }
                }
            }
            result.onSuccess {
                onShowMessage("Backup saved to file successfully")
            }.onFailure { err ->
                onShowMessage("Export failed: ${err.message ?: "unknown error"}")
            }
        }
    }

    // Real file Import (Storage Access Framework <- .json file)
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val input = context.contentResolver.openInputStream(uri)
                        ?: error("Could not open selected file")
                    input.bufferedReader(Charsets.UTF_8).use { reader ->
                        reader.readText()
                    }
                }
            }
            result.onSuccess { rawJson ->
                if (rawJson.isBlank()) {
                    onShowMessage("Selected file is empty")
                } else {
                    onImportBackupJson(rawJson)
                }
            }.onFailure { err ->
                onShowMessage("Import failed: ${err.message ?: "could not read file"}")
            }
        }
    }

    LaunchedEffect(activeSection) {
        if (activeSection == SettingsSection.StoragePerformance ||
            activeSection == SettingsSection.Downloads ||
            activeSection == SettingsSection.Privacy
        ) {
            onRefreshStorageStats()
        }
    }

    // Back button inside a Settings category returns to the Settings hub first
    BackHandler(enabled = activeSection != null) {
        activeSection = null
        targetCard = TargetSettingsCard()
    }

    // Confirmation dialog for all destructive actions
    pendingConfirm?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingConfirm = null },
            containerColor = ScoldColors.SurfaceElevated,
            shape = RoundedCornerShape(24.dp),
            title = { Text(action.title, color = ScoldColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(action.message, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                Button(
                    onClick = {
                        action.onConfirm()
                        pendingConfirm = null
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScoldColors.Danger,
                        contentColor = Color.White
                    )
                ) { Text(action.confirmLabel, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingConfirm = null }) {
                    Text("Cancel", color = ScoldColors.TextSecondary)
                }
            }
        )
    }

    infoDialog?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            containerColor = ScoldColors.SurfaceElevated,
            shape = RoundedCornerShape(24.dp),
            title = { Text(title, color = ScoldColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(body, style = MaterialTheme.typography.bodyMedium, lineHeight = 20.sp)
            },
            confirmButton = {
                Button(
                    onClick = { infoDialog = null },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScoldColors.TextPrimary,
                        contentColor = ScoldColors.Background
                    )
                ) { Text("Close", fontWeight = FontWeight.Bold) }
            }
        )
    }

    LaunchedEffect(state.authSuccessToken) {
        if (state.authSuccessToken > 0 && showAuthDialog) {
            showAuthDialog = false
        }
    }

    if (showAuthDialog) {
        EmailAuthDialog(
            isBusy = state.isAuthBusy,
            errorMessage = state.authError,
            cloudConfigured = state.settings.cloudSyncConfig.isConfigured,
            onOpenCloudSetup = {
                showAuthDialog = false
                showCloudConfigDialog = true
            },
            onClearError = onClearAuthError,
            onDismiss = {
                onClearAuthError()
                showAuthDialog = false
            },
            onSignIn = { email, pw -> onSignIn(email, pw) },
            onSignUp = { email, pw, name -> onSignUp(email, pw, name) }
        )
    }

    if (showCloudConfigDialog) {
        var projId by remember { mutableStateOf(state.settings.cloudSyncConfig.firebaseProjectId) }
        var apiKey by remember { mutableStateOf(state.settings.cloudSyncConfig.firebaseApiKey) }
        AlertDialog(
            onDismissRequest = { showCloudConfigDialog = false },
            containerColor = ScoldColors.SurfaceElevated,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Cloud Sync Setup (Firebase)", color = ScoldColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Connect your Firebase project (Email/Password Auth + Cloud Firestore enabled) so email accounts store all user data in the cloud instead of locally.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ScoldColors.TextSecondary,
                        lineHeight = 17.sp
                    )
                    OutlinedTextField(
                        value = projId,
                        onValueChange = { projId = it },
                        label = { Text("Firebase Project ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text("Firebase Web API Key") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCloudSyncConfig(projId, apiKey)
                        showCloudConfigDialog = false
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScoldColors.TextPrimary,
                        contentColor = ScoldColors.Background
                    )
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCloudConfigDialog = false }) {
                    Text("Cancel", color = ScoldColors.TextSecondary)
                }
            }
        )
    }

    if (showErrorLogDialog) {
        val pluginErrors = state.installedPlugins.filter { it.lastError != null }
        val repoErrors = state.repos.filter { it.lastError != null }
        AlertDialog(
            onDismissRequest = { showErrorLogDialog = false },
            containerColor = ScoldColors.SurfaceElevated,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Diagnostics & Errors", color = ScoldColors.TextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (pluginErrors.isEmpty() && repoErrors.isEmpty()) {
                        Text("No repository or plugin errors recorded.", color = ScoldColors.Success)
                    } else {
                        repoErrors.forEach { r ->
                            Text("Repo • ${r.name}: ${r.lastError}", color = ScoldColors.Warning, fontSize = 12.sp)
                        }
                        pluginErrors.forEach { p ->
                            Text("Plugin • ${p.name}: ${p.lastError}", color = ScoldColors.Warning, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showErrorLogDialog = false }) { Text("Close", color = ScoldColors.TextPrimary) }
            }
        )
    }

    AnimatedContent(
        targetState = activeSection,
        transitionSpec = {
            fadeIn(tween(180)) togetherWith fadeOut(tween(150))
        },
        label = "settings_nav",
        modifier = Modifier.fillMaxSize()
    ) { section ->
        if (section == null) {
            // --- Main Settings Hub ---
            val filteredSections = remember(searchQuery) {
                val q = searchQuery.trim().lowercase()
                if (q.isEmpty()) SettingsSection.entries
                else SettingsSection.entries.filter {
                    it.title.lowercase().contains(q) ||
                        it.subtitle.lowercase().contains(q) ||
                        it.keywords.contains(q)
                }
            }

            com.scold.app.ui.components.ScoldPullToRefresh(
                isRefreshing = state.appUpdate.status == com.scold.app.data.model.AppUpdateStatus.CHECKING,
                onRefresh = {
                    onRefreshStorageStats()
                    onCheckAppUpdates()
                },
                iconStyle = state.settings.reloadIconStyle,
                topOffset = 56.dp,
                modifier = Modifier.fillMaxSize()
            ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 72.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "header", contentType = "header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GlassCircleButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                onClick = onClose,
                                size = 38.dp,
                                iconSize = 19.dp,
                                tint = ScoldColors.TextPrimary,
                                containerColor = ScoldColors.GlassFillElevated
                            )
                            Column {
                                Text(
                                    "Settings",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = (-0.6).sp
                                    )
                                )
                                Text(
                                    "${state.activeProviders.size} active sources · ${state.settings.uiSurfaceStyle}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = ScoldColors.TextSecondary)
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = ScoldColors.GlassFillElevated,
                            border = BorderStroke(0.8.dp, ScoldColors.Border),
                            modifier = Modifier.adaptiveGlassSheen(cornerRadius = 18.dp, topAlpha = 0.16f)
                        ) {
                            Text(
                                "v${BuildConfig.VERSION_NAME}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScoldColors.TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                item(key = "search", contentType = "search") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search any setting…", color = ScoldColors.TextMuted, fontSize = 13.5.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ScoldColors.TextSecondary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = ScoldColors.TextSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ScoldColors.GlassFillElevated,
                            unfocusedContainerColor = ScoldColors.GlassFill,
                            focusedBorderColor = ScoldColors.Crimson.copy(alpha = 0.7f),
                            unfocusedBorderColor = ScoldColors.Border,
                            focusedTextColor = ScoldColors.TextPrimary,
                            unfocusedTextColor = ScoldColors.TextPrimary,
                            cursorColor = ScoldColors.Crimson
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Direct matching setting entries while searching
                if (searchQuery.isNotBlank()) {
                    val qLow = searchQuery.trim().lowercase(Locale.US)
                    val matchedEntries = ALL_SETTING_ENTRIES.filter { e ->
                        e.label.lowercase(Locale.US).contains(qLow) ||
                            e.keywords.contains(qLow) ||
                            e.section.title.lowercase(Locale.US).contains(qLow)
                    }.take(16)
                    if (matchedEntries.isNotEmpty()) {
                        item(key = "direct_setting_hits", contentType = "search_hits") {
                            SettingsCard("Matching Settings (${matchedEntries.size})") {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    matchedEntries.forEachIndexed { idx, entry ->
                                        if (idx > 0) {
                                            HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.4f), thickness = 0.6.dp)
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    targetCard = TargetSettingsCard(entry.cardTitle, targetCard.token + 1)
                                                    activeSection = entry.section
                                                    searchQuery = ""
                                                }
                                                .padding(horizontal = 6.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = entry.label,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = ScoldColors.TextPrimary
                                                )
                                                Text(
                                                    text = entry.section.title,
                                                    fontSize = 10.5.sp,
                                                    color = ScoldColors.CrimsonBright,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                            Icon(
                                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = ScoldColors.TextMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Account & Sync Hero Card
                if (searchQuery.isBlank()) {
                    item(key = "account_card", contentType = "account") {
                        AccountSyncCard(
                            state = state,
                            onShowAuth = { showAuthDialog = true },
                            onOpenCloudSetup = { showCloudConfigDialog = true },
                            onSyncNow = onSyncNow,
                            onSignOut = onSignOut,
                            onExport = {
                                val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                runCatching {
                                    exportLauncher.launch("scold-backup-$stamp.json")
                                }.onFailure { err ->
                                    onShowMessage("Could not open file picker: ${err.message}")
                                }
                            },
                            onImport = {
                                runCatching {
                                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                }.onFailure { err ->
                                    onShowMessage("Could not open file picker: ${err.message}")
                                }
                            },
                            onToggleAutoSync = { v -> onUpdateSettings { it.copy(autoSyncOnChange = v) } }
                        )
                    }
                }

                val pendingUpdate = state.appUpdate.availableUpdate
                if (pendingUpdate != null && searchQuery.isBlank()) {
                    item(key = "settings_update_banner", contentType = "update_banner") {
                        com.scold.app.ui.components.LiquidGlassPanel(
                            elevated = true,
                            shape = RoundedCornerShape(22.dp),
                            cornerRadiusForSheen = 22.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenAppUpdateDialog() }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                ScoldColors.Crimson.copy(alpha = 0.22f),
                                                ScoldColors.AccentEnd.copy(alpha = 0.14f)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 15.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ScoldColors.AccentBrush),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Download,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Scold v${pendingUpdate.versionName} Available",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ScoldColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = pendingUpdate.summaryNote
                                            .lineSequence()
                                            .firstOrNull()
                                            ?.removePrefix("•")
                                            ?.trim()
                                            ?.ifBlank { "Tap to view details & update" }
                                            ?: "Tap to view details & update",
                                        fontSize = 11.5.sp,
                                        color = ScoldColors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = ScoldColors.TextPrimary
                                ) {
                                    Text(
                                        text = if (state.appUpdate.status == com.scold.app.data.model.AppUpdateStatus.READY_TO_INSTALL) "Install" else "Update",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ScoldColors.Background,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                val grouped = if (searchQuery.isBlank()) {
                    filteredSections.groupBy { it.group }
                } else {
                    mapOf("Search Results" to filteredSections)
                }

                grouped.forEach { (groupTitle, itemsInGroup) ->
                    item(key = "group_$groupTitle", contentType = "group") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                groupTitle.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                color = ScoldColors.TextMuted,
                                modifier = Modifier.padding(start = 6.dp)
                            )
                            com.scold.app.ui.components.LiquidGlassPanel(
                                shape = RoundedCornerShape(com.scold.app.ui.theme.ScoldDimens.CardRadius),
                                cornerRadiusForSheen = com.scold.app.ui.theme.ScoldDimens.CardRadius,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    itemsInGroup.forEachIndexed { idx, item ->
                                        val isUpdateBadge = item == SettingsSection.About && pendingUpdate != null
                                        val liveTag = when (item) {
                                            SettingsSection.Appearance -> state.settings.uiSurfaceStyle
                                            SettingsSection.Dock -> state.settings.dockStyle
                                            SettingsSection.Home -> state.settings.homeHeroStyle
                                            SettingsSection.Details -> state.settings.streamingPrefs.detailsLayoutStyle
                                            SettingsSection.Search -> state.settings.searchBarStyle
                                            SettingsSection.Library -> state.settings.libraryLayoutMode
                                            SettingsSection.Player -> state.settings.playerLayoutStyle
                                            SettingsSection.Streaming -> state.settings.bufferingProfile
                                            SettingsSection.Downloads -> state.settings.downloadQuality
                                            SettingsSection.SubtitlesAudio -> state.settings.preferredSubtitleLanguage
                                            SettingsSection.StoragePerformance -> formatBytes(state.cacheSizeBytes)
                                            SettingsSection.Extensions -> "${state.installedPlugins.size} installed"
                                            SettingsSection.About -> if (pendingUpdate != null) "Update v${pendingUpdate.versionName}" else "v${BuildConfig.VERSION_NAME}"
                                            else -> null
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    targetCard = TargetSettingsCard()
                                                    activeSection = item
                                                    searchQuery = ""
                                                }
                                                .padding(horizontal = 15.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(13.dp)
                                        ) {
                                            // Sleek dark translucent glass icon badge with crisp PURE WHITE icon
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(13.dp))
                                                    .background(
                                                        if (ScoldColors.isLightMode) Color(0xFF261D17)
                                                        else Color.White.copy(alpha = 0.11f)
                                                    )
                                                    .border(
                                                        0.75.dp,
                                                        Color.White.copy(alpha = if (ScoldColors.isLightMode) 0.12f else 0.22f),
                                                        RoundedCornerShape(13.dp)
                                                    )
                                                    .adaptiveGlassSheen(cornerRadius = 13.dp, topAlpha = 0.20f, isLight = false),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    item.icon,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    item.title,
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                                )
                                                Text(
                                                    item.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (liveTag != null) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(
                                                            when {
                                                                isUpdateBadge -> ScoldColors.CrimsonSoft
                                                                ScoldColors.isLightMode -> Color(0x140E121B)
                                                                else -> Color.White.copy(alpha = 0.08f)
                                                            }
                                                        )
                                                        .border(
                                                            0.6.dp,
                                                            if (isUpdateBadge) ScoldColors.CrimsonBright.copy(alpha = 0.65f)
                                                            else ScoldColors.Border.copy(alpha = 0.8f),
                                                            CircleShape
                                                        )
                                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        liveTag,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (isUpdateBadge) ScoldColors.CrimsonBright else ScoldColors.TextSecondary,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                            Icon(
                                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = ScoldColors.TextSecondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        if (idx < itemsInGroup.lastIndex) {
                                            HorizontalDivider(
                                                color = ScoldColors.Border.copy(alpha = 0.50f),
                                                modifier = Modifier.padding(start = 68.dp, end = 16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (filteredSections.isEmpty()) {
                    item(key = "no_results") {
                        Text(
                            "No settings matched \"$searchQuery\"",
                            color = ScoldColors.TextMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 24.dp, horizontal = 8.dp)
                        )
                    }
                }
            }
            }
        } else {
            // --- Dedicated Settings Sub-Screen ---
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCircleButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = {
                            activeSection = null
                            targetCard = TargetSettingsCard()
                        },
                        size = 38.dp,
                        iconSize = 20.dp,
                        tint = ScoldColors.TextPrimary,
                        containerColor = ScoldColors.SurfaceElevated
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(section.title, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 21.sp))
                        Text(section.subtitle, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                com.scold.app.ui.components.ScoldPullToRefresh(
                    isRefreshing = false,
                    onRefresh = {
                        onRefreshStorageStats()
                        onCheckAppUpdates()
                    },
                    iconStyle = state.settings.reloadIconStyle,
                    topOffset = 12.dp,
                    modifier = Modifier.weight(1f)
                ) {
                CompositionLocalProvider(LocalTargetSettingsCard provides targetCard) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (section) {
                        SettingsSection.Appearance -> {
                            item {
                                val popularArtUrls = remember(state.heroItems, state.homeSections) {
                                    (state.heroItems + state.homeSections.flatMap { it.items })
                                        .mapNotNull { it.backgroundUrl?.takeIf { u -> u.isNotBlank() } ?: it.posterUrl?.takeIf { u -> u.isNotBlank() } }
                                        .distinct()
                                        .take(20)
                                }
                                AppearanceSectionContent(state.settings, popularArtUrls, onUpdateSettings, onPreviewStartupAnimation)
                            }
                            item {
                                val p = state.settings.streamingPrefs
                                SettingsCard("Motion & Tactility") {
                                    ToggleRow(
                                        "Reduced Motion",
                                        "Replace elastic spring animations with instant, accessible transitions.",
                                        p.reducedMotion
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(reducedMotion = v)) } }
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ToggleRow(
                                        "Staggered List Animations",
                                        "Smoothly cascade rows and posters into view as screens open.",
                                        p.listStaggerAnimations
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(listStaggerAnimations = v)) } }
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ToggleRow(
                                        "Global Haptic Feedback",
                                        "Tactile micro-ticks on buttons, segmented capsules, and toggles.",
                                        p.hapticFeedbackEnabled
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(hapticFeedbackEnabled = v)) } }
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ToggleRow(
                                        "Progressive Status-Bar Blur",
                                        "Apply a soft frosted edge blur behind the top status bar while scrolling.",
                                        p.showStatusBarProgressiveBlur
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(showStatusBarProgressiveBlur = v)) } }
                                }
                            }
                        }
                        SettingsSection.Dock -> item {
                            DockSectionContent(state.settings, onUpdateSettings)
                        }
                        SettingsSection.Player -> {
                            item {
                                VideoPlayerSectionContent(
                                    s = state.settings,
                                    savedMediaSourceCount = state.mediaSources.size,
                                    onUpdate = onUpdateSettings,
                                    onResetPreferredSource = onResetPreferredSource
                                )
                            }
                            item {
                                val p = state.settings.streamingPrefs
                                SettingsCard("Smart Playback Controls") {
                                    ChipSelector(
                                        "Skip Intro Jump",
                                        listOf("Off", "60s", "85s", "90s", "120s"),
                                        if (p.skipIntroSeconds == 0) "Off" else "${p.skipIntroSeconds}s"
                                    ) { v ->
                                        val sec = if (v == "Off") 0 else v.removeSuffix("s").toIntOrNull() ?: 85
                                        onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(skipIntroSeconds = sec)) }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    ToggleRow(
                                        "Hold-to-Boost Speed",
                                        "Press and hold the video surface to temporarily speed up playback.",
                                        p.holdToBoostSpeed
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(holdToBoostSpeed = v)) } }
                                    if (p.holdToBoostSpeed) {
                                        Spacer(Modifier.height(6.dp))
                                        ChipSelector(
                                            "Boost Multiplier",
                                            listOf("1.5x", "2.0x", "2.5x", "3.0x"),
                                            "${"%.1f".format(p.boostSpeedMultiplier)}x"
                                        ) { v ->
                                            val mult = v.removeSuffix("x").toFloatOrNull() ?: 2.0f
                                            onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(boostSpeedMultiplier = mult)) }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ToggleRow(
                                        "End-Time Finish Clock",
                                        "Display the exact clock time playback finishes (e.g. Ends 22:45).",
                                        p.showEndTimeClock
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(showEndTimeClock = v)) } }
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ToggleRow(
                                        "Pause Details Overlay",
                                        "Show a clean title and progress card after pausing playback.",
                                        p.showPauseDetailsOverlay
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(showPauseDetailsOverlay = v)) } }
                                    if (p.showPauseDetailsOverlay) {
                                        Spacer(Modifier.height(6.dp))
                                        ChipSelector(
                                            "Pause Card Delay",
                                            listOf("1s", "2s", "3s", "5s"),
                                            "${p.pauseDetailsDelaySeconds}s"
                                        ) { v ->
                                            val sec = v.removeSuffix("s").toIntOrNull() ?: 3
                                            onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(pauseDetailsDelaySeconds = sec)) }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ChipSelector(
                                        "Auto-Skip Outro Window",
                                        listOf("Off", "30s", "60s", "90s"),
                                        if (p.autoSkipOutroSeconds == 0) "Off" else "${p.autoSkipOutroSeconds}s"
                                    ) { v ->
                                        val sec = if (v == "Off") 0 else v.removeSuffix("s").toIntOrNull() ?: 0
                                        onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(autoSkipOutroSeconds = sec)) }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    ChipSelector(
                                        "Still Watching Prompt",
                                        listOf("Off", "3 eps", "5 eps", "8 eps"),
                                        if (p.stillWatchingPromptEpisodes == 0) "Off" else "${p.stillWatchingPromptEpisodes} eps"
                                    ) { v ->
                                        val cnt = if (v == "Off") 0 else v.removeSuffix(" eps").toIntOrNull() ?: 0
                                        onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(stillWatchingPromptEpisodes = cnt)) }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    ToggleRow(
                                        "Skip Filler & Recap Episodes",
                                        "Jump past episodes labeled filler or recap when advancing automatically.",
                                        p.skipFillerEpisodes
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(skipFillerEpisodes = v)) } }
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ToggleRow(
                                        "Remember Brightness (2 Hours)",
                                        "Restore your last player screen brightness when opening another video soon.",
                                        p.rememberBrightnessOverride
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(rememberBrightnessOverride = v)) } }
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ToggleRow(
                                        "Dialogue Volume Boost",
                                        "Apply subtle hardware loudness enhancement for quiet streams.",
                                        p.playerDefaultVolumeBoost
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(playerDefaultVolumeBoost = v)) } }
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ToggleRow(
                                        "Show Raw Stream Names",
                                        "Display unmodified filenames from providers inside the player sidebar.",
                                        p.showStreamRawNames
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(showStreamRawNames = v)) } }
                                    Spacer(Modifier.height(10.dp))
                                    ChipSelector(
                                        "Rewind Back-Buffer",
                                        listOf("10s", "30s", "60s", "120s"),
                                        "${p.rewindBufferSeconds}s"
                                    ) { v ->
                                        val sec = v.removeSuffix("s").toIntOrNull() ?: 30
                                        onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(rewindBufferSeconds = sec)) }
                                    }
                                }
                            }
                        }
                        SettingsSection.Streaming -> item {
                            StreamingSectionContent(state.settings, onUpdateSettings)
                        }
                        SettingsSection.Downloads -> {
                            item {
                                DownloadsSectionContent(
                                    state = state,
                                    onUpdateSettings = onUpdateSettings,
                                    onClearDownloads = {
                                        pendingConfirm = ConfirmAction(
                                            "Clear all downloads?",
                                            "This permanently deletes all downloaded movies and episodes (${formatBytes(state.downloadStorageBytes)}) from this device.",
                                            "Delete All",
                                            onClearAllDownloads
                                        )
                                    }
                                )
                            }
                            item {
                                val p = state.settings.streamingPrefs
                                SettingsCard("Download Queue") {
                                    ChipSelector(
                                        "Max Concurrent Downloads",
                                        listOf("1", "2", "3", "4"),
                                        "${p.maxConcurrentDownloads}"
                                    ) { v ->
                                        val cnt = v.toIntOrNull() ?: 2
                                        onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(maxConcurrentDownloads = cnt)) }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Additional episodes wait in queue and start automatically as active downloads finish.",
                                        style = com.scold.app.ui.theme.ScoldType.BodySmall,
                                        color = ScoldColors.TextSecondary
                                    )
                                }
                            }
                        }
                        SettingsSection.Home -> {
                            item {
                                HomeScreenSectionContent(state.settings, state.activeProviders, onUpdateSettings)
                            }
                            item {
                                val p = state.settings.streamingPrefs
                                SettingsCard("Discovery & Region") {
                                    ChipSelector(
                                        "Content Region",
                                        listOf("Auto", "IN", "US", "GB", "JP", "KR", "GLOBAL"),
                                        p.contentRegion
                                    ) { v ->
                                        onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(contentRegion = v)) }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Tailors catalog metadata preferences for your region without restricting installed sources.",
                                        style = com.scold.app.ui.theme.ScoldType.BodySmall,
                                        color = ScoldColors.TextSecondary
                                    )
                                }
                            }
                        }
                        SettingsSection.Details -> item {
                            val p = state.settings.streamingPrefs
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                SettingsCard("Layout & Presentation") {
                                    ChipSelector(
                                        "Details Layout Preset",
                                        listOf("Poster Ledger", "Classic", "Key-Art Stage"),
                                        p.detailsLayoutStyle
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(detailsLayoutStyle = v)) } }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Poster Ledger matches the sleek Hardware UI metric ledger and 4-column quick action grid.",
                                        style = com.scold.app.ui.theme.ScoldType.BodySmall,
                                        color = ScoldColors.TextSecondary
                                    )
                                }
                                SettingsCard("Episodes & Spoilers") {
                                    ChipSelector(
                                        "Episode Orientation",
                                        listOf("Vertical", "Horizontal"),
                                        p.episodeLayoutStyle
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(episodeLayoutStyle = v)) } }
                                    Spacer(Modifier.height(8.dp))
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ToggleRow(
                                        "Reverse Episodes by Default",
                                        "List the newest episodes first whenever opening a series.",
                                        p.reverseEpisodesDefault
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(reverseEpisodesDefault = v)) } }
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ToggleRow(
                                        "Open Series on Episodes Tab",
                                        "Jump directly to the Episodes tab instead of Overview for TV shows.",
                                        p.openDetailsOnEpisodes
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(openDetailsOnEpisodes = v)) } }
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ToggleRow(
                                        "Hide Unwatched Spoilers",
                                        "Blur thumbnails and hide plot summaries for episodes you have not finished.",
                                        p.hideSpoilers
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(hideSpoilers = v)) } }
                                }
                            }
                        }
                        SettingsSection.Search -> {
                            item {
                                SearchScreenSectionContent(state.settings, onUpdateSettings)
                            }
                            item {
                                val p = state.settings.streamingPrefs
                                SettingsCard("Suggestions & Discovery") {
                                    ToggleRow(
                                        "Search Suggestions & History",
                                        "Show recent queries and quick discovery chips before typing.",
                                        p.searchSuggestionsEnabled
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(searchSuggestionsEnabled = v)) } }
                                }
                            }
                        }
                        SettingsSection.Library -> item {
                            LibraryScreenSectionContent(state.settings, onUpdateSettings)
                        }
                        SettingsSection.SubtitlesAudio -> {
                            item {
                                SubtitlesAudioSectionContent(state.settings, onUpdateSettings)
                            }
                            item {
                                val p = state.settings.streamingPrefs
                                SettingsCard("Caption Studio") {
                                    ChipSelector(
                                        "Font Family",
                                        listOf("Sans", "Display", "Mono", "Serif"),
                                        p.subtitleFontStyle
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(subtitleFontStyle = v)) } }
                                    Spacer(Modifier.height(10.dp))
                                    ChipSelector(
                                        "Edge Style",
                                        listOf("None", "Outline", "Drop Shadow", "Raised", "Depressed"),
                                        p.subtitleEdgeStyle
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(subtitleEdgeStyle = v)) } }
                                    Spacer(Modifier.height(10.dp))
                                    ChipSelector(
                                        "Vertical Position",
                                        listOf("Bottom", "Elevated", "Top"),
                                        p.subtitleVerticalPosition
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(subtitleVerticalPosition = v)) } }
                                    Spacer(Modifier.height(8.dp))
                                    HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.25f), thickness = 0.6.dp)
                                    ToggleRow(
                                        "Bold Subtitles",
                                        "Render captions with heavier stroke weight for bright scenes.",
                                        p.subtitleBold
                                    ) { v -> onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(subtitleBold = v)) } }
                                }
                            }
                        }
                        SettingsSection.Privacy -> item {
                            PrivacySectionContent(
                                state = state,
                                onUpdateSettings = onUpdateSettings,
                                onClearSearch = {
                                    pendingConfirm = ConfirmAction(
                                        "Clear search history?",
                                        "All saved recent search queries will be removed.",
                                        "Clear",
                                        onClearSearchHistory
                                    )
                                },
                                onClearHistory = {
                                    pendingConfirm = ConfirmAction(
                                        "Clear watch history?",
                                        "Your Continue Watching list and saved resume timestamps will be cleared.",
                                        "Clear",
                                        onClearWatchHistory
                                    )
                                },
                                onClearCache = {
                                    pendingConfirm = ConfirmAction(
                                        "Clear image & network cache?",
                                        "Frees ${formatBytes(state.cacheSizeBytes)} of cached posters and network data.",
                                        "Clear Cache",
                                        onClearCache
                                    )
                                },
                                onClearTemp = {
                                    pendingConfirm = ConfirmAction(
                                        "Clear temporary files?",
                                        "Deletes leftover temporary cache files without affecting installed extensions or downloads.",
                                        "Clean Up",
                                        onClearTempFiles
                                    )
                                }
                            )
                        }
                        SettingsSection.Notifications -> item {
                            NotificationsSectionContent(
                                settings = state.settings,
                                onUpdateSettings = onUpdateSettings,
                                onOpenSystemNotifications = {
                                    runCatching {
                                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        }
                                        context.startActivity(intent)
                                    }
                                }
                            )
                        }
                        SettingsSection.StoragePerformance -> item {
                            StoragePerformanceSectionContent(
                                state = state,
                                onUpdateSettings = onUpdateSettings,
                                onClearCache = {
                                    pendingConfirm = ConfirmAction(
                                        "Clear cache?",
                                        "Frees ${formatBytes(state.cacheSizeBytes)} of cached images and temporary files.",
                                        "Clear",
                                        onClearCache
                                    )
                                },
                                onClearTemp = onClearTempFiles,
                                onOpenBatterySettings = {
                                    runCatching {
                                        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                        context.startActivity(intent)
                                    }.onFailure {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                    data = Uri.fromParts("package", context.packageName, null)
                                                }
                                            )
                                        }
                                    }
                                }
                            )
                        }
                        SettingsSection.Extensions -> item {
                            ExtensionsSectionContent(
                                state = state,
                                onUpdateSettings = onUpdateSettings,
                                onReloadAllPlugins = onReloadAllPlugins,
                                onOpenRepos = onOpenRepos
                            )
                        }
                        SettingsSection.About -> item {
                            AboutSectionContent(
                                state = state,
                                onUpdateSettings = onUpdateSettings,
                                onShowErrorLogs = { showErrorLogDialog = true },
                                onCheckUpdates = onCheckAppUpdates,
                                onStartUpdateDownload = onStartAppUpdateDownload,
                                onCancelUpdateDownload = onCancelAppUpdateDownload,
                                onInstallUpdate = onInstallAppUpdate,
                                onOpenUpdateDialog = onOpenAppUpdateDialog,
                                onShowLicenses = {
                                    infoDialog = "Open-Source Licenses" to
                                        "Scold is built with amazing open-source software:\n\n" +
                                        "• Jetpack Compose & Material 3 (Apache 2.0)\n" +
                                        "• AndroidX Media3 ExoPlayer (Apache 2.0)\n" +
                                        "• OkHttp & DNS-over-HTTPS (Apache 2.0)\n" +
                                        "• Coil Image Loader (Apache 2.0)\n" +
                                        "• Gson (Apache 2.0)\n" +
                                        "• CloudStream 3 API Library (GPL-3.0)\n" +
                                        "• NiceHttp (Apache 2.0)"
                                },
                                onShowTerms = {
                                    infoDialog = "Terms & Conditions" to
                                        "Scold is a media player and extension host. It does not bundle, host, or distribute any media content.\n\n" +
                                        "Users are solely responsible for the third-party repositories and extensions they choose to add and for complying with local laws in their region."
                                },
                                onShowPrivacyPolicy = {
                                    infoDialog = "Privacy Policy" to
                                        "Scold collects ZERO telemetry, analytics, or advertising identifiers.\n\n" +
                                        "All watch history, watchlist items, downloads, and settings are stored locally on your device. You can back them up or restore them anytime using JSON files."
                                },
                                onShowAbout = {
                                    infoDialog = "About Scold" to
                                        "Scold v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})\n\n" +
                                        "A fast, obsidian-glass Android streaming app built for CloudStream 3 repositories and .cs3 extensions.\n\n" +
                                        "Source: github.com/riyazsk7/Scold"
                                },
                                onResetSettings = {
                                    pendingConfirm = ConfirmAction(
                                        "Reset all settings?",
                                        "Restores all preferences (theme, player, streaming, home, subtitles, notifications) to factory defaults. Your repos, downloads, and saved list will NOT be deleted.",
                                        "Reset",
                                        onResetSettings
                                    )
                                }
                            )
                        }
                    }
                }
                }
                }
            }
        }
    }
}

// --- 1. Appearance ---
@Composable
private fun AppearanceSectionContent(
    s: ScoldSettings,
    popularArtUrls: List<String>,
    onUpdate: ((ScoldSettings) -> ScoldSettings) -> Unit,
    onPreviewStartupAnimation: () -> Unit = {}
) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsCard("UI Surface Theme") {
            Text(
                "Changes the material across panels, dock, pills, bars, dialogs, and controls instantly.",
                style = MaterialTheme.typography.bodySmall,
                color = ScoldColors.TextSecondary
            )
            Spacer(Modifier.height(12.dp))
            val options = listOf(
                Triple(
                    "Liquid Glass",
                    "Translucent & glossy",
                    if (ScoldColors.isAmoledMode) Brush.linearGradient(listOf(Color(0xD90A0A0E), Color(0xD9000000)))
                    else if (ScoldColors.glassColorTone == "Light Translucent") Brush.linearGradient(listOf(Color(0x48FFFFFF), Color(0x28E2E8F0)))
                    else Brush.linearGradient(listOf(ScoldColors.GlassFillElevated, ScoldColors.GlassFill))
                ),
                Triple(
                    "Solid",
                    "Opaque & crisp",
                    Brush.verticalGradient(listOf(ScoldColors.SurfaceElevated, ScoldColors.Background))
                )
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                options.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { (name, desc, previewBrush) ->
                            val selected = s.uiSurfaceStyle == name
                            val previewFill = if (ScoldColors.isLightMode) {
                                when (name) {
                                    "Solid" -> Brush.verticalGradient(listOf(Color.White, Color.White))
                                    else -> Brush.linearGradient(listOf(Color(0xDDFFFFFF), Color(0xAAE2E8F0)))
                                }
                            } else previewBrush
                            val previewBorder = when {
                                selected -> ScoldColors.Crimson
                                ScoldColors.isLightMode -> Color(0x220E121B)
                                name == "Liquid Glass" -> ScoldColors.GlassPearlHighlight.copy(alpha = 0.36f)
                                else -> ScoldColors.Border
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(previewFill, RoundedCornerShape(16.dp))
                                    .border(
                                        width = if (selected) 1.6.dp else 0.9.dp,
                                        color = previewBorder,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { onUpdate { it.copy(uiSurfaceStyle = name) } }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (name) {
                                                    "Liquid Glass" -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.45f), ScoldColors.Crimson.copy(alpha = 0.5f)))
                                                    else -> Brush.verticalGradient(listOf(ScoldColors.Crimson, ScoldColors.Crimson))
                                                }
                                            )
                                    )
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(ScoldColors.Crimson),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoldColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = desc,
                                    fontSize = 10.sp,
                                    color = ScoldColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (rowItems.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        SettingsCard("Theme & Palette") {
            ChipSelector("Theme Mode", listOf("Dark", "Light", "System"), s.themeMode) { m ->
                onUpdate { it.copy(themeMode = m) }
            }
            Spacer(Modifier.height(14.dp))
            Text("Movie & Background Themes", style = MaterialTheme.typography.titleMedium)
            Text(
                "${ScoldColors.movieThemes.size} themes · cinema palettes & matching ambient glow",
                style = MaterialTheme.typography.bodySmall,
                color = ScoldColors.TextMuted
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ScoldColors.movieThemes, key = { it.name }) { theme ->
                    val selected = s.backgroundStyle == theme.name
                    Column(
                        modifier = Modifier
                            .width(126.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(theme.background, theme.surfaceElevated, theme.orbB.copy(alpha = 0.55f))
                                ),
                                RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = if (selected) 1.8.dp else 0.9.dp,
                                color = if (selected) ScoldColors.Crimson else Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onUpdate { it.copy(backgroundStyle = theme.name) } }
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(theme.orbA)
                                        .border(0.6.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(theme.orbB)
                                        .border(0.6.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                                )
                            }
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(ScoldColors.Crimson),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(10.dp))
                                }
                            }
                        }
                        Text(
                            text = theme.name,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF6F7F9),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = theme.tagline,
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.68f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Gradient Color Preset", style = MaterialTheme.typography.titleMedium)
            Text(
                "${ScoldColors.gradientPresets.size} presets · tap any swatch to recolor gradients live",
                style = MaterialTheme.typography.bodySmall,
                color = ScoldColors.TextMuted
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ScoldColors.gradientPresets, key = { it.name }) { preset ->
                    val selected = s.gradientPreset == preset.name
                    val swatchColors = if (preset.name == "Auto") {
                        listOf(ScoldColors.Crimson, ScoldColors.GradientMid, ScoldColors.AccentEnd)
                    } else {
                        listOf(preset.start, preset.mid, preset.end)
                    }
                    val isBrightPreset = preset.name == "Arctic Ice" || preset.name == "Champagne" || preset.name == "Nordic Frost" || preset.name == "Mint Breeze" || preset.name == "Lavender Haze"
                    val presetInk = if (isBrightPreset) Color(0xFF17120E) else Color.White
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                ScoldColors.buildGradientBrush(swatchColors, s.gradientStyle),
                                CircleShape
                            )
                            .border(
                                width = if (selected) 2.dp else 0.9.dp,
                                color = if (selected) (if (isBrightPreset) Color(0xFF17120E) else Color.White) else Color.White.copy(alpha = 0.28f),
                                shape = CircleShape
                            )
                            .clickable { onUpdate { it.copy(gradientPreset = preset.name) } }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = presetInk, modifier = Modifier.size(13.dp))
                        }
                        Text(
                            text = preset.name,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = presetInk,
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Liquid Glass & Haze Engine", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Combines AndroidLiquidGlass (AGSL lens refraction) + Haze (real-time background blur) with zero duplicate blur passes.",
                fontSize = 10.5.sp,
                color = ScoldColors.TextSecondary
            )
            Spacer(Modifier.height(8.dp))
            com.scold.app.ui.components.LiquidGlassLivePreview()
            Spacer(Modifier.height(10.dp))
            val lg = s.liquidGlassConfig
            ToggleRow(
                "Enable Liquid Glass",
                "Master switch for optical glass rendering across all screens",
                lg.enabled
            ) { v -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(enabled = v)) } }
            ToggleRow(
                "Background Blur (Haze)",
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "Real-time GPU blur behind bars, sheets, dialogs & cards"
                else "Requires Android 12+ (uses translucent glass fallback)",
                lg.backgroundBlurEnabled
            ) { v -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(backgroundBlurEnabled = v)) } }
            ToggleRow(
                "Battery Saver Mode",
                "Disables real-time GPU blur & refraction shaders to save power",
                lg.batterySaver
            ) { v -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(batterySaver = v)) } }
            Spacer(Modifier.height(6.dp))
            ChipSelector(
                "Rendering Quality Profile",
                com.scold.app.ui.components.GlassPerformanceProfile.options,
                if (lg.batterySaver) "Battery Saver" else lg.renderQuality
            ) { q ->
                onUpdate {
                    it.copy(
                        liquidGlassConfig = it.liquidGlassConfig.copy(
                            renderQuality = q,
                            batterySaver = q == "Battery Saver"
                        )
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            ChipSelector(
                "Glass Theme",
                listOf("Auto", "Light", "Dark"),
                lg.themeMode
            ) { tm -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(themeMode = tm)) } }
            Spacer(Modifier.height(8.dp))
            SliderSettingRow(
                title = "Blur Intensity",
                valueLabel = "${lg.blurRadiusDp.roundToInt()} dp",
                value = lg.blurRadiusDp,
                valueRange = 0f..40f,
                subtitle = "Background blur radius for Haze and Backdrop layers"
            ) { v -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(blurRadiusDp = v)) } }
            SliderSettingRow(
                title = "Glass Transparency",
                valueLabel = "${(lg.transparency * 100f).roundToInt()}%",
                value = lg.transparency,
                valueRange = 0.15f..0.95f,
                subtitle = "Lower values reveal more of the blurred background"
            ) { v -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(transparency = v)) } }
            SliderSettingRow(
                title = "Glass Tint Strength",
                valueLabel = "${(lg.tintStrength * 100f).roundToInt()}%",
                value = lg.tintStrength,
                valueRange = 0f..0.70f,
                subtitle = "Balances tint wash over blurred content"
            ) { v -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(tintStrength = v)) } }
            SliderSettingRow(
                title = "Border Intensity",
                valueLabel = "${(lg.borderIntensity * 100f).roundToInt()}%",
                value = lg.borderIntensity,
                valueRange = 0f..2.0f,
                subtitle = "Adjusts edge glass rim & bevel brightness"
            ) { v -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(borderIntensity = v)) } }
            SliderSettingRow(
                title = "Highlight Intensity",
                valueLabel = "${(lg.highlightIntensity * 100f).roundToInt()}%",
                value = lg.highlightIntensity,
                valueRange = 0f..2.0f,
                subtitle = "Controls specular light reflection & inner highlight"
            ) { v -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(highlightIntensity = v)) } }
            SliderSettingRow(
                title = "Shadow Intensity",
                valueLabel = "${(lg.shadowIntensity * 100f).roundToInt()}%",
                value = lg.shadowIntensity,
                valueRange = 0f..2.0f,
                subtitle = "Adjusts natural floating depth shadows"
            ) { v -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(shadowIntensity = v)) } }
            SliderSettingRow(
                title = "Glass Corner Radius",
                valueLabel = "${lg.cornerRadiusDp} dp",
                value = lg.cornerRadiusDp.toFloat(),
                valueRange = 8f..36f,
                subtitle = "Global rounding for unified glass cards & previews"
            ) { v -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(cornerRadiusDp = v.roundToInt())) } }
            SliderSettingRow(
                title = "Animation Duration",
                valueLabel = "${lg.animationDurationMs} ms",
                value = lg.animationDurationMs.toFloat(),
                valueRange = 80f..600f,
                subtitle = "Smooth transition speed for blur & transparency changes"
            ) { v -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(animationDurationMs = v.roundToInt())) } }
            SliderSettingRow(
                title = "Animation Intensity",
                valueLabel = "${(lg.animationIntensity * 100f).roundToInt()}%",
                value = lg.animationIntensity,
                valueRange = 0f..1.5f,
                subtitle = "Strength of glass press scale & transition motion"
            ) { v -> onUpdate { it.copy(liquidGlassConfig = it.liquidGlassConfig.copy(animationIntensity = v)) } }
            Spacer(Modifier.height(10.dp))
            ToggleRow(
                "Dynamic colors (Material You)",
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "Match app accents to your Android wallpaper"
                else "Requires Android 12 or newer",
                s.dynamicColors
            ) { v -> onUpdate { it.copy(dynamicColors = v) } }
            Spacer(Modifier.height(10.dp))
            Text("Accent Color", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ScoldColors.accentOptions.forEach { (name, color) ->
                    val selected = !s.dynamicColors && s.accentTheme == name
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) ScoldColors.TextPrimary else Color.White.copy(alpha = 0.25f),
                                shape = CircleShape
                            )
                            .clickable { onUpdate { it.copy(accentTheme = name, dynamicColors = false, gradientPreset = "Auto") } },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = name, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        SettingsCard("Typography & Layout") {
            val fontLabel = when {
                s.fontScale <= 0.92f -> "Compact"
                s.fontScale >= 1.18f -> "XL"
                s.fontScale >= 1.08f -> "Large"
                else -> "Normal"
            }
            ChipSelector("Font Size", listOf("Compact", "Normal", "Large", "XL"), fontLabel) { f ->
                val v = when (f) {
                    "Compact" -> 0.9f
                    "Large" -> 1.1f
                    "XL" -> 1.2f
                    else -> 1.0f
                }
                onUpdate { it.copy(fontScale = v) }
            }
            Spacer(Modifier.height(10.dp))
            ChipSelector("UI Density", listOf("Compact", "Comfortable", "Spacious"), s.uiDensity) { d ->
                onUpdate { it.copy(uiDensity = d) }
            }
            Spacer(Modifier.height(10.dp))
            DropdownSettingRow(
                "App Language",
                listOf("System", "English", "Hindi", "Spanish", "French", "Japanese"),
                s.appLanguage
            ) { l -> onUpdate { it.copy(appLanguage = l) } }
            Spacer(Modifier.height(10.dp))
            ChipSelector("Poster Grid Columns", listOf("2", "3", "4"), s.posterGridColumns.toString()) { c ->
                onUpdate { it.copy(posterGridColumns = c.toIntOrNull() ?: 3) }
            }
        }

        SettingsCard("Header Brand Logo") {
            Text(
                "Choose a unique icon & wordmark style for the top bar on Home.",
                style = MaterialTheme.typography.bodySmall,
                color = ScoldColors.TextSecondary
            )
            Spacer(Modifier.height(10.dp))
            val brandAccent = ScoldColors.CrimsonBright.takeIf { s.accentTheme != "Arctic" }
                ?: Color(0xFFF5B942)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                com.scold.app.ui.components.HEADER_BRAND_STYLES.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { styleName ->
                            val selected = s.homeBrandStyle == styleName
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) Color(0xFF1A1D22) else Color(0xFF111317),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 0.8.dp,
                                        color = if (selected) brandAccent else Color.White.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onUpdate { it.copy(homeBrandStyle = styleName) } }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier.height(30.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    com.scold.app.ui.components.ScoldHeaderBrand(
                                        style = styleName,
                                        primaryColor = Color.White,
                                        accentColor = brandAccent,
                                        height = 20.dp
                                    )
                                }
                                Text(
                                    text = styleName,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else ScoldColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        SettingsCard("Pull-to-Refresh Icon") {
            Text(
                "Choose the animated reload icon shown when you swipe down to refresh any page.",
                style = MaterialTheme.typography.bodySmall,
                color = ScoldColors.TextSecondary
            )
            Spacer(Modifier.height(10.dp))
            val iconAccent = ScoldColors.CrimsonBright
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                com.scold.app.ui.components.RELOAD_ICON_STYLES.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { styleName ->
                            val selected = s.reloadIconStyle == styleName
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) ScoldColors.SurfaceElevated else ScoldColors.Background.copy(alpha = 0.55f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 0.8.dp,
                                        color = if (selected) iconAccent else Color.White.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onUpdate { it.copy(reloadIconStyle = styleName) } }
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier.height(28.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    com.scold.app.ui.components.ReloadIconGraphic(
                                        style = styleName,
                                        size = 24.dp,
                                        color = if (selected) iconAccent else Color.White.copy(alpha = 0.85f),
                                        secondaryColor = Color.White,
                                        isSpinning = selected
                                    )
                                }
                                Text(
                                    text = styleName,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) ScoldColors.TextPrimary else ScoldColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        SettingsCard("Opening Animation") {
            // Subtle preview header with unique SCOLD display wordmark
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF14161A), Color(0xFF0A0B0D)))
                    )
                    .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                com.scold.app.ui.components.ScoldWordmark(
                    height = 28.dp,
                    primaryColor = Color.White,
                    accentColor = ScoldColors.CrimsonBright.takeIf { s.accentTheme != "Arctic" }
                        ?: Color(0xFFF5B942),
                    glowAlpha = 0.65f
                )
            }
            Spacer(Modifier.height(10.dp))
            ToggleRow(
                title = "Opening Animation",
                subtitle = "Play cinematic Scold intro when opening the app",
                checked = s.startupAnimationEnabled,
                onCheckedChange = { enabled -> onUpdate { it.copy(startupAnimationEnabled = enabled) } }
            )
            AnimatedVisibility(visible = s.startupAnimationEnabled) {
                Column {
                    Spacer(Modifier.height(6.dp))
                    ToggleRow(
                        title = "Animation Sound",
                        subtitle = "Play tailored cinema audio cue with the intro",
                        checked = s.startupAnimationSoundEnabled,
                        onCheckedChange = { soundOn -> onUpdate { it.copy(startupAnimationSoundEnabled = soundOn) } }
                    )
                    Spacer(Modifier.height(10.dp))
                    ChipSelector(
                        label = "Animation Style",
                        options = com.scold.app.ui.components.STARTUP_ANIMATION_STYLES,
                        selected = s.startupAnimationStyle
                    ) { chosen ->
                        onUpdate { it.copy(startupAnimationStyle = chosen) }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onPreviewStartupAnimation,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoldColors.TextPrimary,
                            contentColor = ScoldColors.Background
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Preview",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Preview \"${s.startupAnimationStyle}\"",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        SettingsCard("App Icon") {
            Text(
                "Choose a launcher icon style for Scold. Switching preserves all app data and settings.",
                style = MaterialTheme.typography.bodySmall,
                color = ScoldColors.TextSecondary
            )
            Spacer(Modifier.height(12.dp))
            val iconOptions = com.scold.app.data.icon.AppIconManager.options
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                iconOptions.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { opt ->
                            val selected = s.appIcon.equals(opt.id, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (selected) ScoldColors.Crimson.copy(alpha = if (ScoldColors.isLightMode) 0.14f else 0.18f)
                                        else ScoldColors.SurfaceElevated.copy(alpha = 0.65f),
                                        RoundedCornerShape(16.dp)
                                    )
                                    .border(
                                        width = if (selected) 1.6.dp else 0.8.dp,
                                        color = if (selected) ScoldColors.Crimson else ScoldColors.Border,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        if (!selected) onUpdate { it.copy(appIcon = opt.id) }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ScoldAppIconPreview(
                                    option = opt,
                                    modifier = Modifier.size(44.dp)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = opt.label,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = ScoldColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = opt.subtitle,
                                        fontSize = 9.5.sp,
                                        color = ScoldColors.TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(ScoldColors.Crimson),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = ScoldColors.OnAccent,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Some Android launchers cache icons and may take a few seconds to update your home screen.",
                fontSize = 10.5.sp,
                color = ScoldColors.TextMuted
            )
        }
    }
}

@Composable
private fun ScoldAppIconPreview(
    option: com.scold.app.data.icon.AppIconOption,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(0.7.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
    ) {
        val w = size.width
        val h = size.height
        val s = w / 108f
        // Outer & inner adaptive background
        drawRect(color = Color(option.bgBottomHex))
        drawCircle(
            color = Color(option.bgTopHex),
            radius = 48f * s,
            center = androidx.compose.ui.geometry.Offset(54f * s, 54f * s)
        )
        // Top ribbon bar
        drawRoundRect(
            color = Color(option.fgTopHex),
            topLeft = androidx.compose.ui.geometry.Offset(30f * s, 32f * s),
            size = androidx.compose.ui.geometry.Size(46f * s, 14f * s),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f * s, 4f * s)
        )
        drawRoundRect(
            color = Color(option.fgTopHex),
            topLeft = androidx.compose.ui.geometry.Offset(30f * s, 36f * s),
            size = androidx.compose.ui.geometry.Size(12f * s, 18f * s),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f * s, 4f * s)
        )
        // Diagonal ribbon spine
        val spine = androidx.compose.ui.graphics.Path().apply {
            moveTo(34f * s, 44f * s)
            lineTo(74f * s, 56f * s)
            lineTo(74f * s, 66f * s)
            lineTo(34f * s, 54f * s)
            close()
        }
        drawPath(path = spine, color = Color(option.fgMidHex))
        // Bottom ribbon bar
        drawRoundRect(
            color = Color(option.fgBottomHex),
            topLeft = androidx.compose.ui.geometry.Offset(32f * s, 62f * s),
            size = androidx.compose.ui.geometry.Size(46f * s, 14f * s),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f * s, 4f * s)
        )
        drawRoundRect(
            color = Color(option.fgBottomHex),
            topLeft = androidx.compose.ui.geometry.Offset(66f * s, 54f * s),
            size = androidx.compose.ui.geometry.Size(12f * s, 18f * s),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f * s, 4f * s)
        )
        // Center play triangle accent
        val play = androidx.compose.ui.graphics.Path().apply {
            moveTo(50f * s, 48.5f * s)
            lineTo(59f * s, 54f * s)
            lineTo(50f * s, 59.5f * s)
            close()
        }
        drawPath(path = play, color = Color(option.playAccentHex).copy(alpha = 0.92f))
    }
}

// --- 1b. Dock & Navigation ---
@Composable
private fun DockSectionContent(
    s: ScoldSettings,
    onUpdate: ((ScoldSettings) -> ScoldSettings) -> Unit
) {
    var previewIndex by remember { mutableIntStateOf(0) }
    val previewItems = remember {
        listOf(
            DockItemSpec("Home", "Home", Icons.Outlined.Movie, Icons.Rounded.Movie),
            DockItemSpec("Search", "Search", Icons.Outlined.Search, Icons.Rounded.Search),
            DockItemSpec("Library", "Library", Icons.Outlined.BookmarkBorder, Icons.Rounded.Bookmark)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsCard("Live Preview (Tap Tabs)") {
            val previewBackdrop = if (ScoldColors.gradientsEnabled) {
                Brush.linearGradient(
                    listOf(
                        ScoldColors.Crimson.copy(alpha = if (ScoldColors.isLightMode) 0.16f else 0.24f),
                        ScoldColors.Background,
                        ScoldColors.AccentEnd.copy(alpha = if (ScoldColors.isLightMode) 0.18f else 0.26f)
                    )
                )
            } else {
                Brush.verticalGradient(listOf(ScoldColors.Background, ScoldColors.Background))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(previewBackdrop, RoundedCornerShape(20.dp))
                    .border(0.8.dp, ScoldColors.Border, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassDock(
                    items = previewItems,
                    selectedIndex = previewIndex,
                    settings = s,
                    onSelectIndex = { previewIndex = it },
                    onSettingsClick = { },
                    isPreview = true
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "On the main screens, press and slide horizontally across the dock to scrub between tabs like iOS 27.",
                style = MaterialTheme.typography.bodySmall,
                color = ScoldColors.TextSecondary
            )
        }

        SettingsCard("Style & Indicator") {
            ChipSelector(
                "Dock Style",
                listOf(
                    "Floating Pill",
                    "Unified Bar",
                    "Full Width",
                    "Minimal",
                    "Split Capsule",
                    "Cyber Bar",
                    "Soft Glass",
                    "Floating Tray",
                    "Neon Rail",
                    "Orbital Island",
                    "Crystal Notch"
                ),
                s.dockStyle
            ) { v -> onUpdate { it.copy(dockStyle = v) } }
            Spacer(Modifier.height(10.dp))
            ChipSelector(
                "Dock Size",
                listOf("Compact", "Standard", "Large"),
                s.dockSize
            ) { v -> onUpdate { it.copy(dockSize = v) } }
            Spacer(Modifier.height(10.dp))
            ChipSelector(
                "Active Indicator",
                listOf(
                    "Liquid Lens",
                    "Glow Pill",
                    "Dot",
                    "Bar",
                    "Ring",
                    "Aurora Pill",
                    "Underline Glow"
                ),
                s.dockIndicatorStyle
            ) { v -> onUpdate { it.copy(dockIndicatorStyle = v) } }
            Spacer(Modifier.height(10.dp))
            ChipSelector(
                "Tab Open Animation",
                listOf("Icon Expand", "iOS 27 Slide", "Fade"),
                s.dockTabAnimation
            ) { v -> onUpdate { it.copy(dockTabAnimation = v) } }
        }

        SettingsCard("Behavior & Elements") {
            ToggleRow(
                "Show Tab Labels",
                "Display tab names beneath each dock icon",
                s.dockShowLabels
            ) { v -> onUpdate { it.copy(dockShowLabels = v) } }
            ToggleRow(
                "Elastic Liquid Stretch",
                "Mercury droplet stretch & bounce while sliding or tapping",
                s.dockLiquidStretch
            ) { v -> onUpdate { it.copy(dockLiquidStretch = v) } }
            ToggleRow(
                "Jelly Indicator Animation",
                "Soft springy jelly wobble & squish when moving the dock indicator",
                s.dockJellyAnimation
            ) { v -> onUpdate { it.copy(dockJellyAnimation = v) } }
            ToggleRow(
                "Show Settings Gear",
                "When hidden, long-press any dock icon to open Settings",
                s.dockShowSettingsGear
            ) { v -> onUpdate { it.copy(dockShowSettingsGear = v) } }
            ToggleRow(
                "Haptic Feedback",
                "Tactile tick when crossing tabs or tapping buttons",
                s.dockHaptics
            ) { v -> onUpdate { it.copy(dockHaptics = v) } }
        }

        SettingsCard("Popup Pill / Toast Style") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                ScoldColors.Background,
                                ScoldColors.SurfaceElevated,
                                ScoldColors.Crimson.copy(alpha = 0.14f)
                            )
                        )
                    )
                    .border(0.8.dp, ScoldColors.Border, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                ScoldToastPill(
                    message = "Scold is up to date (v${BuildConfig.VERSION_NAME})",
                    style = s.toastPillStyle
                )
            }
            Spacer(Modifier.height(10.dp))
            ChipSelector(
                "Popup Pill Design",
                ToastPillRegistry.styles,
                s.toastPillStyle
            ) { v -> onUpdate { it.copy(toastPillStyle = v) } }
        }

        SettingsCard("Glass & Geometry") {
            SliderSettingRow(
                title = "Dock Opacity",
                valueLabel = "${(s.dockOpacity * 100f).roundToInt()}%",
                value = s.dockOpacity,
                valueRange = 0.35f..1.0f,
                subtitle = "Adjust translucency of the dock surface"
            ) { v -> onUpdate { it.copy(dockOpacity = v) } }
            Spacer(Modifier.height(8.dp))
            SliderSettingRow(
                title = "Corner Radius",
                valueLabel = "${s.dockCornerRadius} dp",
                value = s.dockCornerRadius.toFloat(),
                valueRange = 14f..36f,
                subtitle = "From crisp squircle to full liquid capsule"
            ) { v -> onUpdate { it.copy(dockCornerRadius = v.roundToInt()) } }
            Spacer(Modifier.height(8.dp))
            SliderSettingRow(
                title = "Bottom Offset",
                valueLabel = "${s.dockBottomOffset} dp",
                value = s.dockBottomOffset.toFloat(),
                valueRange = 6f..28f,
                subtitle = "Floating elevation above the navigation bar"
            ) { v -> onUpdate { it.copy(dockBottomOffset = v.roundToInt()) } }
            Spacer(Modifier.height(8.dp))
            SliderSettingRow(
                title = "Horizontal Margin",
                valueLabel = "${s.dockHorizontalMargin} dp",
                value = s.dockHorizontalMargin.toFloat(),
                valueRange = 10f..44f,
                subtitle = "Side inset width (ignored in Full Width style)"
            ) { v -> onUpdate { it.copy(dockHorizontalMargin = v.roundToInt()) } }
            Spacer(Modifier.height(8.dp))
            SliderSettingRow(
                title = "Border Thickness",
                valueLabel = String.format(Locale.US, "%.1f dp", s.dockBorderWidth),
                value = s.dockBorderWidth,
                valueRange = 0.5f..2.2f,
                subtitle = "Thickness of the glass refraction edge"
            ) { v -> onUpdate { it.copy(dockBorderWidth = (v * 10f).roundToInt() / 10f) } }
        }

        OutlinedButton(
            onClick = {
                val d = ScoldSettings()
                onUpdate {
                    it.copy(
                        dockStyle = d.dockStyle,
                        dockSize = d.dockSize,
                        dockShowLabels = d.dockShowLabels,
                        dockIndicatorStyle = d.dockIndicatorStyle,
                        dockTabAnimation = d.dockTabAnimation,
                        dockLiquidStretch = d.dockLiquidStretch,
                        dockJellyAnimation = d.dockJellyAnimation,
                        toastPillStyle = d.toastPillStyle,
                        dockShowSettingsGear = d.dockShowSettingsGear,
                        dockHaptics = d.dockHaptics,
                        dockOpacity = d.dockOpacity,
                        dockCornerRadius = d.dockCornerRadius,
                        dockBottomOffset = d.dockBottomOffset,
                        dockHorizontalMargin = d.dockHorizontalMargin,
                        dockBorderWidth = d.dockBorderWidth
                    )
                }
            },
            shape = CircleShape,
            border = BorderStroke(1.dp, ScoldColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = ScoldColors.TextPrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Reset Dock Defaults", color = ScoldColors.TextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SliderSettingRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    subtitle: String? = null,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
            Text(
                valueLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = ScoldColors.CrimsonBright
            )
        }
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = ScoldColors.TextPrimary,
                activeTrackColor = ScoldColors.Crimson,
                inactiveTrackColor = ScoldColors.SurfaceBright
            )
        )
    }
}

// --- 2. Video Player ---
@Composable
private fun VideoPlayerSectionContent(
    s: ScoldSettings,
    savedMediaSourceCount: Int,
    onUpdate: ((ScoldSettings) -> ScoldSettings) -> Unit,
    onResetPreferredSource: () -> Unit
) {
    var selectedIconId by remember { mutableStateOf<String?>(null) }

    fun moveIconTo(iconId: String, targetSection: String) {
        onUpdate { cur ->
            val top = cur.playerTopIcons.filterNot { it == iconId }.toMutableList()
            val bottom = cur.playerBottomIcons.filterNot { it == iconId }.toMutableList()
            when (targetSection) {
                "Top" -> top.add(iconId)
                "Bottom" -> bottom.add(iconId)
            }
            cur.copy(
                playerTopIcons = top,
                playerCenterIcons = emptyList(),
                playerBottomIcons = bottom,
                playerEdgeIcons = emptyList()
            )
        }
    }

    fun shiftIconInSection(iconId: String, section: String, delta: Int) {
        onUpdate { cur ->
            val list = when (section) {
                "Top" -> cur.playerTopIcons.toMutableList()
                else -> cur.playerBottomIcons.toMutableList()
            }
            val idx = list.indexOf(iconId)
            val newIdx = idx + delta
            if (idx !in list.indices || newIdx !in list.indices) return@onUpdate cur
            val tmp = list[idx]
            list[idx] = list[newIdx]
            list[newIdx] = tmp
            when (section) {
                "Top" -> cur.copy(playerTopIcons = list)
                else -> cur.copy(playerBottomIcons = list)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Live Interactive Player Preview
        SettingsCard("Live Player Preview") {
            PlayerPreviewCard(settings = s)
            Spacer(Modifier.height(8.dp))
            Text(
                "Tap Play/Pause or drag the Brightness (left) and Volume (right) sliders right in this preview. Every layout and option below updates immediately.",
                style = MaterialTheme.typography.bodySmall,
                color = ScoldColors.TextSecondary
            )
        }

        // 2. Player Layout Design & Visual Style (8 Distinct Structural Layouts + Many Customizations)
        SettingsCard("Player Design & Layout") {
            ChipSelector(
                "Layout Design",
                PlayerActionRegistry.layoutStyles,
                s.playerLayoutStyle
            ) { v -> onUpdate { it.copy(playerLayoutStyle = v) } }
            Spacer(Modifier.height(10.dp))
            ChipSelector(
                "Pause/Play & Skip Button Design",
                PlayerActionRegistry.centerButtonStyles,
                s.playerCenterButtonStyle
            ) { v -> onUpdate { it.copy(playerCenterButtonStyle = v) } }
            Spacer(Modifier.height(10.dp))
            ChipSelector(
                "Seek Bar Style",
                PlayerActionRegistry.seekBarStyles,
                s.playerSeekBarStyle
            ) { v -> onUpdate { it.copy(playerSeekBarStyle = v) } }
            Spacer(Modifier.height(10.dp))
            ChipSelector(
                "Button Shape",
                PlayerActionRegistry.buttonShapes,
                s.playerButtonShape
            ) { v -> onUpdate { it.copy(playerButtonShape = v) } }
            Spacer(Modifier.height(10.dp))
            ChipSelector(
                "Control Bar Style",
                PlayerActionRegistry.controlBarStyles,
                s.playerControlBarStyle
            ) { v -> onUpdate { it.copy(playerControlBarStyle = v) } }
            Spacer(Modifier.height(10.dp))
            val autoHideOptions = listOf("2s" to 2, "3s" to 3, "5s" to 5, "8s" to 8, "Never" to 0)
            val currentHideLabel = autoHideOptions.firstOrNull { it.second == s.playerAutoHideSeconds }?.first ?: "${s.playerAutoHideSeconds}s"
            ChipSelector(
                "Auto-Hide Controls",
                autoHideOptions.map { it.first },
                currentHideLabel
            ) { label ->
                val sec = autoHideOptions.firstOrNull { it.first == label }?.second ?: 5
                onUpdate { it.copy(playerAutoHideSeconds = sec) }
            }
            Spacer(Modifier.height(10.dp))
            SliderSettingRow(
                title = "Controls Opacity",
                valueLabel = "${(s.playerControlsOpacity * 100f).roundToInt()}%",
                value = s.playerControlsOpacity,
                valueRange = 0.35f..1.0f,
                subtitle = "Translucency of player bars, pills & sliders"
            ) { v -> onUpdate { it.copy(playerControlsOpacity = v) } }
            Spacer(Modifier.height(8.dp))
            SliderSettingRow(
                title = "Center Play Size",
                valueLabel = "${(s.playerCenterButtonScale * 100f).roundToInt()}%",
                value = s.playerCenterButtonScale,
                valueRange = 0.80f..1.25f,
                subtitle = "Scale Play/Pause, -10s, +10s & center icons"
            ) { v -> onUpdate { it.copy(playerCenterButtonScale = (v * 20f).roundToInt() / 20f) } }
            Spacer(Modifier.height(8.dp))
            SliderSettingRow(
                title = "Icon Size Scale",
                valueLabel = "${(s.playerIconSizeScale * 100f).roundToInt()}%",
                value = s.playerIconSizeScale,
                valueRange = 0.80f..1.30f,
                subtitle = "Adjust size of player action icons across all bars"
            ) { v -> onUpdate { it.copy(playerIconSizeScale = (v * 20f).roundToInt() / 20f) } }
            Spacer(Modifier.height(8.dp))
            SliderSettingRow(
                title = "Seek Bar Thickness",
                valueLabel = String.format(Locale.US, "%.1f dp", s.playerSeekBarHeight),
                value = s.playerSeekBarHeight,
                valueRange = 2.0f..8.0f,
                subtitle = "Customize playback progress track height"
            ) { v -> onUpdate { it.copy(playerSeekBarHeight = (v * 2f).roundToInt() / 2f) } }
            Spacer(Modifier.height(8.dp))
            SliderSettingRow(
                title = "Overlay Scrim Darkness",
                valueLabel = "${(s.playerScrimStrength * 100f).roundToInt()}%",
                value = s.playerScrimStrength,
                valueRange = 0.0f..1.0f,
                subtitle = "Dark fade strength behind top and bottom player controls"
            ) { v -> onUpdate { it.copy(playerScrimStrength = v) } }
        }

        // 3. Brightness & Volume Sliders (Fixed + On/Off Toggles)
        SettingsCard("Brightness & Volume Sliders") {
            ToggleRow(
                "Brightness Slider & Gesture",
                "Swipe left side or drag the vertical brightness slider",
                s.playerBrightnessGesture
            ) { v -> onUpdate { it.copy(playerBrightnessGesture = v) } }
            ToggleRow(
                "Volume Slider & Gesture",
                "Swipe right side or drag the vertical volume slider",
                s.playerVolumeGesture
            ) { v -> onUpdate { it.copy(playerVolumeGesture = v) } }
            ToggleRow(
                "Show Side Sliders with Controls",
                "Display draggable vertical Brightness & Volume bars when controls are visible",
                s.playerShowSideSliders
            ) { v -> onUpdate { it.copy(playerShowSideSliders = v) } }
            Spacer(Modifier.height(8.dp))
            SliderSettingRow(
                title = "Swipe Gesture Sensitivity",
                valueLabel = String.format(Locale.US, "%.1fx", s.playerGestureSensitivity),
                value = s.playerGestureSensitivity,
                valueRange = 0.5f..2.0f,
                subtitle = "Controls how fast brightness & volume respond to vertical swipes"
            ) { v -> onUpdate { it.copy(playerGestureSensitivity = (v * 10f).roundToInt() / 10f) } }
        }

        // 4. Icon Placement Editor (Top / Bottom)
        SettingsCard("Icon Positions (Top · Bottom)") {
            Text(
                "Tap any icon chip below to reorder it (← →) or move it between the Top and Bottom bars.",
                style = MaterialTheme.typography.bodySmall,
                color = ScoldColors.TextSecondary
            )
            Spacer(Modifier.height(8.dp))
            ChipSelector(
                "Quick Layout Presets",
                listOf("Default", "Cinema", "All Bottom", "All Top", "Minimal"),
                ""
            ) { preset ->
                val (top, bottom) = PlayerActionRegistry.presetPlacement(preset)
                selectedIconId = null
                onUpdate {
                    it.copy(
                        playerTopIcons = top,
                        playerCenterIcons = emptyList(),
                        playerBottomIcons = bottom,
                        playerEdgeIcons = emptyList()
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            val unused = PlayerActionRegistry.unusedIcons(s)
            PlayerIconZoneEditor(
                title = "Top Bar",
                sectionKey = "Top",
                iconIds = s.playerTopIcons,
                selectedIconId = selectedIconId,
                onSelect = { id -> selectedIconId = if (selectedIconId == id) null else id },
                onMove = ::moveIconTo,
                onShift = ::shiftIconInSection
            )
            Spacer(Modifier.height(10.dp))
            PlayerIconZoneEditor(
                title = "Bottom Bar",
                sectionKey = "Bottom",
                iconIds = s.playerBottomIcons,
                selectedIconId = selectedIconId,
                onSelect = { id -> selectedIconId = if (selectedIconId == id) null else id },
                onMove = ::moveIconTo,
                onShift = ::shiftIconInSection
            )
            if (unused.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                PlayerIconZoneEditor(
                    title = "Available Icons",
                    sectionKey = "Available",
                    iconIds = unused,
                    selectedIconId = selectedIconId,
                    onSelect = { id -> selectedIconId = if (selectedIconId == id) null else id },
                    onMove = ::moveIconTo,
                    onShift = ::shiftIconInSection
                )
            }
        }

        // 5. Overlay Display Elements
        SettingsCard("Display Elements") {
            ToggleRow(
                "Show Title & Logo",
                "Display movie/series logo or title capsule in top bar",
                s.playerShowTitleLogo
            ) { v -> onUpdate { it.copy(playerShowTitleLogo = v) } }
            ToggleRow(
                "Show Rating Badge",
                "Display content rating pill (e.g. U/A 16+)",
                s.playerShowRatingBadge
            ) { v -> onUpdate { it.copy(playerShowRatingBadge = v) } }
            ToggleRow(
                "Show Quality Badge",
                "Display resolution badge (4K / 1080p) inside player controls",
                s.playerShowQualityBadge
            ) { v -> onUpdate { it.copy(playerShowQualityBadge = v) } }
            ToggleRow(
                "Show Live Source Pill",
                "Display green-dot server name & quality badge in bottom bar",
                s.playerShowSourceBadge
            ) { v -> onUpdate { it.copy(playerShowSourceBadge = v) } }
            ToggleRow(
                "Show Timestamp",
                "Display elapsed and total/remaining playback clock",
                s.playerShowTimestamp
            ) { v -> onUpdate { it.copy(playerShowTimestamp = v) } }
            ToggleRow(
                "Show Time Remaining",
                "Display -MM:SS remaining instead of total duration",
                s.playerShowTimeRemaining
            ) { v -> onUpdate { it.copy(playerShowTimeRemaining = v) } }
            ToggleRow(
                "Show Center -10s / +10s",
                "Show skip back and forward buttons beside Play/Pause",
                s.playerShowCenterSeekButtons
            ) { v -> onUpdate { it.copy(playerShowCenterSeekButtons = v) } }
            ToggleRow(
                "Show Buffering Spinner",
                "Display circular ring around Play button while buffering",
                s.playerShowBufferSpinner
            ) { v -> onUpdate { it.copy(playerShowBufferSpinner = v) } }
        }

        OutlinedButton(
            onClick = {
                selectedIconId = null
                val d = ScoldSettings()
                onUpdate {
                    it.copy(
                        playerLayoutStyle = d.playerLayoutStyle,
                        playerCenterButtonStyle = d.playerCenterButtonStyle,
                        playerSeekBarStyle = d.playerSeekBarStyle,
                        playerButtonShape = d.playerButtonShape,
                        playerControlBarStyle = d.playerControlBarStyle,
                        playerControlsOpacity = d.playerControlsOpacity,
                        playerCenterButtonScale = d.playerCenterButtonScale,
                        playerIconSizeScale = d.playerIconSizeScale,
                        playerSeekBarHeight = d.playerSeekBarHeight,
                        playerScrimStrength = d.playerScrimStrength,
                        playerAutoHideSeconds = d.playerAutoHideSeconds,
                        playerBrightnessGesture = d.playerBrightnessGesture,
                        playerVolumeGesture = d.playerVolumeGesture,
                        playerShowSideSliders = d.playerShowSideSliders,
                        playerGestureSensitivity = d.playerGestureSensitivity,
                        playerShowTitleLogo = d.playerShowTitleLogo,
                        playerShowRatingBadge = d.playerShowRatingBadge,
                        playerShowQualityBadge = d.playerShowQualityBadge,
                        playerShowSourceBadge = d.playerShowSourceBadge,
                        playerShowTimestamp = d.playerShowTimestamp,
                        playerShowTimeRemaining = d.playerShowTimeRemaining,
                        playerShowCenterSeekButtons = d.playerShowCenterSeekButtons,
                        playerUseIconLabels = d.playerUseIconLabels,
                        playerShowBufferSpinner = d.playerShowBufferSpinner,
                        playerEdgeIconsEnabled = d.playerEdgeIconsEnabled,
                        playerHiddenIconsTabEnabled = d.playerHiddenIconsTabEnabled,
                        playerTopIcons = d.playerTopIcons,
                        playerCenterIcons = d.playerCenterIcons,
                        playerBottomIcons = d.playerBottomIcons,
                        playerEdgeIcons = d.playerEdgeIcons
                    )
                }
            },
            shape = CircleShape,
            border = BorderStroke(1.dp, ScoldColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = ScoldColors.TextPrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Reset Player Layout Defaults", color = ScoldColors.TextPrimary, fontWeight = FontWeight.Bold)
        }

        SettingsCard("Direct Play & Source Lock") {
            ToggleRow(
                "Direct play movies",
                "Play movies immediately using the best or locked source",
                s.directPlayMovies
            ) { v -> onUpdate { it.copy(directPlayMovies = v) } }
            ToggleRow(
                "Direct play series episodes",
                "Launch episodes straight into the player without picker",
                s.directPlaySeries
            ) { v -> onUpdate { it.copy(directPlaySeries = v) } }
            ToggleRow(
                "Direct play from Continue Watching",
                "Resume immediately when tapping Continue Watching cards",
                s.directPlayContinueWatching
            ) { v -> onUpdate { it.copy(directPlayContinueWatching = v) } }
            ToggleRow(
                "Remember chosen source",
                "Keep using your chosen source until you change it",
                s.rememberSelectedSource
            ) { v -> onUpdate { it.copy(rememberSelectedSource = v) } }
            ToggleRow(
                "Keep same source across episodes",
                "Use the previous episode's source when switching episodes",
                s.stickySourceAcrossEpisodes
            ) { v -> onUpdate { it.copy(stickySourceAcrossEpisodes = v) } }
            Spacer(Modifier.height(8.dp))
            ChipSelector(
                "When chosen source is unavailable",
                listOf("Popup", "Auto-Switch"),
                s.sourceUnavailableBehavior
            ) { mode -> onUpdate { it.copy(sourceUnavailableBehavior = mode) } }
        }

        SettingsCard("Engine & Quality") {
            DropdownSettingRow("Default Video Player", listOf("Built-in", "External"), s.defaultPlayer) { v ->
                onUpdate { it.copy(defaultPlayer = v) }
            }
            Spacer(Modifier.height(8.dp))
            ChipSelector("Preferred Quality", listOf("Auto", "4K", "1080p", "720p", "480p"), s.preferredQuality) { q ->
                onUpdate { it.copy(preferredQuality = q) }
            }
            Spacer(Modifier.height(6.dp))
            ToggleRow("Auto quality selection", "Pick best available source automatically", s.autoQualitySelection) { v ->
                onUpdate { it.copy(autoQualitySelection = v) }
            }
            ToggleRow("Hardware acceleration", "Use GPU/MediaCodec decoding with fallback", s.hardwareAcceleration) { v ->
                onUpdate { it.copy(hardwareAcceleration = v) }
            }
            ToggleRow("Auto-try next server on error", "Used when unavailable behavior is Auto-Switch", s.autoTryNextServer) { v ->
                onUpdate { it.copy(autoTryNextServer = v) }
            }
        }

        SettingsCard("Playback Behavior") {
            ChipSelector("Default Speed", listOf("0.75x", "1.0x", "1.25x", "1.5x", "2.0x"), "${s.defaultPlaybackSpeed}x") { sp ->
                onUpdate { it.copy(defaultPlaybackSpeed = sp.removeSuffix("x").toFloatOrNull() ?: 1.0f) }
            }
            Spacer(Modifier.height(8.dp))
            ChipSelector("Seek Step", listOf("5s", "10s", "15s", "30s"), "${s.seekStepSeconds}s") { st ->
                onUpdate { it.copy(seekStepSeconds = st.removeSuffix("s").toIntOrNull() ?: 10) }
            }
            Spacer(Modifier.height(8.dp))
            ChipSelector("Default Aspect Ratio", listOf("Fit", "Zoom", "Fill"), s.defaultAspectMode) { m ->
                onUpdate { it.copy(defaultAspectMode = m) }
            }
            Spacer(Modifier.height(8.dp))
            DropdownSettingRow("Fullscreen Orientation", listOf("Auto Sensor", "Landscape", "Reverse"), s.fullscreenOrientation) { o ->
                onUpdate { it.copy(fullscreenOrientation = o) }
            }
            Spacer(Modifier.height(6.dp))
            ToggleRow("Auto-play next episode", "Advance automatically when episode finishes", s.autoPlayNext) { v ->
                onUpdate { it.copy(autoPlayNext = v) }
            }
            ToggleRow("Remember playback position", "Resume from last saved timestamp", s.resumePlayback) { v ->
                onUpdate { it.copy(resumePlayback = v) }
            }
            ToggleRow("Double-tap to seek", "Tap left/right halves to jump", s.doubleTapToSeek) { v ->
                onUpdate { it.copy(doubleTapToSeek = v) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayerIconZoneEditor(
    title: String,
    sectionKey: String,
    iconIds: List<String>,
    selectedIconId: String?,
    onSelect: (String) -> Unit,
    onMove: (String, String) -> Unit,
    onShift: (String, String, Int) -> Unit
) {
    val selectedInHere = selectedIconId != null && selectedIconId in iconIds
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ScoldColors.Background.copy(alpha = 0.55f),
        border = BorderStroke(0.8.dp, if (selectedInHere) ScoldColors.Crimson.copy(alpha = 0.65f) else ScoldColors.Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title.uppercase(),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedInHere) ScoldColors.CrimsonBright else ScoldColors.TextSecondary,
                    letterSpacing = 0.8.sp
                )
                Text(
                    "${iconIds.size}",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ScoldColors.TextMuted
                )
            }

            if (iconIds.isEmpty()) {
                Text(
                    if (sectionKey == "Hidden") "All icons are visible." else "Empty — tap any icon in another section to move it here.",
                    fontSize = 11.5.sp,
                    color = ScoldColors.TextMuted
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    iconIds.forEach { id ->
                        val spec = PlayerActionRegistry.get(id) ?: return@forEach
                        val isSelected = selectedIconId == id
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) ScoldColors.Crimson else ScoldColors.SurfaceElevated,
                            border = BorderStroke(
                                width = if (isSelected) 1.2.dp else 0.7.dp,
                                color = if (isSelected) Color.White.copy(alpha = 0.6f) else ScoldColors.Border
                            ),
                            modifier = Modifier.clickable { onSelect(id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    spec.icon,
                                    contentDescription = spec.label,
                                    tint = if (isSelected) Color.White else ScoldColors.TextPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    spec.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else ScoldColors.TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            if (selectedInHere && selectedIconId != null) {
                val idx = iconIds.indexOf(selectedIconId)
                val spec = PlayerActionRegistry.get(selectedIconId)
                HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.6f))
                Text(
                    "Move ${spec?.label ?: selectedIconId}:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ScoldColors.TextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (sectionKey != "Hidden") {
                        Surface(
                            shape = CircleShape,
                            color = ScoldColors.SurfaceElevated,
                            border = BorderStroke(0.7.dp, ScoldColors.Border),
                            modifier = Modifier.clickable(enabled = idx > 0) { onShift(selectedIconId, sectionKey, -1) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = "Move left",
                                    tint = if (idx > 0) ScoldColors.TextPrimary else ScoldColors.TextMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    "Left",
                                    fontSize = 10.5.sp,
                                    color = if (idx > 0) ScoldColors.TextPrimary else ScoldColors.TextMuted
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = ScoldColors.SurfaceElevated,
                            border = BorderStroke(0.7.dp, ScoldColors.Border),
                            modifier = Modifier.clickable(enabled = idx < iconIds.lastIndex) { onShift(selectedIconId, sectionKey, 1) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    "Right",
                                    fontSize = 10.5.sp,
                                    color = if (idx < iconIds.lastIndex) ScoldColors.TextPrimary else ScoldColors.TextMuted
                                )
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Move right",
                                    tint = if (idx < iconIds.lastIndex) ScoldColors.TextPrimary else ScoldColors.TextMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    listOf("Top", "Bottom", "Available").filter { it != sectionKey }.forEach { dest ->
                        val isRemove = dest == "Available"
                        Surface(
                            shape = CircleShape,
                            color = if (isRemove) ScoldColors.Danger.copy(alpha = 0.16f) else ScoldColors.Crimson.copy(alpha = 0.18f),
                            border = BorderStroke(
                                0.7.dp,
                                if (isRemove) ScoldColors.Danger.copy(alpha = 0.45f) else ScoldColors.Crimson.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.clickable { onMove(selectedIconId, dest) }
                        ) {
                            Text(
                                text = if (isRemove) "Remove" else "→ $dest",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isRemove) ScoldColors.Danger else ScoldColors.CrimsonBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- 3. Streaming & Network ---
@Composable
private fun StreamingSectionContent(
    s: ScoldSettings,
    onUpdate: ((ScoldSettings) -> ScoldSettings) -> Unit
) {
    var userAgent by remember(s.customUserAgent) { mutableStateOf(s.customUserAgent) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsCard("Streaming Quality") {
            DropdownSettingRow("Wi-Fi Streaming Quality", listOf("Auto", "4K", "1080p", "720p", "480p"), s.wifiQuality) { q ->
                onUpdate { it.copy(wifiQuality = q) }
            }
            Spacer(Modifier.height(8.dp))
            DropdownSettingRow("Mobile Data Quality", listOf("Auto", "4K", "1080p", "720p", "480p"), s.mobileDataQuality) { q ->
                onUpdate { it.copy(mobileDataQuality = q) }
            }
            Spacer(Modifier.height(6.dp))
            ToggleRow("Data-saving mode", "Caps streams to 720p (480p on cellular)", s.dataSaverMode) { v ->
                onUpdate { it.copy(dataSaverMode = v) }
            }
            ToggleRow("Auto-adjust streaming quality", "Adaptive ABR switching on slow links", s.autoAdjustQuality) { v ->
                onUpdate { it.copy(autoAdjustQuality = v) }
            }
        }

        SettingsCard("Buffering & Network") {
            ChipSelector("Buffering Profile", listOf("Low Latency", "Balanced", "Smooth"), s.bufferingProfile) { b ->
                onUpdate { it.copy(bufferingProfile = b) }
            }
            Spacer(Modifier.height(8.dp))
            ChipSelector("DNS-over-HTTPS (DoH)", listOf("Cloudflare", "Google", "System"), s.dnsProvider) { d ->
                onUpdate { it.copy(dnsProvider = d) }
            }
            Spacer(Modifier.height(8.dp))
            ChipSelector("Network Timeout", listOf("10s", "20s", "30s", "45s"), "${s.requestTimeoutSeconds}s") { t ->
                onUpdate { it.copy(requestTimeoutSeconds = t.removeSuffix("s").toIntOrNull() ?: 20) }
            }
            Spacer(Modifier.height(8.dp))
            ChipSelector("Connection Retries", listOf("0", "1", "2", "3"), s.connectionRetries.toString()) { r ->
                onUpdate { it.copy(connectionRetries = r.toIntOrNull() ?: 2) }
            }
            Spacer(Modifier.height(10.dp))
            Text("Custom User-Agent", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = userAgent,
                onValueChange = { userAgent = it },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ScoldColors.Crimson,
                    unfocusedBorderColor = ScoldColors.Border,
                    focusedTextColor = ScoldColors.TextPrimary,
                    unfocusedTextColor = ScoldColors.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onUpdate { it.copy(customUserAgent = userAgent.trim()) } },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.TextPrimary, contentColor = ScoldColors.Background)
            ) { Text("Apply User-Agent", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
        }
    }
}

// --- 4. Downloads ---
@Composable
private fun DownloadsSectionContent(
    state: ScoldUiState,
    onUpdateSettings: ((ScoldSettings) -> ScoldSettings) -> Unit,
    onClearDownloads: () -> Unit
) {
    val s = state.settings
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsCard("Download Preferences") {
            ChipSelector("Download Quality", listOf("4K", "1080p", "720p", "480p"), s.downloadQuality) { q ->
                onUpdateSettings { it.copy(downloadQuality = q, defaultDownloadQuality = q) }
            }
            Spacer(Modifier.height(8.dp))
            ToggleRow("Wi-Fi-only downloads", "Prevent mobile data usage", s.wifiOnlyDownloads) { v ->
                onUpdateSettings { it.copy(wifiOnlyDownloads = v) }
            }
            ToggleRow("Download notifications", "Notify on completion or errors", s.downloadNotifications) { v ->
                onUpdateSettings { it.copy(downloadNotifications = v) }
            }
            ToggleRow("Auto-manage downloads", "Clean up completed items after watching", s.autoManageDownloads) { v ->
                onUpdateSettings { it.copy(autoManageDownloads = v) }
            }
        }

        SettingsCard("Storage Location & Usage") {
            Text("Internal App Storage", style = MaterialTheme.typography.titleMedium)
            Text(
                "Android/data/com.scold.app/files/scold_downloads",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(10.dp))
            StorageBar(
                label = "Downloads used: ${formatBytes(state.downloadStorageBytes)} (${state.downloads.size} items)",
                detail = "Free: ${formatBytes(state.availableStorageBytes)}",
                fraction = if (state.totalStorageBytes > 0L) {
                    (state.downloadStorageBytes.toFloat() / state.totalStorageBytes.toFloat()).coerceIn(0f, 1f)
                } else 0f
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onClearDownloads,
                border = BorderStroke(1.dp, ScoldColors.Danger.copy(alpha = 0.6f)),
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = ScoldColors.Danger, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Clear All Downloaded Files", color = ScoldColors.Danger, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// --- 5. Home Screen ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeScreenSectionContent(
    s: ScoldSettings,
    activeProviders: List<String>,
    onUpdate: ((ScoldSettings) -> ScoldSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Live Interactive Home Screen Preview
        SettingsCard("Live Home Preview") {
            HomePreviewCard(settings = s)
            Spacer(Modifier.height(8.dp))
            Text(
                "Every change below updates the Home hero, section headers, Keep Watching rail, cards, and badges immediately.",
                style = MaterialTheme.typography.bodySmall,
                color = ScoldColors.TextSecondary
            )
        }

        // 2. Hero Banner Customization
        SettingsCard("Hero Banner") {
            ToggleRow("Show Hero Banner", "Display featured carousel at the top of Home", s.homeShowHero) { v ->
                onUpdate { it.copy(homeShowHero = v) }
            }
            Spacer(Modifier.height(6.dp))
            ToggleRow(
                "All Sources Banner",
                "Show hero banners from all sources instead of only the selected source",
                s.homeHeroAllSourcesBanner
            ) { v ->
                onUpdate { it.copy(homeHeroAllSourcesBanner = v) }
            }
            Spacer(Modifier.height(8.dp))
            ChipSelector(
                "Hero Style",
                listOf(
                    "Showcase Card",
                    "Cinematic",
                    "Editorial Card",
                    "Minimal",
                    "Spotlight Fade",
                    "Poster Split",
                    "Magazine Banner",
                    "Neon Frame",
                    "Glass Card"
                ),
                s.homeHeroStyle
            ) { v ->
                onUpdate { it.copy(homeHeroStyle = v) }
            }
            Spacer(Modifier.height(10.dp))
            ChipSelector("Hero Height", listOf("Compact", "Standard", "Immersive", "Full"), s.homeHeroHeight) { v ->
                onUpdate { it.copy(homeHeroHeight = v) }
            }
            Spacer(Modifier.height(10.dp))
            ChipSelector("Slide Indicator", listOf("Pill", "Dash", "Dots", "Hidden"), s.homeHeroIndicator) { v ->
                onUpdate { it.copy(homeHeroIndicator = v) }
            }
            Spacer(Modifier.height(10.dp))
            ChipSelector("Title Mode", listOf("Logo + Text", "Text Only", "Logo Only"), s.homeHeroTitleMode) { v ->
                onUpdate { it.copy(homeHeroTitleMode = v) }
            }
            Spacer(Modifier.height(10.dp))
            ChipSelector("Watch Now Button", listOf("White Rounded", "Theme Accent", "Glass Outline", "Pill White"), s.homeHeroWatchButtonStyle) { v ->
                onUpdate { it.copy(homeHeroWatchButtonStyle = v) }
            }
            Spacer(Modifier.height(10.dp))
            ToggleRow("Show Peek Side Cards", "Show previous & next hero cards peeking on edges", s.homeHeroPeekEnabled) { v ->
                onUpdate { it.copy(homeHeroPeekEnabled = v) }
            }
            ToggleRow("Show Card Outline Border", "Subtle luminous border around hero card", s.homeHeroShowCardBorder) { v ->
                onUpdate { it.copy(homeHeroShowCardBorder = v) }
            }
            ToggleRow("Show Highlight Badge", "Display eyebrow label like LATEST RELEASE", s.homeHeroShowBadge) { v ->
                onUpdate { it.copy(homeHeroShowBadge = v) }
            }
            ToggleRow("Show Badge Divider Line", "Thin accent line below the highlight badge", s.homeHeroShowBadgeDivider) { v ->
                onUpdate { it.copy(homeHeroShowBadgeDivider = v) }
            }
            ToggleRow("Solid Lower Card Panel", "Deep dark lower background for crisp text", s.homeHeroBottomAreaSolid) { v ->
                onUpdate { it.copy(homeHeroBottomAreaSolid = v) }
            }
            ToggleRow("Auto-Slide Carousel", "Automatically rotate featured slides", s.homeHeroAutoSlide) { v ->
                onUpdate { it.copy(homeHeroAutoSlide = v) }
            }
            ToggleRow("Parallax Depth Scroll", "Subtle vertical parallax as you scroll", s.homeHeroParallax) { v ->
                onUpdate { it.copy(homeHeroParallax = v) }
            }
            ToggleRow("Show Action Buttons", "Display Watch Now & quick buttons on hero", s.homeHeroShowButtons) { v ->
                onUpdate { it.copy(homeHeroShowButtons = v) }
            }
            ToggleRow("Show Watchlist \"+\" Button", "Display square add/saved button beside Watch Now", s.homeHeroShowWatchlistBtn) { v ->
                onUpdate { it.copy(homeHeroShowWatchlistBtn = v) }
            }
            ToggleRow("Show Info Button", "Display optional details button on Showcase hero", s.homeHeroShowInfoBtn) { v ->
                onUpdate { it.copy(homeHeroShowInfoBtn = v) }
            }
            ToggleRow("Show Metadata Line", "Display Type / Year / Rating metadata", s.homeHeroShowMeta) { v ->
                onUpdate { it.copy(homeHeroShowMeta = v) }
            }
            ToggleRow("Show Plot Synopsis", "Display description line on hero", s.homeHeroShowSynopsis) { v ->
                onUpdate { it.copy(homeHeroShowSynopsis = v) }
            }
            Spacer(Modifier.height(8.dp))
            SliderSettingRow(
                title = "Card Corner Radius",
                valueLabel = "${s.homeHeroCardCornerRadius}dp",
                value = s.homeHeroCardCornerRadius.toFloat(),
                valueRange = 0f..32f,
                subtitle = "Roundness of Showcase hero card corners"
            ) { v -> onUpdate { it.copy(homeHeroCardCornerRadius = v.roundToInt()) } }
            Spacer(Modifier.height(6.dp))
            SliderSettingRow(
                title = "Peek Edge Width",
                valueLabel = "${s.homeHeroPeekPaddingDp}dp",
                value = s.homeHeroPeekPaddingDp.toFloat(),
                valueRange = 0f..40f,
                subtitle = "Visible edge width of next/previous hero cards"
            ) { v -> onUpdate { it.copy(homeHeroPeekPaddingDp = v.roundToInt()) } }
            Spacer(Modifier.height(6.dp))
            SliderSettingRow(
                title = "Card Spacing",
                valueLabel = "${s.homeHeroCardSpacingDp}dp",
                value = s.homeHeroCardSpacingDp.toFloat(),
                valueRange = 4f..24f,
                subtitle = "Gap between adjacent hero carousel cards"
            ) { v -> onUpdate { it.copy(homeHeroCardSpacingDp = v.roundToInt()) } }
            Spacer(Modifier.height(6.dp))
            SliderSettingRow(
                title = "Auto-Slide Interval",
                valueLabel = "${s.homeHeroSlideSeconds}s",
                value = s.homeHeroSlideSeconds.toFloat(),
                valueRange = 4f..12f,
                subtitle = "Seconds between featured hero slides"
            ) { v -> onUpdate { it.copy(homeHeroSlideSeconds = v.roundToInt()) } }
            Spacer(Modifier.height(6.dp))
            SliderSettingRow(
                title = "Hero Vignette Darkness",
                valueLabel = "${(s.homeHeroVignette * 100f).roundToInt()}%",
                value = s.homeHeroVignette,
                valueRange = 0.40f..1.0f,
                subtitle = "Contrast fade strength behind hero title & buttons"
            ) { v -> onUpdate { it.copy(homeHeroVignette = (v * 20f).roundToInt() / 20f) } }
        }

        // 3. Card Design & Badges
        SettingsCard("Card Design & Badges") {
            ChipSelector("Card Style", listOf("Poster 2:3", "Backdrop 16:9", "Square"), s.homeCardStyle) { v ->
                onUpdate { it.copy(homeCardStyle = v) }
            }
            Spacer(Modifier.height(10.dp))
            ChipSelector("Card Size", listOf("Compact", "Standard", "Large"), s.homeCardSize) { v ->
                onUpdate { it.copy(homeCardSize = v) }
            }
            Spacer(Modifier.height(10.dp))
            ChipSelector("Title Position", listOf("Below", "Overlay", "Hidden"), s.homeCardTitlePosition) { v ->
                onUpdate { it.copy(homeCardTitlePosition = v) }
            }
            Spacer(Modifier.height(10.dp))
            SliderSettingRow(
                title = "Card Corner Radius",
                valueLabel = "${s.homeCardCornerRadius} dp",
                value = s.homeCardCornerRadius.toFloat(),
                valueRange = 8f..24f,
                subtitle = "Roundness for Home posters & Keep Watching cards"
            ) { v -> onUpdate { it.copy(homeCardCornerRadius = v.roundToInt()) } }
            Spacer(Modifier.height(6.dp))
            ToggleRow("Show Quality Badge", "Display 4K / HD pill on cards", s.homeCardShowQuality) { v ->
                onUpdate { it.copy(homeCardShowQuality = v) }
            }
            ToggleRow("Show Rating Badge", "Display star score pill on cards", s.homeCardShowRating) { v ->
                onUpdate { it.copy(homeCardShowRating = v) }
            }
            ToggleRow("Show Source Name", "Display extension provider on card subtitle", s.homeCardShowProvider) { v ->
                onUpdate { it.copy(homeCardShowProvider = v) }
            }
            ToggleRow("Show Release Year", "Display release year on card subtitle", s.homeCardShowYear) { v ->
                onUpdate { it.copy(homeCardShowYear = v) }
            }
            ToggleRow("Show Top-10 Rank Numbers", "Display #1–#10 badges on Trending & Top sections", s.homeShowRankNumbers) { v ->
                onUpdate { it.copy(homeShowRankNumbers = v) }
            }
        }

        // 4. Headers, Top Bar & Spacing
        SettingsCard("Headers, Top Bar & Spacing") {
            ChipSelector("Section Header Style", listOf("Accent Bar", "Classic", "Pill", "Minimal"), s.homeHeaderStyle) { v ->
                onUpdate { it.copy(homeHeaderStyle = v) }
            }
            Spacer(Modifier.height(10.dp))
            ChipSelector("Section Spacing", listOf("Compact", "Balanced", "Spacious"), s.homeSectionSpacing) { v ->
                onUpdate { it.copy(homeSectionSpacing = v) }
            }
            Spacer(Modifier.height(10.dp))
            ChipSelector("Keep Watching Style", listOf("Wide Backdrop", "Portrait"), s.homeKeepWatchingStyle) { v ->
                onUpdate { it.copy(homeKeepWatchingStyle = v) }
            }
            Spacer(Modifier.height(8.dp))
            ToggleRow("Show View More Button", "Allow expanding any Home rail into unlimited scroll", s.homeShowViewMore) { v ->
                onUpdate { it.copy(homeShowViewMore = v) }
            }
            ToggleRow("Show Top Source Pill", "Show active provider switcher pill on Home", s.homeShowTopSourcePill) { v ->
                onUpdate { it.copy(homeShowTopSourcePill = v) }
            }
            if (s.homeShowTopSourcePill) {
                Spacer(Modifier.height(6.dp))
                ChipSelector(
                    "Source Pill Position",
                    listOf("Left", "Right"),
                    s.homeTopSourcePillPosition
                ) { pos -> onUpdate { it.copy(homeTopSourcePillPosition = pos) } }
                Spacer(Modifier.height(8.dp))
                SliderSettingRow(
                    title = "Source Pill Size",
                    valueLabel = "${(s.homeSourcePillScale * 100f).roundToInt()}%",
                    value = s.homeSourcePillScale,
                    valueRange = 0.75f..1.35f,
                    subtitle = "Scale the Home All Sources switcher pill height, icon & text"
                ) { v -> onUpdate { it.copy(homeSourcePillScale = (v * 20f).roundToInt() / 20f) } }
                Spacer(Modifier.height(6.dp))
            }
            ToggleRow("Bottom Black Vignette", "Show soft black vignette fade behind the bottom dock", s.homeShowBottomVignette) { v ->
                onUpdate { it.copy(homeShowBottomVignette = v) }
            }
            ToggleRow("Show Quick Search Button", "Show floating Search circle on Home top bar", s.homeShowSearchShortcut) { v ->
                onUpdate { it.copy(homeShowSearchShortcut = v) }
            }
            ToggleRow("Header Scroll Auto-Hide", "Animate Home header sliding up when scrolling down and revealing on scroll up", s.homeHeaderAutoHide) { v ->
                onUpdate { it.copy(homeHeaderAutoHide = v) }
            }
            ToggleRow("Show Brand Logo", "Display the Scold logo mark in the Home top header", s.homeShowBrandLogo) { v ->
                onUpdate { it.copy(homeShowBrandLogo = v) }
            }
        }

        // 5. Sections & Visibility
        SettingsCard("Sections & Visibility") {
            ToggleRow("Continue Watching row", "Show in-progress titles on Home", s.showContinueWatching) { v ->
                onUpdate { it.copy(showContinueWatching = v) }
            }
            ToggleRow("Your Watchlist row", "Pin saved favorites right on Home", s.showFavoritesOnHome) { v ->
                onUpdate { it.copy(showFavoritesOnHome = v) }
            }
        }

        // 6. Categories & Sorting
        SettingsCard("Categories Bar & Sorting") {
            ToggleRow("Show Categories Bar", "Display category pills row on Home screen", s.homeShowCategoryBar) { v ->
                onUpdate { it.copy(homeShowCategoryBar = v) }
            }
            Spacer(Modifier.height(8.dp))
            ChipSelector(
                "Category Bar Style",
                listOf("OTT Pills", "Sliding Capsule", "Outline Only", "Solid Pills"),
                s.homeCategoryBarStyle
            ) { v -> onUpdate { it.copy(homeCategoryBarStyle = v) } }
            Spacer(Modifier.height(10.dp))
            ChipSelector("Bar Position", listOf("Top", "Below Hero"), s.homeCategoryBarPosition) { v ->
                onUpdate { it.copy(homeCategoryBarPosition = v) }
            }
            Spacer(Modifier.height(10.dp))
            ToggleRow("Show Expand Chevron (∨)", "Circular button on the right to see all categories", s.homeCategoryShowChevron) { v ->
                onUpdate { it.copy(homeCategoryShowChevron = v) }
            }
            ToggleRow("Show Pill Outline Border", "Draw subtle outline around category pills", s.homeCategoryShowBorder) { v ->
                onUpdate { it.copy(homeCategoryShowBorder = v) }
            }
            Spacer(Modifier.height(8.dp))
            SliderSettingRow(
                title = "Pill Corner Radius",
                valueLabel = "${s.homeCategoryPillRadius}dp",
                value = s.homeCategoryPillRadius.toFloat(),
                valueRange = 6f..28f,
                subtitle = "Roundness of category pills"
            ) { v -> onUpdate { it.copy(homeCategoryPillRadius = v.roundToInt()) } }
            Spacer(Modifier.height(6.dp))
            SliderSettingRow(
                title = "Pill Height",
                valueLabel = "${s.homeCategoryPillHeight}dp",
                value = s.homeCategoryPillHeight.toFloat(),
                valueRange = 30f..46f,
                subtitle = "Vertical size of category pills & chevron button"
            ) { v -> onUpdate { it.copy(homeCategoryPillHeight = v.roundToInt()) } }
            Spacer(Modifier.height(6.dp))
            SliderSettingRow(
                title = "Pill Fill Opacity",
                valueLabel = "${(s.homeCategoryPillAlpha * 100f).roundToInt()}%",
                value = s.homeCategoryPillAlpha,
                valueRange = 0f..0.85f,
                subtitle = "Background opacity of unselected category pills"
            ) { v -> onUpdate { it.copy(homeCategoryPillAlpha = (v * 20f).roundToInt() / 20f) } }
            Spacer(Modifier.height(10.dp))
            Text("Visible Category Pills (up to 4)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Originals", "TV Shows", "Sports", "Movies", "Series", "Anime", "Live").forEach { cat ->
                    val enabled = cat in s.visibleCategories
                    FilterChip(
                        selected = enabled,
                        onClick = {
                            onUpdate {
                                val next = if (enabled) {
                                    (it.visibleCategories - cat).ifEmpty { listOf("Movies") }
                                } else {
                                    (it.visibleCategories + cat).distinct()
                                }
                                it.copy(visibleCategories = next)
                            }
                        },
                        label = { Text(cat, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ScoldColors.TextPrimary,
                            selectedLabelColor = ScoldColors.Background,
                            containerColor = ScoldColors.SurfaceElevated,
                            labelColor = ScoldColors.TextSecondary
                        )
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            DropdownSettingRow("Content Sorting", listOf("Default", "Rating", "Title", "Year"), s.homeContentSort) { sort ->
                onUpdate { it.copy(homeContentSort = sort) }
            }
            Spacer(Modifier.height(8.dp))
            DropdownSettingRow(
                "Default Home Section",
                listOf("All", "Originals", "TV Shows", "Sports", "Movies", "Series", "Anime", "Live"),
                s.defaultHomeSection
            ) { sec ->
                onUpdate { it.copy(defaultHomeSection = sec) }
            }
            Spacer(Modifier.height(8.dp))
            val sourceOptions = remember(activeProviders, s.defaultHomeSource) {
                buildList {
                    add("All")
                    add(ScoldSettings.TMDB_SOURCE)
                    activeProviders.forEach { if (it !in this) add(it) }
                    if (s.defaultHomeSource.isNotBlank() && s.defaultHomeSource !in this) {
                        add(s.defaultHomeSource)
                    }
                }
            }
            DropdownSettingRow(
                "Default Source",
                sourceOptions,
                s.defaultHomeSource.ifBlank { "All" }
            ) { src ->
                onUpdate { it.copy(defaultHomeSource = src, lastHomeSource = src) }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "TMDB Connection",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = ScoldColors.TextPrimary
            )
            Text(
                "Primary: Connect your TMDB account in browser. Secondary: Paste a v3 API key or v4 Read Access Token.",
                fontSize = 10.5.sp,
                color = ScoldColors.TextSecondary
            )
            Spacer(Modifier.height(8.dp))
            val ctx = androidx.compose.ui.platform.LocalContext.current
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            val isTmdbConnected = s.tmdbSessionId.isNotBlank()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (s.tmdbApiKey.isNotBlank()) {
                            scope.launch {
                                val res = com.scold.app.ScoldApp.instance.metadataEnricher
                                    .createTmdbRequestToken(s.tmdbApiKey)
                                res.onSuccess { token ->
                                    val authUrl = "https://www.themoviedb.org/authenticate/$token?redirect_to=scold://tmdb-auth"
                                    runCatching {
                                        ctx.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse(authUrl)
                                            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                }.onFailure {
                                    runCatching {
                                        ctx.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse("https://www.themoviedb.org/settings/api")
                                            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                }
                            }
                        } else {
                            runCatching {
                                ctx.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse("https://www.themoviedb.org/settings/api")
                                    ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF01B4E4),
                        contentColor = Color(0xFF0D253F)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isTmdbConnected) {
                            "Connected${s.tmdbAccountName.takeIf { it.isNotBlank() }?.let { " (@$it)" }.orEmpty()}"
                        } else if (s.tmdbApiKey.isNotBlank()) {
                            "Connect via Browser"
                        } else {
                            "Open TMDB in Browser"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isTmdbConnected) {
                    OutlinedButton(
                        onClick = {
                            onUpdate { it.copy(tmdbSessionId = "", tmdbAccountName = "") }
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Disconnect", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Option 2: API Key / v4 Read Access Token",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ScoldColors.TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            androidx.compose.material3.OutlinedTextField(
                value = s.tmdbApiKey,
                onValueChange = { key -> onUpdate { it.copy(tmdbApiKey = key.trim()) } },
                placeholder = { Text("Paste TMDB v3 key or v4 token", fontSize = 12.sp, color = ScoldColors.TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ScoldColors.SurfaceElevated,
                    unfocusedContainerColor = ScoldColors.Surface,
                    focusedBorderColor = Color(0xFF01B4E4),
                    unfocusedBorderColor = ScoldColors.GlassBorder,
                    focusedTextColor = ScoldColors.TextPrimary,
                    unfocusedTextColor = ScoldColors.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedButton(
            onClick = {
                val d = ScoldSettings()
                onUpdate {
                    it.copy(
                        visibleCategories = d.visibleCategories,
                        homeShowCategoryBar = d.homeShowCategoryBar,
                        homeCategoryBarStyle = d.homeCategoryBarStyle,
                        homeCategoryBarPosition = d.homeCategoryBarPosition,
                        homeCategoryShowChevron = d.homeCategoryShowChevron,
                        homeCategoryShowBorder = d.homeCategoryShowBorder,
                        homeCategoryPillRadius = d.homeCategoryPillRadius,
                        homeCategoryPillHeight = d.homeCategoryPillHeight,
                        homeCategoryPillAlpha = d.homeCategoryPillAlpha,
                        homeShowHero = d.homeShowHero,
                        homeHeroStyle = d.homeHeroStyle,
                        homeHeroPosterStyle = d.homeHeroPosterStyle,
                        homeHeroHeight = d.homeHeroHeight,
                        homeHeroIndicator = d.homeHeroIndicator,
                        homeHeroAutoSlide = d.homeHeroAutoSlide,
                        homeHeroParallax = d.homeHeroParallax,
                        homeHeroShowButtons = d.homeHeroShowButtons,
                        homeHeroShowMeta = d.homeHeroShowMeta,
                        homeHeroShowSynopsis = d.homeHeroShowSynopsis,
                        homeHeroSlideSeconds = d.homeHeroSlideSeconds,
                        homeHeroVignette = d.homeHeroVignette,
                        homeHeroPeekEnabled = d.homeHeroPeekEnabled,
                        homeHeroPeekPaddingDp = d.homeHeroPeekPaddingDp,
                        homeHeroCardSpacingDp = d.homeHeroCardSpacingDp,
                        homeHeroCardCornerRadius = d.homeHeroCardCornerRadius,
                        homeHeroShowCardBorder = d.homeHeroShowCardBorder,
                        homeHeroShowBadge = d.homeHeroShowBadge,
                        homeHeroBadgeText = d.homeHeroBadgeText,
                        homeHeroBadgeColor = d.homeHeroBadgeColor,
                        homeHeroShowBadgeDivider = d.homeHeroShowBadgeDivider,
                        homeHeroTitleMode = d.homeHeroTitleMode,
                        homeHeroWatchButtonStyle = d.homeHeroWatchButtonStyle,
                        homeHeroShowWatchlistBtn = d.homeHeroShowWatchlistBtn,
                        homeHeroShowInfoBtn = d.homeHeroShowInfoBtn,
                        homeHeroBottomAreaSolid = d.homeHeroBottomAreaSolid,
                        homeShowBottomVignette = d.homeShowBottomVignette,
                        homeCardStyle = d.homeCardStyle,
                        homeCardSize = d.homeCardSize,
                        homeCardCornerRadius = d.homeCardCornerRadius,
                        homeCardTitlePosition = d.homeCardTitlePosition,
                        homeCardShowQuality = d.homeCardShowQuality,
                        homeCardShowRating = d.homeCardShowRating,
                        homeCardShowProvider = d.homeCardShowProvider,
                        homeCardShowYear = d.homeCardShowYear,
                        homeHeaderStyle = d.homeHeaderStyle,
                        homeSectionSpacing = d.homeSectionSpacing,
                        homeShowViewMore = d.homeShowViewMore,
                        homeShowRankNumbers = d.homeShowRankNumbers,
                        homeShowTopSourcePill = d.homeShowTopSourcePill,
                        homeTopSourcePillPosition = d.homeTopSourcePillPosition,
                        homeSourcePillScale = d.homeSourcePillScale,
                        homeShowSearchShortcut = d.homeShowSearchShortcut,
                        homeKeepWatchingStyle = d.homeKeepWatchingStyle,
                        showContinueWatching = d.showContinueWatching,
                        showRecentlyWatched = d.showRecentlyWatched,
                        showFavoritesOnHome = d.showFavoritesOnHome,
                        homeContentSort = d.homeContentSort,
                        defaultHomeSection = d.defaultHomeSection
                    )
                }
            },
            shape = CircleShape,
            border = BorderStroke(1.dp, ScoldColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = ScoldColors.TextPrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Reset Home Defaults", color = ScoldColors.TextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

// --- 3b. Search Screen Customization + Live Preview ---
@Composable
private fun SearchScreenSectionContent(
    s: ScoldSettings,
    onUpdate: ((ScoldSettings) -> ScoldSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsCard("Live Preview") {
            SearchPreviewCard(s)
        }

        SettingsCard("Search Bar & Header") {
            ChipSelector("Search Bar Style", listOf("Liquid Glass", "Solid", "Outline"), s.searchBarStyle) { v ->
                onUpdate { it.copy(searchBarStyle = v) }
            }
            Spacer(Modifier.height(10.dp))
            SliderSettingRow(
                title = "Search Bar Corner Radius",
                subtitle = "Shape from crisp rounded box to full pill",
                value = s.searchBarRadius.toFloat(),
                valueRange = 8f..32f,
                valueLabel = "${s.searchBarRadius}dp"
            ) { v -> onUpdate { it.copy(searchBarRadius = v.roundToInt()) } }
            Spacer(Modifier.height(6.dp))
            ToggleRow("Show Source Count Badge", "Display active source count beside Search title", s.searchShowSourceBadge) { v ->
                onUpdate { it.copy(searchShowSourceBadge = v) }
            }
            ToggleRow("Show Sort & Filter Button", "Display Sort & Filter pill in Search header", s.searchShowSortButton) { v ->
                onUpdate { it.copy(searchShowSortButton = v) }
            }
            ToggleRow("Show Provider Chips", "Display horizontal source switcher chips", s.searchShowProviderChips) { v ->
                onUpdate { it.copy(searchShowProviderChips = v) }
            }
            ToggleRow("Show Recent Searches", "Display recent search history chips when blank", s.searchShowRecentChips) { v ->
                onUpdate { it.copy(searchShowRecentChips = v) }
            }
            ToggleRow("Show Result Count", "Display title count line above results grid", s.searchShowResultCount) { v ->
                onUpdate { it.copy(searchShowResultCount = v) }
            }
        }

        SettingsCard("Results Grid & Badges") {
            ChipSelector("Grid Columns", listOf("2", "3", "4"), s.searchGridColumns.toString()) { v ->
                onUpdate { it.copy(searchGridColumns = v.toIntOrNull() ?: 3) }
            }
            Spacer(Modifier.height(10.dp))
            ChipSelector(
                "Default Sort Order",
                listOf("Default", "Latest Year", "Highest Rated", "Title (A–Z)", "Quality (4K→SD)"),
                s.searchDefaultSort
            ) { v -> onUpdate { it.copy(searchDefaultSort = v) } }
            Spacer(Modifier.height(10.dp))
            SliderSettingRow(
                title = "Poster Corner Radius",
                subtitle = "Rounded corners for Search poster cards",
                value = s.searchCardCornerRadius.toFloat(),
                valueRange = 6f..24f,
                valueLabel = "${s.searchCardCornerRadius}dp"
            ) { v -> onUpdate { it.copy(searchCardCornerRadius = v.roundToInt()) } }
            ToggleRow("Show Rating Badges", "Display star rating on Search posters", s.searchShowRatingBadges) { v ->
                onUpdate { it.copy(searchShowRatingBadges = v) }
            }
            ToggleRow("Show Provider Badges", "Display source name badge on Search posters", s.searchShowProviderBadges) { v ->
                onUpdate { it.copy(searchShowProviderBadges = v) }
            }
        }

        OutlinedButton(
            onClick = {
                val d = ScoldSettings()
                onUpdate {
                    it.copy(
                        searchBarStyle = d.searchBarStyle,
                        searchBarRadius = d.searchBarRadius,
                        searchGridColumns = d.searchGridColumns,
                        searchCardCornerRadius = d.searchCardCornerRadius,
                        searchShowSourceBadge = d.searchShowSourceBadge,
                        searchShowSortButton = d.searchShowSortButton,
                        searchShowProviderChips = d.searchShowProviderChips,
                        searchShowRecentChips = d.searchShowRecentChips,
                        searchShowResultCount = d.searchShowResultCount,
                        searchShowRatingBadges = d.searchShowRatingBadges,
                        searchShowProviderBadges = d.searchShowProviderBadges,
                        searchDefaultSort = d.searchDefaultSort
                    )
                }
            },
            shape = CircleShape,
            border = BorderStroke(0.9.dp, ScoldColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset Search Defaults", color = ScoldColors.TextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SearchPreviewCard(s: ScoldSettings) {
    val barShape = RoundedCornerShape(s.searchBarRadius.coerceIn(8, 32).dp)
    val cardCorner = (s.searchCardCornerRadius.coerceIn(6, 24) * 0.65f).dp
    val cols = s.searchGridColumns.coerceIn(2, 4)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ScoldColors.Background.copy(alpha = 0.85f))
            .border(0.8.dp, ScoldColors.Border, RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Search", color = ScoldColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                if (s.searchShowSourceBadge) {
                    Text(
                        "3 sources",
                        color = ScoldColors.CrimsonBright,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ScoldColors.CrimsonSoft)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            if (s.searchShowSortButton) {
                Text(
                    "Sort & Filter",
                    color = ScoldColors.TextPrimary,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ScoldColors.GlassFillElevated)
                        .border(0.6.dp, ScoldColors.Border, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        val barMod = when (s.searchBarStyle) {
            "Solid" -> Modifier.fillMaxWidth().clip(barShape).background(ScoldColors.SurfaceElevated, barShape)
            "Outline" -> Modifier.fillMaxWidth().clip(barShape).border(1.dp, ScoldColors.Border, barShape)
            else -> Modifier.fillMaxWidth().clip(barShape).background(ScoldColors.GlassFillElevated, barShape).border(0.75.dp, Color.White.copy(alpha = 0.28f), barShape)
        }
        Row(
            modifier = barMod.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Rounded.Search, null, tint = ScoldColors.TextSecondary, modifier = Modifier.size(12.dp))
            Text("Search movies, series…", color = ScoldColors.TextMuted, fontSize = 9.5.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.Close, null, tint = ScoldColors.TextMuted, modifier = Modifier.size(10.dp))
        }
        if (s.searchShowProviderChips) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("All", "4K HDHUB", "Movies4u").forEachIndexed { idx, label ->
                    Text(
                        label,
                        fontSize = 8.sp,
                        fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Medium,
                        color = if (idx == 0) ScoldColors.TextPrimary else ScoldColors.TextSecondary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (idx == 0) ScoldColors.Crimson.copy(alpha = 0.25f) else ScoldColors.GlassFill)
                            .border(0.5.dp, if (idx == 0) ScoldColors.CrimsonBright.copy(alpha = 0.6f) else ScoldColors.Border, CircleShape)
                            .padding(horizontal = 7.dp, vertical = 2.5.dp)
                    )
                }
            }
        }
        if (s.searchShowRecentChips) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf("Dark", "Inception").forEach { t ->
                    Text(
                        "$t ×",
                        fontSize = 7.5.sp,
                        color = ScoldColors.TextMuted,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ScoldColors.GlassFill)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        if (s.searchShowResultCount) {
            Text(
                "120+ titles${if (s.searchDefaultSort != "Default") " • ${s.searchDefaultSort}" else ""}",
                fontSize = 8.5.sp,
                color = ScoldColors.TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(cols) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(cardCorner))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF282D38), ScoldColors.Crimson.copy(alpha = 0.28f + idx * 0.06f)))
                        )
                        .border(0.5.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(cardCorner))
                ) {
                    if (s.searchShowRatingBadges) {
                        Text(
                            "8.${idx + 1}",
                            fontSize = 6.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(3.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xAA000000))
                                .padding(horizontal = 3.dp, vertical = 1.dp)
                        )
                    }
                    if (s.searchShowProviderBadges) {
                        Text(
                            "SRC",
                            fontSize = 6.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(3.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(ScoldColors.Crimson.copy(alpha = 0.75f))
                                .padding(horizontal = 3.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- 3c. Library Screen Customization + Live Preview ---
@Composable
private fun LibraryScreenSectionContent(
    s: ScoldSettings,
    onUpdate: ((ScoldSettings) -> ScoldSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsCard("Live Preview") {
            LibraryPreviewCard(s)
        }

        SettingsCard("Layout & Tabs") {
            ChipSelector("Layout Mode", listOf("Grid", "List"), s.libraryLayoutMode) { v ->
                onUpdate { it.copy(libraryLayoutMode = v) }
            }
            Spacer(Modifier.height(10.dp))
            val tabNames = listOf("Saved", "History", "Downloads")
            ChipSelector("Default Tab", tabNames, tabNames.getOrElse(s.libraryDefaultTab) { "Saved" }) { v ->
                onUpdate { it.copy(libraryDefaultTab = tabNames.indexOf(v).coerceIn(0, 2)) }
            }
            Spacer(Modifier.height(10.dp))
            ChipSelector("Saved Sort Order", listOf("Newest", "Oldest"), s.savedSortOrder) { v ->
                onUpdate { it.copy(savedSortOrder = v) }
            }
            Spacer(Modifier.height(6.dp))
            ToggleRow("Show Library Title", "Display 'Library' heading above segmented tabs", s.libraryShowHeaderTitle) { v ->
                onUpdate { it.copy(libraryShowHeaderTitle = v) }
            }
            ToggleRow("Show Tab Counts", "Show item counts inside Saved / History / Downloads tabs", s.libraryShowTabCounts) { v ->
                onUpdate { it.copy(libraryShowTabCounts = v) }
            }
            ToggleRow("Show Sort Row", "Display New Saved / Old Saved quick switch row", s.libraryShowSortRow) { v ->
                onUpdate { it.copy(libraryShowSortRow = v) }
            }
        }

        SettingsCard("Cards & Badges") {
            if (s.libraryLayoutMode == "Grid") {
                ChipSelector("Grid Columns", listOf("2", "3", "4"), s.libraryGridColumns.toString()) { v ->
                    onUpdate { it.copy(libraryGridColumns = v.toIntOrNull() ?: 3) }
                }
                Spacer(Modifier.height(10.dp))
            }
            SliderSettingRow(
                title = "Card Corner Radius",
                subtitle = "Rounded corners for Library posters and list rows",
                value = s.libraryCardCornerRadius.toFloat(),
                valueRange = 6f..24f,
                valueLabel = "${s.libraryCardCornerRadius}dp"
            ) { v -> onUpdate { it.copy(libraryCardCornerRadius = v.roundToInt()) } }
            ToggleRow("Show Rating Badges", "Display star rating on Saved titles", s.libraryShowRatingBadges) { v ->
                onUpdate { it.copy(libraryShowRatingBadges = v) }
            }
            ToggleRow("Show Provider Badges", "Display source name on Saved titles", s.libraryShowProviderBadges) { v ->
                onUpdate { it.copy(libraryShowProviderBadges = v) }
            }
        }

        OutlinedButton(
            onClick = {
                val d = ScoldSettings()
                onUpdate {
                    it.copy(
                        libraryDefaultTab = d.libraryDefaultTab,
                        libraryLayoutMode = d.libraryLayoutMode,
                        libraryGridColumns = d.libraryGridColumns,
                        libraryCardCornerRadius = d.libraryCardCornerRadius,
                        libraryShowHeaderTitle = d.libraryShowHeaderTitle,
                        libraryShowSortRow = d.libraryShowSortRow,
                        libraryShowTabCounts = d.libraryShowTabCounts,
                        libraryShowProgressBar = d.libraryShowProgressBar,
                        libraryShowRatingBadges = d.libraryShowRatingBadges,
                        libraryShowProviderBadges = d.libraryShowProviderBadges,
                        savedSortOrder = d.savedSortOrder
                    )
                }
            },
            shape = CircleShape,
            border = BorderStroke(0.9.dp, ScoldColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset Library Defaults", color = ScoldColors.TextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LibraryPreviewCard(s: ScoldSettings) {
    val cardCorner = (s.libraryCardCornerRadius.coerceIn(6, 24) * 0.65f).dp
    val cols = s.libraryGridColumns.coerceIn(2, 4)
    val tabs = if (s.libraryShowTabCounts) listOf("Saved (12)", "History (5)", "DL (2)") else listOf("Saved", "History", "Downloads")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ScoldColors.Background.copy(alpha = 0.85f))
            .border(0.8.dp, ScoldColors.Border, RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (s.libraryShowHeaderTitle) {
            Text("Library", color = ScoldColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(ScoldColors.GlassFill)
                .border(0.6.dp, ScoldColors.Border, CircleShape)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                val active = idx == s.libraryDefaultTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (active) ScoldColors.TextPrimary else Color.Transparent)
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        fontSize = 8.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) ScoldColors.Background else ScoldColors.TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
        if (s.libraryShowSortRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Hold a poster to select", color = ScoldColors.TextMuted, fontSize = 7.5.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Newest", "Oldest").forEach { o ->
                        val active = s.savedSortOrder == o
                        Text(
                            if (o == "Newest") "New Saved" else "Old Saved",
                            fontSize = 7.sp,
                            color = if (active) ScoldColors.CrimsonBright else ScoldColors.TextSecondary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) ScoldColors.Crimson.copy(alpha = 0.2f) else ScoldColors.GlassFill)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
        if (s.libraryLayoutMode == "List") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(2) { idx ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(cardCorner))
                            .background(ScoldColors.GlassFill)
                            .border(0.6.dp, ScoldColors.Border, RoundedCornerShape(cardCorner))
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 28.dp, height = 40.dp)
                                .clip(RoundedCornerShape((cardCorner.value * 0.7f).dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF282D38), ScoldColors.Crimson.copy(alpha = 0.35f))))
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Saved Title ${idx + 1}", color = ScoldColors.TextPrimary, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            val meta = buildList {
                                if (s.libraryShowProviderBadges) add("4K HDHUB")
                                add("2025")
                                if (s.libraryShowRatingBadges) add("★ 8.${idx + 4}")
                            }.joinToString(" · ")
                            Text(meta, color = ScoldColors.TextSecondary, fontSize = 7.5.sp)
                        }
                    }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(cols) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(cardCorner))
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF282D38), ScoldColors.Crimson.copy(alpha = 0.30f + idx * 0.05f)))
                            )
                            .border(0.5.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(cardCorner))
                    ) {
                        if (s.libraryShowRatingBadges) {
                            Text(
                                "8.${idx + 2}",
                                fontSize = 6.5.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(3.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xAA000000))
                                    .padding(horizontal = 3.dp, vertical = 1.dp)
                            )
                        }
                        if (s.libraryShowProviderBadges) {
                            Text(
                                "SRC",
                                fontSize = 6.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(3.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(ScoldColors.Crimson.copy(alpha = 0.75f))
                                    .padding(horizontal = 3.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePreviewCard(settings: ScoldSettings) {
    val isEditorial = settings.homeHeroStyle == "Editorial Card"
    val isShowcase = settings.homeHeroStyle == "Showcase Card"
    val isMinimal = settings.homeHeroStyle == "Minimal"
    val heroDp = when (settings.homeHeroHeight) {
        "Compact" -> 104.dp
        "Standard" -> 122.dp
        "Full" -> 152.dp
        else -> 136.dp
    }
    val cardAspect = when (settings.homeCardStyle) {
        "Backdrop 16:9" -> 16f / 9f
        "Square" -> 1f
        else -> 2f / 3f
    }
    val corner = (settings.homeCardCornerRadius * 0.55f).coerceIn(5f, 14f).dp
    val previewBadgeColor = when (settings.homeHeroBadgeColor) {
        "Theme Accent" -> ScoldColors.CrimsonBright
        "White" -> Color.White
        "Cyan" -> Color(0xFF38BDF8)
        "Crimson" -> Color(0xFFFB7185)
        else -> Color(0xFFF5B942)
    }

    val miniCatBar: @Composable () -> Unit = {
        if (settings.homeShowCategoryBar) {
            val pills = settings.visibleCategories.ifEmpty { listOf("Originals", "TV Shows", "Sports", "Movies") }.take(4)
            val miniRadius = (settings.homeCategoryPillRadius * 0.55f).dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pills.forEach { lbl ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(17.dp)
                            .clip(RoundedCornerShape(miniRadius))
                            .background(
                                if (settings.homeCategoryBarStyle == "Outline Only") Color.Transparent
                                else Color.White.copy(alpha = settings.homeCategoryPillAlpha.coerceIn(0.06f, 0.35f))
                            )
                            .then(
                                if (settings.homeCategoryShowBorder) {
                                    Modifier.border(0.55.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(miniRadius))
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(lbl, color = Color.White.copy(alpha = 0.92f), fontSize = 6.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
                if (settings.homeCategoryShowChevron) {
                    Box(
                        modifier = Modifier
                            .size(17.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(0.55.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ScoldColors.Background)
            .border(0.8.dp, ScoldColors.Border, RoundedCornerShape(18.dp))
            .padding(top = if (settings.homeShowCategoryBar && settings.homeCategoryBarPosition == "Top") 8.dp else 0.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (settings.homeShowCategoryBar && settings.homeCategoryBarPosition == "Top") {
            miniCatBar()
        }
        if (settings.homeShowHero) {
            val heroShape = RoundedCornerShape(
                when {
                    isShowcase -> (settings.homeHeroCardCornerRadius * 0.6f).dp
                    isEditorial -> 14.dp
                    else -> 0.dp
                }
            )
            val isPortraitHero = settings.homeHeroPosterStyle == "Portrait"
            val peekPad = if (isShowcase && settings.homeHeroPeekEnabled) (settings.homeHeroPeekPaddingDp * 0.55f).coerceIn(6f, 22f).dp else 0.dp
            val cardGap = (settings.homeHeroCardSpacingDp * 0.45f).coerceIn(3f, 10f).dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroDp)
            ) {
                if (isShowcase && settings.homeHeroPeekEnabled) {
                    // Left peeking adjacent card
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .width(peekPad)
                            .height(heroDp - 14.dp)
                            .clip(RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(ScoldColors.SurfaceBright.copy(alpha = 0.7f), ScoldColors.Background.copy(alpha = 0.9f))
                                )
                            )
                            .border(0.6.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp))
                    )
                    // Right peeking adjacent card
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(peekPad)
                            .height(heroDp - 14.dp)
                            .clip(RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(ScoldColors.ThemeOrbA.copy(alpha = 0.45f), ScoldColors.Background.copy(alpha = 0.9f))
                                )
                            )
                            .border(0.6.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            when {
                                isShowcase -> Modifier.padding(
                                    horizontal = if (settings.homeHeroPeekEnabled) peekPad + cardGap else 8.dp
                                )
                                isEditorial -> Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                else -> Modifier
                            }
                        )
                        .clip(heroShape)
                        .background(
                            if (isPortraitHero) {
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF151923),
                                        ScoldColors.ThemeOrbA.copy(alpha = 0.42f),
                                        Color(0xFF151923)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        ScoldColors.SurfaceBright,
                                        ScoldColors.ThemeOrbA.copy(alpha = 0.28f),
                                        ScoldColors.Background
                                    )
                                )
                            }
                        )
                        .then(
                            when {
                                isShowcase && settings.homeHeroShowCardBorder ->
                                    Modifier.border(0.85.dp, Color.White.copy(alpha = 0.28f), heroShape)
                                isEditorial ->
                                    Modifier.border(0.8.dp, Color.White.copy(alpha = 0.28f), heroShape)
                                else -> Modifier
                            }
                        )
                ) {
                    if (isPortraitHero) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .fillMaxHeight(0.92f)
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(ScoldColors.Crimson.copy(alpha = 0.45f), ScoldColors.SurfaceBright)
                                    )
                                )
                                .border(0.6.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.48f to if (settings.homeHeroBottomAreaSolid) Color.Black.copy(alpha = 0.38f) else Color.Transparent,
                                    1f to if (settings.homeHeroBottomAreaSolid) Color.Black.copy(alpha = 0.94f)
                                    else ScoldColors.Background.copy(alpha = settings.homeHeroVignette.coerceIn(0.45f, 1f))
                                )
                            )
                    )
                    // Mini top header pills (reflects ALL Appearance themes, Left/Right Position, and Size Slider)
                    val pillOnRight = settings.homeTopSourcePillPosition == "Right"
                    val pScale = settings.homeSourcePillScale.coerceIn(0.75f, 1.35f)
                    val pGrad = ScoldColors.gradientsEnabled
                    val pGlow = ScoldColors.glowEnabled
                    val pLight = ScoldColors.isLightMode
                    val pAmoled = ScoldColors.isAmoledMode
                    val pStyle = ScoldColors.surfaceStyle
                    val pLightTone = ScoldColors.glassColorTone == "Light Translucent"
                    val miniPillBg = when (pStyle) {
                        "Solid" -> Brush.verticalGradient(listOf(ScoldColors.SurfaceElevated, ScoldColors.SurfaceElevated))
                        "Soft Glass" -> if (pLight) {
                            Brush.verticalGradient(listOf(Color(0xE6FFFFFF), Color(0xD8EDF1F7)))
                        } else {
                            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.20f), Color(0xFFE2E8F0).copy(alpha = 0.10f)))
                        }
                        "Smoky Glass" -> if (pLight) {
                            Brush.verticalGradient(listOf(Color(0xE8F3F5F8), Color(0xDCE6E9EF)))
                        } else {
                            Brush.verticalGradient(listOf(Color(0xD8202227), Color(0xE014161A)))
                        }
                        "Frosted Glass" -> Brush.verticalGradient(
                            listOf(ScoldColors.SurfaceElevated.copy(alpha = 0.86f), ScoldColors.Surface.copy(alpha = 0.80f))
                        )
                        else -> when {
                            pLightTone && !pLight -> Brush.verticalGradient(listOf(Color(0x38FFFFFF), Color(0x20E2E8F0)))
                            pAmoled -> Brush.verticalGradient(listOf(Color(0xDF060609), Color(0xEB000000)))
                            pLight -> Brush.verticalGradient(listOf(ScoldColors.GlassFillElevated.copy(alpha = 0.88f), ScoldColors.Surface.copy(alpha = 0.78f)))
                            else -> Brush.verticalGradient(listOf(ScoldColors.GlassFillElevated.copy(alpha = 0.78f), ScoldColors.GlassWarmTint.copy(alpha = 0.56f)))
                        }
                    }
                    val miniPillBorder = when (pStyle) {
                        "Solid" -> Brush.verticalGradient(listOf(ScoldColors.Border, ScoldColors.Border))
                        "Soft Glass" -> Brush.verticalGradient(listOf(Color.White.copy(alpha = if (pLight) 0.92f else 0.36f), Color.White.copy(alpha = 0.10f)))
                        else -> when {
                            pGlow && pGrad -> ScoldColors.buildGradientBrush(
                                listOf(ScoldColors.GlassPearlHighlight.copy(alpha = 0.65f), ScoldColors.Crimson.copy(alpha = 0.55f))
                            )
                            pLight -> Brush.verticalGradient(listOf(ScoldColors.TextPrimary.copy(alpha = 0.45f), ScoldColors.Border))
                            else -> Brush.verticalGradient(listOf(ScoldColors.GlassPearlHighlight.copy(alpha = 0.62f), ScoldColors.Border.copy(alpha = 0.72f)))
                        }
                    }
                    val miniPillInk = if (pLight) ScoldColors.TextPrimary else Color.White
                    val miniPill: @Composable () -> Unit = {
                        if (settings.homeShowTopSourcePill) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(miniPillBg, CircleShape)
                                    .border(0.65.dp, miniPillBorder, CircleShape)
                                    .padding(horizontal = (7f * pScale).dp, vertical = (3f * pScale).dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy((3f * pScale).dp)
                            ) {
                                Icon(Icons.Rounded.GridView, contentDescription = null, tint = miniPillInk, modifier = Modifier.size((8f * pScale).dp))
                                Text("ALL SOURCES", color = miniPillInk, fontSize = (6.5f * pScale).sp, fontWeight = FontWeight.Bold)
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = miniPillInk.copy(0.85f), modifier = Modifier.size((8f * pScale).dp))
                            }
                        } else Spacer(Modifier.width(1.dp))
                    }
                    val miniSearch: @Composable () -> Unit = {
                        if (settings.homeShowSearchShortcut) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(miniPillBg, CircleShape)
                                    .border(0.55.dp, miniPillBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = miniPillInk, modifier = Modifier.size(10.dp))
                            }
                        } else Spacer(Modifier.width(1.dp))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (pillOnRight) {
                            miniSearch()
                            miniPill()
                        } else {
                            miniPill()
                            miniSearch()
                        }
                    }

                    // Poster mode micro badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 30.dp, end = 8.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.50f))
                            .padding(horizontal = 5.dp, vertical = 1.5.dp)
                    ) {
                        Text(
                            if (isPortraitHero) "Portrait" else "Wide",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 5.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 12.dp, vertical = if (settings.homeHeroIndicator == "Hidden") 8.dp else 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (isShowcase && settings.homeHeroShowBadge) {
                            Text(
                                text = "LATEST RELEASE",
                                color = previewBadgeColor,
                                fontSize = 6.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp
                            )
                            if (settings.homeHeroShowBadgeDivider) {
                                Box(
                                    modifier = Modifier
                                        .width(44.dp)
                                        .height(0.8.dp)
                                        .background(previewBadgeColor.copy(alpha = 0.65f))
                                )
                            }
                        }
                        if (!isShowcase && settings.homeHeroShowMeta && !isMinimal) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xAA0C1018))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) { Text("Movie", color = Color.White, fontSize = 5.5.sp, fontWeight = FontWeight.Bold) }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xAA0C1018))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) { Text("★ 8.7", color = ScoldColors.Gold, fontSize = 5.5.sp, fontWeight = FontWeight.Bold) }
                            }
                        }
                        val titleLabel = when (settings.homeHeroTitleMode) {
                            "Logo Only" -> "DUNE II"
                            else -> "DUNE: PART TWO"
                        }
                        Text(
                            titleLabel,
                            color = Color.White,
                            fontSize = when (settings.homeHeroTitleMode) {
                                "Logo Only" -> 12.5.sp
                                else -> if (isShowcase) 10.sp else 12.sp
                            },
                            fontWeight = FontWeight.Black,
                            letterSpacing = if (settings.homeHeroTitleMode == "Logo Only") 1.8.sp else 0.6.sp
                        )
                        if (isShowcase && settings.homeHeroShowMeta) {
                            Text("2024 • Sci-Fi • ★ 8.7", color = Color.White.copy(alpha = 0.78f), fontSize = 5.8.sp)
                        }
                        if (settings.homeHeroShowSynopsis && !isMinimal) {
                            Text(
                                "Epic sci-fi cinema rendered in ultra-realistic glass.",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 6.5.sp,
                                maxLines = 1
                            )
                        }
                        if (settings.homeHeroShowButtons) {
                            val isGlassOutline = settings.homeHeroWatchButtonStyle == "Glass Outline"
                            val isAccentBtn = settings.homeHeroWatchButtonStyle == "Theme Accent"
                            val previewBtnShape = if (isShowcase && settings.homeHeroWatchButtonStyle != "Pill White") RoundedCornerShape(5.dp) else CircleShape
                            val btnBg = when {
                                isGlassOutline -> Color.White.copy(alpha = 0.14f)
                                isAccentBtn -> ScoldColors.Crimson
                                else -> Color.White
                            }
                            val btnInk = if (isGlassOutline || isAccentBtn) Color.White else Color.Black
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(previewBtnShape)
                                        .background(btnBg)
                                        .then(
                                            if (isGlassOutline) Modifier.border(0.7.dp, Color.White.copy(alpha = 0.62f), previewBtnShape)
                                            else Modifier
                                        )
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = btnInk, modifier = Modifier.size(8.dp))
                                        Text("Watch Now", color = btnInk, fontSize = 6.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (!isMinimal && settings.homeHeroShowWatchlistBtn) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(if (isShowcase) RoundedCornerShape(5.dp) else CircleShape)
                                            .background(if (isShowcase) Color(0x33FFFFFF) else Color(0x66FFFFFF))
                                            .border(0.6.dp, Color.White.copy(alpha = 0.35f), if (isShowcase) RoundedCornerShape(5.dp) else CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(9.dp))
                                    }
                                }
                                if (!isMinimal && settings.homeHeroShowInfoBtn) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(if (isShowcase) RoundedCornerShape(5.dp) else CircleShape)
                                            .background(Color(0x33FFFFFF))
                                            .border(0.6.dp, Color.White.copy(alpha = 0.35f), if (isShowcase) RoundedCornerShape(5.dp) else CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Info, contentDescription = null, tint = Color.White, modifier = Modifier.size(8.5.dp))
                                    }
                                }
                            }
                        }
                    }

                    if (settings.homeHeroIndicator != "Hidden") {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            repeat(3) { i ->
                                val sel = i == 0
                                when (settings.homeHeroIndicator) {
                                    "Dots" -> Box(Modifier.size(if (sel) 5.dp else 3.5.dp).clip(CircleShape).background(if (sel) Color.White else Color.White.copy(0.3f)))
                                    "Dash" -> Box(Modifier.width(10.dp).height(2.dp).clip(CircleShape).background(if (sel) Color.White else Color.White.copy(0.3f)))
                                    else -> Box(Modifier.width(if (sel) 12.dp else 4.dp).height(3.dp).clip(CircleShape).background(if (sel) ScoldColors.CrimsonBright else Color.White.copy(0.3f)))
                                }
                            }
                        }
                    }
                }
            }
            if (settings.homeShowCategoryBar && settings.homeCategoryBarPosition == "Below Hero") {
                miniCatBar()
            }
        } else {
            Spacer(Modifier.height(6.dp))
        }

        // Live Keep Watching Preview (reflects Wide Backdrop / Portrait)
        if (settings.showContinueWatching) {
            val kwIsPortrait = settings.homeKeepWatchingStyle == "Portrait"
            val kwAspect = if (kwIsPortrait) 2f / 3f else 16f / 9f
            Column(modifier = Modifier.padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Keep Watching · ${settings.homeKeepWatchingStyle}",
                    color = ScoldColors.TextPrimary,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(if (kwIsPortrait) 3 else 2) { idx ->
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(kwAspect)
                                    .clip(RoundedCornerShape(corner))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF28201E), ScoldColors.Crimson.copy(alpha = 0.30f + idx * 0.08f))
                                        )
                                    )
                                    .border(0.6.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(corner))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .height(2.5.dp)
                                        .background(Color.White.copy(alpha = 0.22f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(if (idx == 0) 0.62f else 0.34f)
                                            .fillMaxHeight()
                                            .background(ScoldColors.CrimsonBright)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Mini Section Header + Cards
        Column(modifier = Modifier.padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (settings.homeHeaderStyle == "Accent Bar") {
                        Box(Modifier.width(2.5.dp).height(11.dp).clip(CircleShape).background(ScoldColors.AccentBrush))
                    }
                    Text(
                        if (settings.homeHeaderStyle == "Minimal") "TRENDING NOW" else "Trending Now",
                        color = ScoldColors.TextPrimary,
                        fontSize = if (settings.homeHeaderStyle == "Minimal") 8.5.sp else 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (settings.homeShowViewMore) {
                    Text(
                        if (settings.homeHeaderStyle == "Pill") "See All ›" else "View more ›",
                        color = ScoldColors.TextSecondary,
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                val count = if (settings.homeCardStyle == "Backdrop 16:9") 2 else 3
                repeat(count) { idx ->
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(cardAspect)
                                .clip(RoundedCornerShape(corner))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF2E231B),
                                            ScoldColors.Crimson.copy(alpha = 0.22f + idx * 0.08f)
                                        )
                                    )
                                )
                                .border(0.6.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(corner))
                        ) {
                            Row(modifier = Modifier.align(Alignment.TopStart).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (settings.homeShowRankNumbers) {
                                    Text(
                                        "#${idx + 1}",
                                        fontSize = 5.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(ScoldColors.AccentBrush)
                                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
                                    )
                                }
                                if (settings.homeCardShowQuality) {
                                    Text(
                                        if (idx == 0) "4K" else "HD",
                                        fontSize = 5.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color(0xAA0C1018))
                                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
                                    )
                                }
                            }
                            if (settings.homeCardShowRating) {
                                Text(
                                    "★ 8.${8 - idx}",
                                    fontSize = 5.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoldColors.Gold,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0xAA0C1018))
                                        .padding(horizontal = 2.5.dp, vertical = 0.5.dp)
                                )
                            }
                            if (settings.homeCardTitlePosition == "Overlay") {
                                Text(
                                    "Movie ${idx + 1}",
                                    fontSize = 6.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.align(Alignment.BottomStart).padding(4.dp)
                                )
                            }
                        }
                        if (settings.homeCardTitlePosition == "Below") {
                            Text("Movie ${idx + 1}", fontSize = 6.5.sp, fontWeight = FontWeight.SemiBold, color = ScoldColors.TextPrimary, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

// --- 6. Subtitles & Audio ---
@Composable
private fun SubtitlesAudioSectionContent(
    s: ScoldSettings,
    onUpdate: ((ScoldSettings) -> ScoldSettings) -> Unit
) {
    val langs = listOf("English", "Hindi", "Japanese", "Spanish", "French", "Korean", "Tamil", "Telugu")
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsCard("Languages & Tracks") {
            ToggleRow("Automatic subtitles", "Load preferred language subtitle automatically", s.autoSubtitles) { v ->
                onUpdate { it.copy(autoSubtitles = v) }
            }
            Spacer(Modifier.height(8.dp))
            DropdownSettingRow("Preferred Subtitle Language", langs, s.preferredSubtitleLanguage) { l ->
                onUpdate { it.copy(preferredSubtitleLanguage = l) }
            }
            Spacer(Modifier.height(8.dp))
            DropdownSettingRow("Preferred Audio Language", langs, s.preferredAudioLanguage) { l ->
                onUpdate { it.copy(preferredAudioLanguage = l) }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Tip: Audio track & caption switching is also available live inside the video player.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        SettingsCard("Subtitle Appearance & Sync") {
            Text("Subtitle Sync Offset: ${String.format(Locale.US, "%+.1fs", s.subtitleSyncOffsetMs / 1000f)}", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = s.subtitleSyncOffsetMs / 1000f,
                onValueChange = { v -> onUpdate { it.copy(subtitleSyncOffsetMs = (v * 1000f).toLong()) } },
                valueRange = -5f..5f,
                colors = SliderDefaults.colors(
                    thumbColor = ScoldColors.TextPrimary,
                    activeTrackColor = ScoldColors.Crimson,
                    inactiveTrackColor = ScoldColors.SurfaceBright
                )
            )
            Text("Font Size: ${s.subtitleSizeSp.toInt()}sp", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = s.subtitleSizeSp,
                onValueChange = { v -> onUpdate { it.copy(subtitleSizeSp = v) } },
                valueRange = 12f..32f,
                colors = SliderDefaults.colors(
                    thumbColor = ScoldColors.TextPrimary,
                    activeTrackColor = ScoldColors.Crimson,
                    inactiveTrackColor = ScoldColors.SurfaceBright
                )
            )
            ChipSelector("Text Color", listOf("White", "Yellow", "Cyan", "Green"), s.subtitleTextColor) { c ->
                onUpdate { it.copy(subtitleTextColor = c) }
            }
            Spacer(Modifier.height(8.dp))
            Text("Background Opacity: ${(s.subtitleBgOpacity * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = s.subtitleBgOpacity,
                onValueChange = { v -> onUpdate { it.copy(subtitleBgOpacity = v) } },
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = ScoldColors.TextPrimary,
                    activeTrackColor = ScoldColors.Crimson,
                    inactiveTrackColor = ScoldColors.SurfaceBright
                )
            )
            ToggleRow("Edge outline", "Add dark outline around subtitle text", s.subtitleEdgeOutline) { v ->
                onUpdate { it.copy(subtitleEdgeOutline = v) }
            }
        }
    }
}

// --- 7. Privacy ---
@Composable
private fun PrivacySectionContent(
    state: ScoldUiState,
    onUpdateSettings: ((ScoldSettings) -> ScoldSettings) -> Unit,
    onClearSearch: () -> Unit,
    onClearHistory: () -> Unit,
    onClearCache: () -> Unit,
    onClearTemp: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsCard("Privacy Controls") {
            ToggleRow("Strict privacy mode", "Prefer DNS-over-HTTPS and minimize cached headers", state.settings.privacyStrictMode) { v ->
                onUpdateSettings { it.copy(privacyStrictMode = v) }
            }
            ToggleRow("Local crash diagnostics", "Keep extension errors locally for debugging", state.settings.crashDiagnosticsLocal) { v ->
                onUpdateSettings { it.copy(crashDiagnosticsLocal = v) }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Analytics: Scold has NO third-party analytics, trackers, or ads built in.",
                style = MaterialTheme.typography.bodySmall,
                color = ScoldColors.Success
            )
        }

        SettingsCard("Clear Data") {
            ActionButtonRow("Clear Search History", "${state.recentSearches.size} recent searches", onClearSearch)
            ActionButtonRow("Clear Watch History", "${state.continueWatching.size} history entries", onClearHistory)
            ActionButtonRow("Clear Image & Network Cache", formatBytes(state.cacheSizeBytes), onClearCache)
            ActionButtonRow("Clear Temporary Files", "Safe cleanup (keeps extensions)", onClearTemp)
        }
    }
}

// --- 8. Notifications ---
@Composable
private fun NotificationsSectionContent(
    settings: ScoldSettings,
    onUpdateSettings: ((ScoldSettings) -> ScoldSettings) -> Unit,
    onOpenSystemNotifications: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsCard("Notification Preferences") {
            ToggleRow("Enable notifications", "Master switch for Scold alerts", settings.notificationsEnabled) { v ->
                onUpdateSettings { it.copy(notificationsEnabled = v) }
            }
            ToggleRow("New content alerts", "Notify when favorite sources update", settings.notifyNewContent) { v ->
                onUpdateSettings { it.copy(notifyNewContent = v) }
            }
            ToggleRow("Download notifications", "Progress & completion alerts", settings.notifyDownloads) { v ->
                onUpdateSettings { it.copy(notifyDownloads = v) }
            }
            ToggleRow("Playback notifications", "Media control & resume alerts", settings.notifyPlayback) { v ->
                onUpdateSettings { it.copy(notifyPlayback = v) }
            }
            ToggleRow("Update notifications", "Alert when a new Scold APK is released", settings.notifyUpdates) { v ->
                onUpdateSettings { it.copy(notifyUpdates = v) }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onOpenSystemNotifications,
                shape = CircleShape,
                border = BorderStroke(1.dp, ScoldColors.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open Android Notification Settings", color = ScoldColors.TextPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// --- 9. Storage & Performance ---
@Composable
private fun StoragePerformanceSectionContent(
    state: ScoldUiState,
    onUpdateSettings: ((ScoldSettings) -> ScoldSettings) -> Unit,
    onClearCache: () -> Unit,
    onClearTemp: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val s = state.settings
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsCard("Display & Smoothness") {
            ToggleRow(
                "120Hz High Refresh Rate",
                "Requests your display's highest refresh rate (90/120Hz) for ultra-smooth scrolling",
                s.highRefreshRate120Hz
            ) { v -> onUpdateSettings { it.copy(highRefreshRate120Hz = v) } }
            Spacer(Modifier.height(8.dp))
            ChipSelector("Performance Mode", listOf("Battery", "Balanced", "Performance"), when (s.performanceMode) {
                "High 120fps" -> "Performance"
                else -> s.performanceMode
            }) { p ->
                onUpdateSettings {
                    it.copy(
                        performanceMode = p,
                        highRefreshRate120Hz = p != "Battery"
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            ToggleRow("Background activity", "Allow background repo checks and sync", s.backgroundActivityEnabled) { v ->
                onUpdateSettings { it.copy(backgroundActivityEnabled = v) }
            }
        }

        SettingsCard("Storage Usage") {
            val usedBytes = state.cacheSizeBytes + state.downloadStorageBytes
            StorageBar(
                label = "Cache: ${formatBytes(state.cacheSizeBytes)} • Downloads: ${formatBytes(state.downloadStorageBytes)}",
                detail = "Available: ${formatBytes(state.availableStorageBytes)} / ${formatBytes(state.totalStorageBytes)}",
                fraction = if (state.totalStorageBytes > 0L) {
                    (usedBytes.toFloat() / state.totalStorageBytes.toFloat()).coerceIn(0f, 1f)
                } else 0f
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onClearCache,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.TextPrimary, contentColor = ScoldColors.Background),
                    modifier = Modifier.weight(1f)
                ) { Text("Clear Cache", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                OutlinedButton(
                    onClick = onClearTemp,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, ScoldColors.Border),
                    modifier = Modifier.weight(1f)
                ) { Text("Clean Temp", color = ScoldColors.TextPrimary, fontSize = 12.sp) }
            }
            HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
            ToggleRow(
                "Auto-clear cache when limit reached",
                "Automatically trims oldest cached files once cache reaches your limit",
                s.autoClearCacheEnabled
            ) { v -> onUpdateSettings { it.copy(autoClearCacheEnabled = v) } }
            if (s.autoClearCacheEnabled) {
                Spacer(Modifier.height(6.dp))
                val limitOptions = listOf(
                    "100 MB" to 100,
                    "250 MB" to 250,
                    "500 MB" to 500,
                    "1 GB" to 1024,
                    "2 GB" to 2048
                )
                val activeLimitLabel = limitOptions.firstOrNull { it.second == s.cacheLimitMb }?.first ?: "${s.cacheLimitMb} MB"
                ChipSelector(
                    "Cache Size Limit",
                    limitOptions.map { it.first },
                    activeLimitLabel
                ) { label ->
                    val mb = limitOptions.firstOrNull { it.first == label }?.second ?: 250
                    onUpdateSettings { it.copy(cacheLimitMb = mb) }
                }
            }
        }

        SettingsCard("Battery Optimization") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = ScoldColors.Success, modifier = Modifier.size(22.dp))
                Text(
                    "Exempting Scold from aggressive battery optimization prevents interrupted offline downloads.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onOpenBatterySettings,
                shape = CircleShape,
                border = BorderStroke(1.dp, ScoldColors.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open Battery Optimization Settings", color = ScoldColors.TextPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// --- 10. Extensions & Repositories ---
@Composable
private fun ExtensionsSectionContent(
    state: ScoldUiState,
    onUpdateSettings: ((ScoldSettings) -> ScoldSettings) -> Unit,
    onReloadAllPlugins: () -> Unit,
    onOpenRepos: () -> Unit
) {
    val s = state.settings
    var dirUrl by remember(s.repoDirectoryUrl) { mutableStateOf(s.repoDirectoryUrl) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SettingsCard("Manage Sources & Repositories") {
            AboutIconRow(
                icon = Icons.Rounded.Extension,
                title = "Manage Sources & Repositories",
                subtitle = "${state.repos.size} repo(s) • ${state.installedPlugins.size} plugin(s) • ${state.activeProviders.size} active",
                onClick = onOpenRepos
            )
            HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 2.dp))
            AboutIconRow(
                icon = Icons.Rounded.Refresh,
                title = "Reload All Installed Plugins",
                subtitle = "Re-initialize all enabled .cs3 sources now",
                onClick = onReloadAllPlugins
            )
        }

        SettingsCard("Extension Settings") {
            ToggleRow("Auto-load extensions on launch", "Load enabled .cs3 plugins on startup", s.autoLoadPluginsOnStart) { v ->
                onUpdateSettings { it.copy(autoLoadPluginsOnStart = v) }
            }
            ToggleRow("Auto-check repo updates", "Refresh repositories quietly on launch", s.autoCheckRepoUpdates) { v ->
                onUpdateSettings { it.copy(autoCheckRepoUpdates = v) }
            }
            ToggleRow(
                "Auto-update sources",
                "Automatically download and load newer .cs3 source updates on launch",
                s.streamingPrefs.autoUpdateSources
            ) { v ->
                onUpdateSettings { it.copy(streamingPrefs = it.streamingPrefs.copy(autoUpdateSources = v)) }
            }
            ToggleRow("jsDelivr mirror fallback", "Fallback when raw.githubusercontent.com fails", s.useMirrorFallback) { v ->
                onUpdateSettings { it.copy(useMirrorFallback = v) }
            }
            Spacer(Modifier.height(8.dp))
            Text("Repository Directory URL", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = dirUrl,
                onValueChange = { dirUrl = it },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ScoldColors.Crimson,
                    unfocusedBorderColor = ScoldColors.Border,
                    focusedTextColor = ScoldColors.TextPrimary,
                    unfocusedTextColor = ScoldColors.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onUpdateSettings { it.copy(repoDirectoryUrl = dirUrl.trim()) } },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.TextPrimary, contentColor = ScoldColors.Background)
                ) { Text("Save URL", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                OutlinedButton(
                    onClick = {
                        dirUrl = ScoldSettings.DEFAULT_REPO_DIRECTORY_URL
                        onUpdateSettings { it.copy(repoDirectoryUrl = ScoldSettings.DEFAULT_REPO_DIRECTORY_URL) }
                    },
                    shape = CircleShape,
                    border = BorderStroke(1.dp, ScoldColors.Border)
                ) { Text("Default", color = ScoldColors.TextPrimary, fontSize = 12.sp) }
                OutlinedButton(
                    onClick = onReloadAllPlugins,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, ScoldColors.Border)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reload", tint = ScoldColors.TextPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }

        // TMDB Connection card inside Extensions (Image 7)
        SettingsCard("TMDB Connection") {
            val ctx = androidx.compose.ui.platform.LocalContext.current
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            val isTmdbConnected = s.tmdbSessionId.isNotBlank()
            Text(
                "Connect directly to TMDB in your browser to sync your account and unlock rich posters, logos, and home catalog. Optional API key below.",
                fontSize = 11.5.sp,
                color = ScoldColors.TextSecondary,
                lineHeight = 16.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (s.tmdbApiKey.isNotBlank()) {
                            scope.launch {
                                val res = com.scold.app.ScoldApp.instance.metadataEnricher
                                    .createTmdbRequestToken(s.tmdbApiKey)
                                res.onSuccess { token ->
                                    val authUrl = "https://www.themoviedb.org/authenticate/$token?redirect_to=scold://tmdb-auth"
                                    runCatching {
                                        ctx.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse(authUrl)
                                            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                }.onFailure {
                                    runCatching {
                                        ctx.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse("https://www.themoviedb.org/login")
                                            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                }
                            }
                        } else {
                            runCatching {
                                ctx.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse("https://www.themoviedb.org/login")
                                    ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF01B4E4),
                        contentColor = Color(0xFF0D253F)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isTmdbConnected) {
                            "Connected${s.tmdbAccountName.takeIf { it.isNotBlank() }?.let { " (@$it)" }.orEmpty()}"
                        } else {
                            "Connect via Browser"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isTmdbConnected) {
                    OutlinedButton(
                        onClick = {
                            onUpdateSettings { it.copy(tmdbSessionId = "", tmdbAccountName = "") }
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ScoldColors.Border)
                    ) {
                        Text("Disconnect", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = ScoldColors.TextPrimary)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Optional: TMDB v3 API Key / v4 Read Access Token",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ScoldColors.TextSecondary
            )
            Spacer(Modifier.height(5.dp))
            OutlinedTextField(
                value = s.tmdbApiKey,
                onValueChange = { key -> onUpdateSettings { it.copy(tmdbApiKey = key.trim()) } },
                placeholder = { Text("Paste TMDB v3 key or v4 token (optional)", fontSize = 12.sp, color = ScoldColors.TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ScoldColors.SurfaceElevated,
                    unfocusedContainerColor = ScoldColors.Surface,
                    focusedBorderColor = Color(0xFF01B4E4),
                    unfocusedBorderColor = ScoldColors.GlassBorder,
                    focusedTextColor = ScoldColors.TextPrimary,
                    unfocusedTextColor = ScoldColors.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// --- 11. About ---
@Composable
private fun AboutSectionContent(
    state: ScoldUiState,
    onUpdateSettings: ((ScoldSettings) -> ScoldSettings) -> Unit,
    onShowErrorLogs: () -> Unit,
    onCheckUpdates: () -> Unit,
    onStartUpdateDownload: () -> Unit,
    onCancelUpdateDownload: () -> Unit,
    onInstallUpdate: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onShowLicenses: () -> Unit,
    onShowTerms: () -> Unit,
    onShowPrivacyPolicy: () -> Unit,
    onShowAbout: () -> Unit,
    onResetSettings: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        val context = LocalContext.current
        val upd = state.appUpdate
        val info = upd.availableUpdate
        val isChecking = upd.status == com.scold.app.data.model.AppUpdateStatus.CHECKING
        val isDownloading = upd.status == com.scold.app.data.model.AppUpdateStatus.DOWNLOADING
        val isReady = upd.status == com.scold.app.data.model.AppUpdateStatus.READY_TO_INSTALL
        val needsPerm = upd.status == com.scold.app.data.model.AppUpdateStatus.NEEDS_INSTALL_PERMISSION
        var showWhatsNewDialog by remember { mutableStateOf(false) }

        if (showWhatsNewDialog) {
            val whatsNewTitle = if (info != null) {
                "What's New in v${info.versionName}"
            } else {
                "What's New in v${BuildConfig.VERSION_NAME}"
            }
            val whatsNewBody = if (info != null) {
                info.fullNotes.ifBlank { info.summaryNote.ifBlank { "Performance improvements and bug fixes." } }
            } else {
                BuildConfig.RELEASE_NOTES
                    .lines()
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .joinToString("\n") { line ->
                        when {
                            line.startsWith("- ") -> "• " + line.removePrefix("- ")
                            line.startsWith("* ") -> "• " + line.removePrefix("* ")
                            else -> line
                        }
                    }
                    .ifBlank { "Installed version v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})." }
            }
            AlertDialog(
                onDismissRequest = { showWhatsNewDialog = false },
                containerColor = ScoldColors.SurfaceElevated,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(whatsNewTitle, color = ScoldColors.TextPrimary, fontWeight = FontWeight.Bold)
                },
                text = {
                    Text(
                        text = whatsNewBody,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = ScoldColors.TextSecondary,
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showWhatsNewDialog = false },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoldColors.TextPrimary,
                            contentColor = ScoldColors.Background
                        )
                    ) { Text("Close", fontWeight = FontWeight.Bold) }
                }
            )
        }

        // --- IN-APP UPDATE CARD ---
        SettingsCard("App Update") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = when {
                            isChecking -> "Checking for updates…"
                            info != null && isDownloading -> "Downloading v${info.versionName}…"
                            info != null && isReady -> "v${info.versionName} Ready to Install"
                            info != null && needsPerm -> "Permission Needed for v${info.versionName}"
                            info != null -> "Update Available: v${info.versionName}"
                            upd.status == com.scold.app.data.model.AppUpdateStatus.UP_TO_DATE -> "You're up to date"
                            upd.status == com.scold.app.data.model.AppUpdateStatus.ERROR -> "Update check failed"
                            else -> "Current: v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})"
                        },
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (info != null) ScoldColors.CrimsonBright else ScoldColors.TextPrimary
                    )
                    Text(
                        text = when {
                            info != null -> buildString {
                                append("v${BuildConfig.VERSION_NAME} → v${info.versionName}")
                                val sz = com.scold.app.data.update.AppUpdateManager.formatFileSize(info.apkSizeBytes)
                                if (sz.isNotBlank()) append("  ·  $sz")
                                if (!info.publishedAt.isNullOrBlank()) append("  ·  ${info.publishedAt}")
                            }
                            !upd.errorMessage.isNullOrBlank() -> upd.errorMessage
                            else -> "Checks GitHub Releases automatically for signed APK updates"
                        },
                        fontSize = 11.5.sp,
                        color = if (!upd.errorMessage.isNullOrBlank() && info == null) ScoldColors.Danger else ScoldColors.TextSecondary
                    )
                }
            }

            if (info != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ScoldColors.GlassFill,
                    border = BorderStroke(0.75.dp, ScoldColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "What's New",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ScoldColors.TextPrimary
                        )
                        Text(
                            text = info.summaryNote.ifBlank { "Performance improvements and bug fixes." },
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = ScoldColors.TextSecondary
                        )
                    }
                }
            }

            if (isDownloading) {
                Spacer(Modifier.height(10.dp))
                val pct = (upd.downloadProgress * 100f).toInt().coerceIn(0, 100)
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { upd.downloadProgress.coerceIn(0f, 1f) },
                    color = ScoldColors.CrimsonBright,
                    trackColor = ScoldColors.Border,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${com.scold.app.data.update.AppUpdateManager.formatFileSize(upd.downloadedBytes).ifBlank { "0 KB" }} / ${com.scold.app.data.update.AppUpdateManager.formatFileSize(upd.totalBytes)}  ($pct%)",
                    fontSize = 11.sp,
                    color = ScoldColors.TextSecondary
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when {
                    isDownloading -> {
                        OutlinedButton(
                            onClick = onCancelUpdateDownload,
                            shape = CircleShape,
                            border = BorderStroke(0.9.dp, ScoldColors.Border),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Text("Cancel Download", color = ScoldColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                    isReady || needsPerm -> {
                        Button(
                            onClick = onInstallUpdate,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.TextPrimary, contentColor = ScoldColors.Background),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Text("Install v${info?.versionName.orEmpty()}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onOpenUpdateDialog,
                            shape = CircleShape,
                            border = BorderStroke(0.9.dp, ScoldColors.Border),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Text("Details", color = ScoldColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                    info != null -> {
                        Button(
                            onClick = onStartUpdateDownload,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.TextPrimary, contentColor = ScoldColors.Background),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Update Now", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onCheckUpdates,
                            enabled = !isChecking,
                            shape = CircleShape,
                            border = BorderStroke(0.9.dp, ScoldColors.Border),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = ScoldColors.TextPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                    else -> {
                        Button(
                            onClick = onCheckUpdates,
                            enabled = !isChecking,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.TextPrimary, contentColor = ScoldColors.Background),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isChecking) "Checking…" else "Check for Updates", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showWhatsNewDialog = true },
                shape = CircleShape,
                border = BorderStroke(0.9.dp, ScoldColors.Border),
                modifier = Modifier.fillMaxWidth().height(40.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ScoldColors.CrimsonBright, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (info != null) "What's New in v${info.versionName}" else "What's New in v${BuildConfig.VERSION_NAME}",
                    color = ScoldColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }

            HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
            ToggleRow("Auto-check on Startup", "Automatically detect new APK releases", state.settings.autoCheckAppUpdates) { v ->
                onUpdateSettings { it.copy(autoCheckAppUpdates = v) }
            }
            ToggleRow("Update Notifications", "Send alert with details & What's New note", state.settings.notifyUpdates) { v ->
                onUpdateSettings { it.copy(notifyUpdates = v) }
            }
        }

        // --- ULTRA-PREMIUM ABOUT SCOLD HERO CARD ---
        com.scold.app.ui.components.LiquidGlassPanel(
            elevated = true,
            shape = RoundedCornerShape(28.dp),
            cornerRadiusForSheen = 28.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (ScoldColors.gradientsEnabled) Brush.verticalGradient(
                            listOf(
                                ScoldColors.Crimson.copy(alpha = if (ScoldColors.isLightMode) 0.10f else 0.18f),
                                Color.Transparent,
                                ScoldColors.AccentEnd.copy(alpha = if (ScoldColors.isLightMode) 0.08f else 0.14f)
                            )
                        ) else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .padding(22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Elevated Glass Brand Emblem
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(ScoldColors.AccentBrush)
                            .border(
                                1.2.dp,
                                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.18f))),
                                RoundedCornerShape(22.dp)
                            )
                            .adaptiveGlassSheen(cornerRadius = 22.dp, topAlpha = 0.34f, isLight = false),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "S",
                            color = Color.White,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Text(
                        text = "SCOLD",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.4.sp,
                        color = ScoldColors.TextPrimary
                    )

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = if (ScoldColors.isLightMode) 0.55f else 0.10f),
                        border = BorderStroke(0.75.dp, ScoldColors.Border)
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}  ·  Build ${BuildConfig.VERSION_CODE}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ScoldColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = "Next-generation Liquid Glass streaming player built for CloudStream 3 repositories & .cs3 extensions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ScoldColors.TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(Modifier.height(2.dp))

                    // 4-Tile Live Stats Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AboutStatTile("Sources", "${state.activeProviders.size}", Modifier.weight(1f))
                        AboutStatTile("Plugins", "${state.installedPlugins.size}", Modifier.weight(1f))
                        AboutStatTile("Android", "API ${Build.VERSION.SDK_INT}", Modifier.weight(1f))
                        AboutStatTile("Theme", state.settings.uiSurfaceStyle.substringBefore(" "), Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(4.dp))

                    // Primary Actions Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onCheckUpdates,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.TextPrimary, contentColor = ScoldColors.Background),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Updates", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/riyazsk7/Scold"))
                                    )
                                }
                            },
                            shape = CircleShape,
                            border = BorderStroke(0.9.dp, ScoldColors.Border),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = ScoldColors.TextPrimary, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("GitHub", color = ScoldColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }

                    OutlinedButton(
                        onClick = onShowErrorLogs,
                        shape = CircleShape,
                        border = BorderStroke(0.8.dp, ScoldColors.Border),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = ScoldColors.TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Diagnostics & Error Logs", color = ScoldColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                }
            }
        }

        SettingsCard("Legal & Credits") {
            AboutIconRow(Icons.Rounded.Description, "Open-Source Licenses", "Compose, Media3, OkHttp, Coil, CloudStream", onShowLicenses)
            HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 2.dp))
            AboutIconRow(Icons.Rounded.Gavel, "Terms & Conditions", "Usage & third-party extension policy", onShowTerms)
            HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 2.dp))
            AboutIconRow(Icons.Rounded.Policy, "Privacy Policy", "Zero analytics & local-first storage", onShowPrivacyPolicy)
            HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 2.dp))
            AboutIconRow(Icons.Rounded.Extension, "About Scold Engine", "Version, build info & CloudStream bridge", onShowAbout)
        }

        OutlinedButton(
            onClick = onResetSettings,
            shape = CircleShape,
            border = BorderStroke(1.dp, ScoldColors.Danger.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = ScoldColors.Danger, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Reset Settings to Default", color = ScoldColors.Danger, fontWeight = FontWeight.Bold)
        }

        Text(
            text = "Crafted for speed, privacy & cinema-grade glass · github.com/riyazsk7/Scold",
            fontSize = 10.5.sp,
            color = ScoldColors.TextMuted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
        )
    }
}

@Composable
private fun AboutStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (ScoldColors.isLightMode) Color(0x140E121B) else Color.White.copy(alpha = 0.07f))
            .border(0.6.dp, ScoldColors.Border, RoundedCornerShape(14.dp))
            .padding(vertical = 9.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = ScoldColors.TextPrimary, maxLines = 1)
        Text(label, fontSize = 9.5.sp, fontWeight = FontWeight.Medium, color = ScoldColors.TextMuted, maxLines = 1)
    }
}

@Composable
private fun AboutIconRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (ScoldColors.isLightMode) Color(0xFF261D17) else Color.White.copy(alpha = 0.10f))
                .border(0.6.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = ScoldColors.TextSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

// --- Shared Account & Sync Card ---
@Composable
private fun AccountSyncCard(
    state: ScoldUiState,
    onShowAuth: () -> Unit,
    onOpenCloudSetup: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onToggleAutoSync: (Boolean) -> Unit
) {
    val dateFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
    val cloudConfigured = state.settings.cloudSyncConfig.isConfigured

    SettingsCard("Account & Cloud Sync") {
        val account = state.activeAccount
        if (account != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (ScoldColors.isLightMode) Color(0xFF261D17) else Color.White.copy(alpha = 0.11f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            account.displayName.ifBlank { account.email },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = CircleShape,
                            color = ScoldColors.Success.copy(alpha = 0.16f),
                            border = BorderStroke(0.6.dp, ScoldColors.Success.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "Firebase Cloud",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScoldColors.Success,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(account.email, style = MaterialTheme.typography.bodySmall)
                    val syncSummary = "${state.myList.size} saved · ${state.continueWatching.size} history · ${state.repos.size} repos"
                    Text(
                        text = if (account.lastSyncedAt > 0L) "$syncSummary · ${dateFmt.format(Date(account.lastSyncedAt))}"
                        else syncSummary,
                        fontSize = 10.5.sp,
                        color = ScoldColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onSyncNow,
                    enabled = !state.isSyncing,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.TextPrimary, contentColor = ScoldColors.Background),
                    modifier = Modifier.weight(1f)
                ) {
                    if (state.isSyncing) {
                        CircularProgressIndicator(color = ScoldColors.Background, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Sync Now", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenCloudSetup,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, ScoldColors.Border)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Cloud Config", tint = ScoldColors.TextPrimary, modifier = Modifier.size(15.dp))
                }
                OutlinedButton(
                    onClick = onSignOut,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, ScoldColors.Border)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = ScoldColors.TextPrimary, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Sign Out", color = ScoldColors.TextPrimary, fontSize = 12.sp, maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        ToggleRow("Auto-sync changes", "Sync list, history, repos, sources & settings automatically", state.settings.autoSyncOnChange, onToggleAutoSync)

        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onExport,
                shape = CircleShape,
                border = BorderStroke(1.dp, ScoldColors.Border),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.FileDownload, contentDescription = null, tint = ScoldColors.TextPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Export File", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ScoldColors.TextPrimary, maxLines = 1)
            }
            OutlinedButton(
                onClick = onImport,
                shape = CircleShape,
                border = BorderStroke(1.dp, ScoldColors.Border),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = ScoldColors.TextPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Import File", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ScoldColors.TextPrimary, maxLines = 1)
            }
        }
    }
}

// --- Reusable Setting UI Building Blocks ---
@Composable
private fun StorageBar(label: String, detail: String, fraction: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(ScoldColors.SurfaceBright)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(ScoldColors.AccentBrush)
            )
        }
        Text(detail, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ActionButtonRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ScoldColors.TextMuted, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun DropdownSettingRow(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { expanded = true }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp), modifier = Modifier.weight(1f))
        Box {
            Surface(
                shape = CircleShape,
                color = ScoldColors.SurfaceElevated,
                border = BorderStroke(0.7.dp, ScoldColors.Border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(selected, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ScoldColors.TextPrimary)
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = ScoldColors.TextSecondary, modifier = Modifier.size(16.dp))
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = ScoldColors.SurfaceElevated
            ) {
                options.forEach { opt ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                opt,
                                color = if (opt == selected) ScoldColors.CrimsonBright else ScoldColors.TextPrimary,
                                fontWeight = if (opt == selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelect(opt)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmailAuthDialog(
    isBusy: Boolean,
    errorMessage: String?,
    cloudConfigured: Boolean,
    onOpenCloudSetup: () -> Unit,
    onClearError: () -> Unit,
    onDismiss: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit
) {
    var isCreateMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ScoldColors.Crimson,
        unfocusedBorderColor = ScoldColors.Border,
        focusedContainerColor = ScoldColors.Surface,
        unfocusedContainerColor = ScoldColors.Surface,
        focusedTextColor = ScoldColors.TextPrimary,
        unfocusedTextColor = ScoldColors.TextPrimary,
        focusedLabelColor = ScoldColors.CrimsonBright,
        unfocusedLabelColor = ScoldColors.TextSecondary,
        cursorColor = ScoldColors.Crimson
    )

    val trimmedEmail = email.trim()
    val validEmail = trimmedEmail.contains("@") && trimmedEmail.contains(".")
    val canSubmit = !isBusy && cloudConfigured && validEmail && password.length >= 6

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        containerColor = ScoldColors.SurfaceElevated,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isCreateMode) "Create Cloud Account" else "Sign in to Scold Cloud",
                    color = ScoldColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                // Prominent Sign In / Create Account segmented switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(ScoldColors.Surface)
                        .border(0.7.dp, ScoldColors.Border, CircleShape)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(false to "Sign In", true to "Create Account").forEach { (mode, label) ->
                        val selected = isCreateMode == mode
                        Surface(
                            shape = CircleShape,
                            color = if (selected) ScoldColors.TextPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable(enabled = !isBusy) {
                                    isCreateMode = mode
                                    onClearError()
                                }
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (selected) ScoldColors.Background else ScoldColors.TextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (cloudConfigured) ScoldColors.Surface else ScoldColors.Warning.copy(alpha = 0.14f),
                    border = BorderStroke(
                        0.65.dp,
                        if (cloudConfigured) ScoldColors.Border else ScoldColors.Warning.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (cloudConfigured) {
                                "Your email account stores watchlist, history, repos, and settings in Firebase Cloud (not local)."
                            } else {
                                "Firebase Cloud Sync is not configured yet. Add your Firebase Project ID & Web API Key so email accounts sync to the cloud."
                            },
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = if (cloudConfigured) ScoldColors.TextSecondary else ScoldColors.Warning
                        )
                        if (!cloudConfigured) {
                            OutlinedButton(
                                onClick = onOpenCloudSetup,
                                shape = CircleShape,
                                border = BorderStroke(0.8.dp, ScoldColors.Warning.copy(alpha = 0.6f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, tint = ScoldColors.Warning, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Configure Firebase", color = ScoldColors.Warning, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ScoldColors.Danger.copy(alpha = 0.14f),
                        border = BorderStroke(0.7.dp, ScoldColors.Danger.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            fontSize = 12.sp,
                            color = ScoldColors.Danger,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                        )
                    }
                }

                if (isCreateMode) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Display Name (optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        if (errorMessage != null) onClearError()
                    },
                    label = { Text("Email Address") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        if (errorMessage != null) onClearError()
                    },
                    label = { Text("Password (min 6 characters)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = ScoldColors.TextSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (password.isNotEmpty() && password.length < 6) {
                    Text(
                        text = "Password must be at least 6 characters.",
                        fontSize = 11.sp,
                        color = ScoldColors.Warning
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = canSubmit,
                onClick = {
                    if (isCreateMode) onSignUp(trimmedEmail, password, name.trim())
                    else onSignIn(trimmedEmail, password)
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.TextPrimary, contentColor = ScoldColors.Background)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = ScoldColors.Background,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    if (isCreateMode) "Create Account" else "Sign In",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(enabled = !isBusy, onClick = onDismiss) {
                Text("Cancel", color = ScoldColors.TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipSelector(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Text(label, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
    Spacer(Modifier.height(4.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { opt ->
            val isSelected = opt == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(opt) },
                label = { Text(opt, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ScoldColors.TextPrimary,
                    selectedLabelColor = ScoldColors.Background,
                    containerColor = ScoldColors.SurfaceElevated,
                    labelColor = ScoldColors.TextSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = ScoldColors.Border,
                    selectedBorderColor = ScoldColors.TextPrimary
                )
            )
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    val target = LocalTargetSettingsCard.current
    val isMatch = target.token > 0 && target.cardTitle.equals(title, ignoreCase = true)
    val requester = remember { BringIntoViewRequester() }
    var highlighted by remember(target.token, title) { mutableStateOf(false) }

    LaunchedEffect(target.token, isMatch) {
        if (isMatch) {
            highlighted = true
            delay(140L)
            runCatching { requester.bringIntoView() }
            delay(2100L)
            highlighted = false
        }
    }

    val cardShape = RoundedCornerShape(com.scold.app.ui.theme.ScoldDimens.CardRadius)
    com.scold.app.ui.components.LiquidGlassPanel(
        shape = cardShape,
        cornerRadiusForSheen = com.scold.app.ui.theme.ScoldDimens.CardRadius,
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requester)
            .let { m ->
                if (highlighted) m.border(1.8.dp, ScoldColors.CrimsonBright.copy(alpha = 0.85f), cardShape)
                else m
            }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title.uppercase(),
                style = com.scold.app.ui.theme.ScoldType.Telemetry.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                color = ScoldColors.CrimsonBright
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = com.scold.app.ui.theme.ScoldType.CardTitle.copy(fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold), color = ScoldColors.TextPrimary)
            Spacer(Modifier.height(1.dp))
            Text(subtitle, style = com.scold.app.ui.theme.ScoldType.BodySmall.copy(fontSize = 12.sp), color = ScoldColors.TextSecondary)
        }
        com.scold.app.ui.components.ScoldLiquidToggle(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
