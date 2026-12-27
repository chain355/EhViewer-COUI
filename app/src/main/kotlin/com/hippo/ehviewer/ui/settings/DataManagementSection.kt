package com.hippo.ehviewer.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ehviewer.core.files.toOkioPath
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.component.UiIcon
import com.ehviewer.core.util.logcat
import com.ehviewer.core.util.withIOContext
import com.hippo.ehviewer.BuildConfig
import com.hippo.ehviewer.EhDB
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.asMutableState
import com.hippo.ehviewer.client.EhEngine
import com.hippo.ehviewer.client.data.FavListUrlBuilder
import com.hippo.ehviewer.collectAsState
import com.hippo.ehviewer.ui.tools.DialogState
import com.hippo.ehviewer.ui.tools.awaitConfirmationOrCancel
import com.hippo.ehviewer.util.AppLog
import com.hippo.ehviewer.util.ReadableTime
import com.hippo.ehviewer.util.StorageCleaner
import com.hippo.ehviewer.util.StorageStats
import com.hippo.ehviewer.util.StorageUsageManager
import com.hippo.ehviewer.util.displayPath
import com.itos.coui.icon.Icon as CouiIcon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item as CouiItem
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.theme.CouiTheme as NativeCouiTheme
import io.github.suqi8.coui.kmp.basic.Text
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import moe.tarsin.coroutines.runSuspendCatching

private val ThumbCacheColor = Color(0xFF4056FF)
private val ImageCacheColor = Color(0xFF0B86FF)
private val TempFilesColor = Color(0xFFA15AF0)
private val DatabaseColor = Color(0xFFFF8A34)

