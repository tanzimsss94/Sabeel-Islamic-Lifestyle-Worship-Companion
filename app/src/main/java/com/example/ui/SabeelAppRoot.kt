package com.example.ui

import android.content.Context
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notifications.InAppReminderBanner
import com.example.ui.components.GeometricPatternBackground
import com.example.ui.components.ToastBanner
import com.example.ui.screens.AmalScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalSabeelColors
import com.example.ui.theme.LocalSabeelStrings
import com.example.ui.theme.SabeelTheme
import com.example.ui.viewmodel.SabeelViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MainTab(val id: String) {
    HOME("home"),
    AMAL("amal"),
    HISTORY("history"),
    LIBRARY("library"),
    SETTINGS("settings")
}

@Composable
fun SabeelAppRoot(viewModel: SabeelViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val systemReducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }

    SabeelTheme(
        themeMode = state.settings.themeMode,
        themePalette = state.settings.themePalette,
        accentOption = state.settings.accentOption,
        language = state.settings.language,
        reducedMotion = systemReducedMotion || state.settings.reducedMotionOverride
    ) {
        val strings = LocalSabeelStrings.current
        val colors = LocalSabeelColors.current

        // SAF launchers for zero-permission JSON Export, JSON Import, and CSV Export
        val exportJsonLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/json")
        ) { uri: Uri? ->
            if (uri != null) {
                scope.launch {
                    viewModel.generateBackupJson()
                        .onSuccess { json ->
                            val wrote = writeTextToUri(context, uri, json)
                            if (wrote) viewModel.showToast(strings.backupSuccessToast)
                            else viewModel.showToast(strings.errorWriteFile, isError = true)
                        }
                        .onFailure { viewModel.showToast(strings.errorWriteFile, isError = true) }
                }
            }
        }

        val importJsonLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            if (uri != null) {
                scope.launch {
                    val content = readTextFromUri(context, uri)
                    if (content == null) {
                        viewModel.showToast(strings.errorReadFile, isError = true)
                    } else {
                        viewModel.importBackupJson(content)
                    }
                }
            }
        }

        val exportCsvLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("text/csv")
        ) { uri: Uri? ->
            if (uri != null) {
                scope.launch {
                    viewModel.generateHistoryCsv()
                        .onSuccess { csv ->
                            val wrote = writeTextToUri(context, uri, csv)
                            if (wrote) viewModel.showToast(strings.csvExportSuccessToast)
                            else viewModel.showToast(strings.errorWriteFile, isError = true)
                        }
                        .onFailure { viewModel.showToast(strings.errorWriteFile, isError = true) }
                }
            }
        }

        if (!state.isLoaded) {
            GeometricPatternBackground {}
            return@SabeelTheme
        }

        if (!state.settings.onboardingCompleted) {
            OnboardingScreen(state = state, viewModel = viewModel)
            return@SabeelTheme
        }

        var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }

        GeometricPatternBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 700.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (isWide) {
                        SabeelNavigationRail(
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentPadding = PaddingValues(
                            top = if (state.activeBanner != null) 76.dp else 0.dp,
                            bottom = if (isWide) 16.dp else 92.dp
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .widthIn(max = 1040.dp)
                        ) {
                            when (selectedTab) {
                                MainTab.HOME -> HomeScreen(
                                    state = state,
                                    viewModel = viewModel,
                                    onNavigateToHistory = { selectedTab = MainTab.HISTORY },
                                    contentPadding = contentPadding
                                )
                                MainTab.AMAL -> AmalScreen(
                                    state = state,
                                    viewModel = viewModel,
                                    contentPadding = contentPadding
                                )
                                MainTab.HISTORY -> HistoryScreen(
                                    state = state,
                                    viewModel = viewModel,
                                    onExportCsv = {
                                        exportCsvLauncher.launch("sabeel-history-${state.today}.csv")
                                    },
                                    contentPadding = contentPadding
                                )
                                MainTab.LIBRARY -> LibraryScreen(
                                    state = state,
                                    viewModel = viewModel,
                                    contentPadding = contentPadding
                                )
                                MainTab.SETTINGS -> SettingsScreen(
                                    state = state,
                                    viewModel = viewModel,
                                    onExportJson = {
                                        exportJsonLauncher.launch("sabeel-backup-${state.today}.json")
                                    },
                                    onImportJson = {
                                        importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                    },
                                    onExportCsv = {
                                        exportCsvLauncher.launch("sabeel-history-${state.today}.csv")
                                    },
                                    contentPadding = contentPadding
                                )
                            }

                            // In-app reminder banner at top when open
                            androidx.compose.animation.AnimatedVisibility(
                                visible = state.activeBanner != null,
                                enter = fadeIn(),
                                exit = fadeOut(),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                state.activeBanner?.let { banner ->
                                    InAppBannerCard(
                                        banner = banner,
                                        onSnooze = { viewModel.snoozeBanner(banner) },
                                        onDismiss = { viewModel.dismissBanner(banner.id) }
                                    )
                                }
                            }
                        }

                        // Floating Translucent Pill Bottom Bar (Mobile / Compact)
                        if (!isWide) {
                            FloatingPillBottomBar(
                                selectedTab = selectedTab,
                                onSelectTab = { selectedTab = it },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }

                        // Floating Toast Banner
                        ToastBanner(
                            message = state.toast?.text,
                            isError = state.toast?.isError == true,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                                .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                        )
                    }
                }
            }
        }

        // Storage quota / I/O error dialog
        state.storageError?.let { err ->
            AlertDialog(
                onDismissRequest = { viewModel.dismissStorageError() },
                containerColor = colors.surface,
                title = { Text(strings.storageErrorTitle, color = colors.danger) },
                text = { Text(err, color = colors.text2) },
                confirmButton = {
                    TextButton(onClick = { viewModel.dismissStorageError() }) {
                        Text(strings.close, color = colors.accent)
                    }
                }
            )
        }
    }
}