private suspend fun exportDatabase(context: Context, uri: Uri) {
    context.grantUriPermission(BuildConfig.APPLICATION_ID, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
    EhDB.exportDB(uri.toOkioPath())
}

private suspend fun importDatabase(context: Context, uri: Uri) {
    context.grantUriPermission(BuildConfig.APPLICATION_ID, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
    EhDB.importDB(uri.toOkioPath())
}

@Composable
context(dialogState: DialogState)
fun DataManagementSection() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()

    var stats by remember { mutableStateOf(StorageStats()) }
    var loaded by remember { mutableStateOf(false) }
    var clearAllBusy by remember { mutableStateOf(false) }
    var thumbBusy by remember { mutableStateOf(false) }
    var imageBusy by remember { mutableStateOf(false) }
    var tempBusy by remember { mutableStateOf(false) }
    var databaseBusy by remember { mutableStateOf(false) }
    var exportBusy by remember { mutableStateOf(false) }
    var importBusy by remember { mutableStateOf(false) }
    var backupBusy by remember { mutableStateOf(false) }
    var deepCleanBusy by remember { mutableStateOf(false) }
    var logBusy by remember { mutableStateOf(false) }

    val clearAllLock = remember { AtomicBoolean(false) }
    val thumbLock = remember { AtomicBoolean(false) }
    val imageLock = remember { AtomicBoolean(false) }
    val tempLock = remember { AtomicBoolean(false) }
    val databaseLock = remember { AtomicBoolean(false) }
    val exportLock = remember { AtomicBoolean(false) }
    val importLock = remember { AtomicBoolean(false) }
    val backupLock = remember { AtomicBoolean(false) }
    val deepCleanLock = remember { AtomicBoolean(false) }
    val logLock = remember { AtomicBoolean(false) }

    fun toast(@StringRes messageRes: Int, vararg formatArgs: Any?) {
        val text = appContext.getString(messageRes, *formatArgs)
        Toast.makeText(appContext, text, Toast.LENGTH_SHORT).show()
    }

    suspend fun reloadStats() {
        runSuspendCatching { StorageUsageManager.load(appContext) }
            .onSuccess {
                stats = it
                loaded = true
            }.onFailure {
                logcat("Data", it)
                loaded = true
            }
    }

    LaunchedEffect(Unit) { reloadStats() }

    suspend fun confirmOrCancel(@StringRes confirmText: Int, @StringRes title: Int, message: Int): Boolean =
        with(dialogState) {
            runSuspendCatching {
                awaitConfirmationOrCancel(
                    confirmText = confirmText,
                    title = title,
                ) { Text(text = appContext.getString(message)) }
            }.isSuccess
        }

    fun launchExclusive(lock: AtomicBoolean, block: suspend () -> Unit) {
        if (!lock.compareAndSet(false, true)) return
        scope.launch {
            try {
                block()
            } finally {
                lock.set(false)
            }
        }
    }

    fun triggerClearAll() {
        if (!loaded) return
        if (stats.totalBytes == 0L) {
            toast(R.string.settings_data_clear_all_empty)
            return
        }
        launchExclusive(clearAllLock) {
            val confirmed = confirmOrCancel(
                confirmText = R.string.settings_data_confirm_clear_action,
                title = R.string.settings_data_clear_all,
                message = R.string.settings_data_clear_all_confirm,
            )
            if (!confirmed) return@launchExclusive
            clearAllBusy = true
            try {
                val ok = runSuspendCatching { StorageCleaner.clearAllCaches() }.getOrDefault(false)
                toast(if (ok) R.string.settings_data_clear_all_done else R.string.settings_data_clear_failed)
                reloadStats()
            } finally {
                clearAllBusy = false
            }
        }
    }

    fun triggerClearThumb() {
        launchExclusive(thumbLock) {
            if (stats.thumbBytes == 0L) {
                toast(R.string.settings_data_thumb_empty)
                return@launchExclusive
            }
            thumbBusy = true
            try {
                val ok = runSuspendCatching { StorageCleaner.clearThumbCache() }.getOrDefault(false)
                toast(if (ok) R.string.settings_data_thumb_done else R.string.settings_data_clear_failed)
                reloadStats()
            } finally {
                thumbBusy = false
            }
        }
    }

    fun triggerClearImage() {
        launchExclusive(imageLock) {
            if (stats.imageBytes == 0L) {
                toast(R.string.settings_data_image_empty)
                return@launchExclusive
            }
            imageBusy = true
            try {
                val ok = runSuspendCatching { StorageCleaner.clearImageCache() }.getOrDefault(false)
                toast(if (ok) R.string.settings_data_image_done else R.string.settings_data_clear_failed)
                reloadStats()
            } finally {
                imageBusy = false
            }
        }
    }

    fun triggerClearTemp() {
        launchExclusive(tempLock) {
            if (stats.tempBytes == 0L) {
                toast(R.string.settings_data_temp_empty)
                return@launchExclusive
            }
            tempBusy = true
            try {
                val ok = runSuspendCatching { StorageCleaner.clearTempFiles() }.getOrDefault(false)
                toast(if (ok) R.string.settings_data_temp_done else R.string.settings_data_clear_failed)
                reloadStats()
            } finally {
                tempBusy = false
            }
        }
    }

    fun triggerOptimizeDatabase() {
        launchExclusive(databaseLock) {
            val confirmed = confirmOrCancel(
                confirmText = R.string.settings_data_action_optimize,
                title = R.string.settings_data_database,
                message = R.string.settings_data_database_confirm,
            )
            if (!confirmed) return@launchExclusive
            databaseBusy = true
            try {
                val ok = runSuspendCatching { StorageCleaner.vacuumDatabases() }.getOrDefault(false)
                toast(if (ok) R.string.settings_data_database_done else R.string.settings_data_database_failed)
                reloadStats()
            } finally {
                databaseBusy = false
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        if (uri == null) {
            exportBusy = false
            exportLock.set(false)
        } else {
            scope.launch {
                try {
                    runSuspendCatching {
                        withIOContext { exportDatabase(context, uri) }
                    }.onSuccess {
                        toast(R.string.settings_advanced_export_data_to, uri.displayPath)
                    }.onFailure {
                        logcat("Data", it)
                        toast(R.string.settings_advanced_export_data_failed)
                    }
                    reloadStats()
                } finally {
                    exportBusy = false
                    exportLock.set(false)
                }
            }
        }
    }

    fun triggerExport() {
        if (!exportLock.compareAndSet(false, true)) return
        exportBusy = true
        try {
            exportLauncher.launch(ReadableTime.getFilenamableTime() + ".db")
        } catch (t: Throwable) {
            logcat("Data", t)
            exportBusy = false
            exportLock.set(false)
            toast(R.string.settings_advanced_export_data_failed)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri == null) {
            importBusy = false
            importLock.set(false)
        } else {
            scope.launch {
                try {
                    runSuspendCatching {
                        withIOContext { importDatabase(context, uri) }
                    }.onSuccess {
                        toast(R.string.settings_advanced_import_data_successfully)
                    }.onFailure {
                        logcat("Data", it)
                        toast(R.string.cant_read_the_file)
                    }
                    reloadStats()
                } finally {
                    importBusy = false
                    importLock.set(false)
                }
            }
        }
    }

    fun triggerImport() {
        if (!importLock.compareAndSet(false, true)) return
        scope.launch {
            val confirmed = confirmOrCancel(
                confirmText = R.string.settings_data_action_import,
                title = R.string.settings_advanced_import_data,
                message = R.string.settings_data_import_confirm,
            )
            if (!confirmed) {
                importLock.set(false)
                return@launch
            }
            importBusy = true
            try {
                importLauncher.launch("application/octet-stream")
            } catch (t: Throwable) {
                logcat("Data", t)
                importBusy = false
                importLock.set(false)
                toast(R.string.cant_read_the_file)
            }
        }
    }

    fun triggerBackup() {
        if (!backupLock.compareAndSet(false, true)) return
        backupBusy = true
        scope.launch {
            try {
                runSuspendCatching {
                    val favListUrlBuilder = FavListUrlBuilder()
                    var favTotal = 0
                    var favIndex = 0

                    // 返回是否真的写入过条目：空列表不能当成备份成功
                    tailrec suspend fun doBackup(): Boolean {
                        val result = EhEngine.getFavorites(favListUrlBuilder.build())
                        if (result.galleryInfoList.isEmpty()) return false
                        if (favTotal == 0) favTotal = result.countArray.sum()
                        favIndex += result.galleryInfoList.size
                        val status = "($favIndex/$favTotal)"
                        EhDB.putLocalFavorites(result.galleryInfoList)
                        toast(R.string.settings_advanced_backup_favorite_start, status)
                        if (result.next == null) return true
                        delay(Settings.downloadDelay.value.toLong())
                        favListUrlBuilder.setIndex(result.next, true)
                        return doBackup()
                    }
                    doBackup()
                }.onSuccess { backedUp ->
                    toast(if (backedUp) R.string.settings_advanced_backup_favorite_success else R.string.settings_advanced_backup_favorite_nothing)
                }.onFailure {
                    logcat("Data", it)
                    toast(R.string.settings_advanced_backup_favorite_failed)
                }
                reloadStats()
            } finally {
                backupBusy = false
                backupLock.set(false)
            }
        }
    }

    fun triggerDeepClean() {
        launchExclusive(deepCleanLock) {
            val confirmed = confirmOrCancel(
                confirmText = R.string.settings_data_confirm_clear_action,
                title = R.string.settings_advanced_deep_clean,
                message = R.string.settings_data_deep_clean_confirm,
            )
            if (!confirmed) return@launchExclusive
            deepCleanBusy = true
            try {
                runSuspendCatching { StorageCleaner.performDeepClean() }
                    .onSuccess { toast(R.string.settings_advanced_deep_clean_done, it.deadDownloadsCount) }
                    .onFailure {
                        logcat("Data", it)
                        toast(R.string.settings_data_clear_failed)
                    }
                reloadStats()
            } finally {
                deepCleanBusy = false
            }
        }
    }

    fun triggerExportLog() {
        if (!logLock.compareAndSet(false, true)) return
        logBusy = true
        scope.launch {
            try {
                AppLog.log("Data", "用户触发导出诊断日志")
                val exported = runSuspendCatching {
                    withIOContext { AppLog.exportToDefaultPath(appContext).getOrThrow() }
                }
                exported.onSuccess { file ->
                    toast(R.string.settings_advanced_export_app_log_to, file.absolutePath)
                }.onFailure { error ->
                    AppLog.log("Data", error)
                    val canManage = Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager()
                    if (!canManage) {
                        // Android 11+ scoped storage 下直接写 /sdcard/000/Cache 需要“所有文件访问权限”
                        try {
                            context.startActivity(
                                Intent(
                                    android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                    Uri.parse("package:${context.packageName}"),
                                ),
                            )
                        } catch (_: Throwable) {
                            context.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                        }
                        toast(R.string.settings_advanced_export_app_log_permission)
                    } else {
                        toast(R.string.settings_advanced_export_app_log_failed, error.message ?: error.javaClass.simpleName)
                    }
                }
            } finally {
                logBusy = false
                logLock.set(false)
            }
        }
    }

    val pageColors = CouiPageDefaults.themeColors()
    val dark = NativeCouiTheme.isDark
    val dangerColor = if (dark) Color(0xFFFF6266) else Color(0xFFE5484D)
    val usedSummary = if (loaded) {
        stringResource(
            R.string.settings_data_used_space_summary,
            StorageUsageManager.formatBytes(stats.totalBytes),
        )
    } else {
        stringResource(R.string.settings_data_loading)
    }
    val hasSignedIn by Settings.hasSignedIn.collectAsState()

    Group(title = stringResource(R.string.settings_data_management)) {
        CouiItem(
            icon = { DataIcon { CouiIcons.Filled.Grid } },
            title = { CouiText(text = stringResource(R.string.settings_data_used_space), kind = CouiTextKind.ItemTitle, color = pageColors.title) },
            summary = { CouiText(text = usedSummary, kind = CouiTextKind.ItemSummary, color = pageColors.summary) },
            trailing = {
                DataActionText(
                    text = stringResource(if (clearAllBusy) R.string.settings_data_action_cleaning else R.string.settings_data_clear_all),
                    color = dangerColor,
                    enabled = loaded && !clearAllBusy,
                ) { triggerClearAll() }
            },
        )
        StorageUsageBar(
            stats = stats,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp),
        )

        StorageDataRow(
            title = stringResource(R.string.settings_data_thumb_cache),
            summary = when {
                !loaded -> stringResource(R.string.settings_data_loading)
                stats.thumbCount > 0 -> stringResource(R.string.settings_data_thumb_summary, stats.thumbCount)
                else -> stringResource(R.string.settings_data_thumb_empty)
            },
            dotColor = ThumbCacheColor,
            sizeText = StorageUsageManager.formatBytes(stats.thumbBytes),
            actionLabel = stringResource(if (thumbBusy) R.string.settings_data_action_cleaning else R.string.settings_data_action_clean),
            actionEnabled = !thumbBusy,
            onAction = { triggerClearThumb() },
        )
        StorageDataRow(
            title = stringResource(R.string.settings_data_image_cache),
            summary = when {
                !loaded -> stringResource(R.string.settings_data_loading)
                stats.imageCount > 0 -> stringResource(R.string.settings_data_image_summary, stats.imageCount)
                else -> stringResource(R.string.settings_data_image_empty)
            },
            dotColor = ImageCacheColor,
            sizeText = StorageUsageManager.formatBytes(stats.imageBytes),
            actionLabel = stringResource(if (imageBusy) R.string.settings_data_action_cleaning else R.string.settings_data_action_clean),
            actionEnabled = !imageBusy,
            onAction = { triggerClearImage() },
        )
        StorageDataRow(
            title = stringResource(R.string.settings_data_temp_files),
            summary = when {
                !loaded -> stringResource(R.string.settings_data_loading)
                stats.tempCount > 0 -> stringResource(R.string.settings_data_temp_summary, stats.tempCount)
                else -> stringResource(R.string.settings_data_temp_empty)
            },
            dotColor = TempFilesColor,
            sizeText = StorageUsageManager.formatBytes(stats.tempBytes),
            actionLabel = stringResource(if (tempBusy) R.string.settings_data_action_cleaning else R.string.settings_data_action_clean),
            actionEnabled = !tempBusy,
            onAction = { triggerClearTemp() },
        )
        StorageDataRow(
            title = stringResource(R.string.settings_data_database),
            summary = stringResource(R.string.settings_data_database_summary),
            dotColor = DatabaseColor,
            sizeText = StorageUsageManager.formatBytes(stats.databaseBytes),
            actionLabel = stringResource(if (databaseBusy) R.string.settings_data_action_optimizing else R.string.settings_data_action_optimize),
            actionEnabled = !databaseBusy,
            onAction = { triggerOptimizeDatabase() },
        )

        Divider()
        SimpleMenuPreferenceInt(
            title = stringResource(R.string.settings_data_cache_limit),
            summary = stringResource(R.string.settings_data_cache_limit_summary),
            entry = com.hippo.ehviewer.R.array.read_cache_size_entries,
            entryValueRes = com.hippo.ehviewer.R.array.read_cache_size_entry_values,
            state = Settings.readCacheSize.asMutableState(),
            icon = UiIcon.Vector(CouiIcons.Filled.Album),
        )
        Divider()

        CouiItem(
            onClick = { triggerExport() },
            icon = { DataIcon { CouiIcons.Filled.Share } },
            title = { CouiText(text = stringResource(R.string.settings_advanced_export_data), kind = CouiTextKind.ItemTitle, color = pageColors.title) },
            summary = { CouiText(text = stringResource(R.string.settings_data_export_summary), kind = CouiTextKind.ItemSummary, color = pageColors.summary) },
            trailing = {
                if (exportBusy) {
                    CouiText(text = stringResource(R.string.settings_data_action_exporting), kind = CouiTextKind.ItemValue, color = pageColors.summary)
                } else {
                    NextIcon()
                }
            },
        )
        Divider()
        CouiItem(
            onClick = { triggerImport() },
            icon = { DataIcon { CouiIcons.Filled.CloudData } },
            title = { CouiText(text = stringResource(R.string.settings_advanced_import_data), kind = CouiTextKind.ItemTitle, color = pageColors.title) },
            summary = { CouiText(text = stringResource(R.string.settings_data_import_summary), kind = CouiTextKind.ItemSummary, color = pageColors.summary) },
            trailing = {
                if (importBusy) {
                    CouiText(text = stringResource(R.string.settings_data_action_importing), kind = CouiTextKind.ItemValue, color = pageColors.summary)
                } else {
                    NextIcon()
                }
            },
        )
        Divider()
        CouiItem(
            onClick = { triggerExportLog() },
            icon = { DataIcon { CouiIcons.Filled.ScanDocument } },
            title = { CouiText(text = stringResource(R.string.settings_data_export_log), kind = CouiTextKind.ItemTitle, color = pageColors.title) },
            trailing = {
                DataActionText(
                    text = stringResource(if (logBusy) R.string.settings_data_action_exporting else R.string.settings_data_action_export_cache),
                    color = pageColors.accent,
                    enabled = !logBusy,
                ) { triggerExportLog() }
            },
        )
        if (hasSignedIn) {
            Divider()
            CouiItem(
                onClick = { triggerBackup() },
                icon = { DataIcon { CouiIcons.Filled.Favorite } },
                title = { CouiText(text = stringResource(R.string.settings_advanced_backup_favorite), kind = CouiTextKind.ItemTitle, color = pageColors.title) },
                summary = { CouiText(text = stringResource(R.string.settings_advanced_backup_favorite_summary), kind = CouiTextKind.ItemSummary, color = pageColors.summary) },
                trailing = {
                    DataActionText(
                        text = stringResource(if (backupBusy) R.string.settings_data_action_backup_busy else R.string.settings_data_action_backup),
                        color = pageColors.accent,
                        enabled = !backupBusy,
                    ) { triggerBackup() }
                },
            )
        }
        Divider()
        CouiItem(
            onClick = { triggerDeepClean() },
            icon = { DataIcon { CouiIcons.Filled.Delete } },
            title = { CouiText(text = stringResource(R.string.settings_advanced_deep_clean), kind = CouiTextKind.ItemTitle, color = pageColors.title) },
            summary = { CouiText(text = stringResource(R.string.settings_advanced_deep_clean_summary), kind = CouiTextKind.ItemSummary, color = pageColors.summary) },
            trailing = {
                DataActionText(
                    text = stringResource(if (deepCleanBusy) R.string.settings_data_action_cleaning else R.string.settings_data_action_clean),
                    color = pageColors.accent,
                    enabled = !deepCleanBusy,
                ) { triggerDeepClean() }
            },
        )
    }
}

@Composable
private fun DataIcon(icon: @Composable () -> ImageVector) {
    val pageColors = CouiPageDefaults.themeColors()
    CouiIcon(
        imageVector = icon(),
        contentDescription = null,
        modifier = Modifier.size(20.dp),
        tint = pageColors.title,
    )
}

@Composable
private fun NextIcon() {
    val pageColors = CouiPageDefaults.themeColors()
    val next = CouiIcons.Filled.Next
    CouiIcon(
        imageVector = next,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
        tint = pageColors.title,
    )
}

@Composable
private fun DataActionText(
    text: String,
    color: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val pageColors = CouiPageDefaults.themeColors()
    CouiText(
        text = text,
        kind = CouiTextKind.ItemValue,
        color = if (enabled) color else pageColors.disabled,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
    )
}

@Composable
private fun StorageDataRow(
    title: String,
    summary: String,
    dotColor: Color,
    sizeText: String,
    actionLabel: String,
    actionEnabled: Boolean = true,
    onAction: () -> Unit,
) {
    val pageColors = CouiPageDefaults.themeColors()
    CouiItem(
        onClick = null,
        icon = {
            Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
        },
        title = { CouiText(text = title, kind = CouiTextKind.ItemTitle, color = pageColors.title) },
        summary = { CouiText(text = summary, kind = CouiTextKind.ItemSummary, color = pageColors.summary) },
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CouiText(text = sizeText, kind = CouiTextKind.ItemValue, color = pageColors.summary)
                Spacer(Modifier.width(10.dp))
                DataActionText(text = actionLabel, color = pageColors.accent, enabled = actionEnabled) { onAction() }
            }
        },
    )
}

@Composable
private fun StorageUsageBar(
    stats: StorageStats,
    modifier: Modifier = Modifier,
) {
    val dark = NativeCouiTheme.isDark
    val trackColor = if (dark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
    val total = stats.totalBytes
    val minBytes = (total * 0.008).toLong().coerceAtLeast(1L)
    val segments = listOf(
        stats.thumbBytes to ThumbCacheColor,
        stats.imageBytes to ImageCacheColor,
        stats.tempBytes to TempFilesColor,
        stats.databaseBytes to DatabaseColor,
    ).filter { it.first > 0L }

    Box(
        modifier
            .height(10.dp)
            .clip(RoundedCornerShape(50))
            .background(trackColor),
    ) {
        if (total > 0L && segments.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                segments.forEach { (bytes, color) ->
                    val weight = maxOf(bytes, minBytes).toFloat()
                    Box(
                        Modifier
                            .weight(weight)
                            .fillMaxHeight()
                            .background(color),
                    )
                }
            }
        }
    }
}