@Composable
private fun InAppBannerCard(
    banner: InAppReminderBanner,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.35f)),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.NotificationsActive,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(banner.title, style = MaterialTheme.typography.labelLarge, color = colors.text)
                Text(banner.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.text2)
            }
            TextButton(onClick = onSnooze) {
                Text(strings.inAppBannerSnooze, color = colors.gold)
            }
            TextButton(onClick = onDismiss) {
                Text(strings.inAppBannerDismiss, color = colors.accent)
            }
        }
    }
}

@Composable
private fun FloatingPillBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(99.dp),
        color = colors.surface.copy(alpha = 0.93f),
        border = BorderStroke(1.dp, colors.line),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val (iconSelected, iconOutlined, label) = tabVisuals(tab, strings)
                Surface(
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("nav_tab_${tab.id}"),
                    shape = RoundedCornerShape(99.dp),
                    color = if (selected) colors.accentSoft else androidx.compose.ui.graphics.Color.Transparent
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) iconSelected else iconOutlined,
                            contentDescription = label,
                            tint = if (selected) colors.accent else colors.text2,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) colors.accent else colors.text2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SabeelNavigationRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current

    NavigationRail(
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = colors.surface.copy(alpha = 0.94f),
        contentColor = colors.text
    ) {
        Spacer(Modifier.height(16.dp))
        MainTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val (iconSelected, iconOutlined, label) = tabVisuals(tab, strings)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) iconSelected else iconOutlined,
                        contentDescription = label
                    )
                },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = colors.accent,
                    selectedTextColor = colors.accent,
                    indicatorColor = colors.accentSoft,
                    unselectedIconColor = colors.text2,
                    unselectedTextColor = colors.text2
                ),
                modifier = Modifier.testTag("rail_tab_${tab.id}")
            )
        }
    }
}

private fun tabVisuals(tab: MainTab, strings: com.example.domain.SabeelStrings): Triple<ImageVector, ImageVector, String> =
    when (tab) {
        MainTab.HOME -> Triple(Icons.Filled.Home, Icons.Outlined.Home, strings.tabHome)
        MainTab.AMAL -> Triple(Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, strings.tabAmal)
        MainTab.HISTORY -> Triple(Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, strings.tabHistory)
        MainTab.LIBRARY -> Triple(Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks, strings.tabLibrary)
        MainTab.SETTINGS -> Triple(Icons.Filled.Settings, Icons.Outlined.Settings, strings.tabSettings)
    }

private suspend fun writeTextToUri(context: Context, uri: Uri, content: String): Boolean =
    withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: return@runCatching false
            true
        }.getOrDefault(false)
    }

private suspend fun readTextFromUri(context: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        }.getOrNull()
    }
