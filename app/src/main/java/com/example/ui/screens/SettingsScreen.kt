package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.QuotesAndAdhkarCorpus
import com.example.domain.AccentOption
import com.example.domain.AppLanguage
import com.example.domain.AsrMadhab
import com.example.domain.Formatters
import com.example.domain.PrayerCalculationMethod
import com.example.domain.PrayerKey
import com.example.domain.ThemeMode
import com.example.domain.ThemePalette
import com.example.ui.components.ListRow
import com.example.ui.components.Pill
import com.example.ui.components.SabeelBottomSheet
import com.example.ui.components.SabeelCard
import com.example.ui.components.SabeelSwitch
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedControl
import com.example.ui.theme.LocalSabeelColors
import com.example.ui.theme.LocalSabeelLanguage
import com.example.ui.theme.LocalSabeelStrings
import com.example.ui.theme.buildSabeelColors
import com.example.ui.viewmodel.SabeelUiState
import com.example.ui.viewmodel.SabeelViewModel

private enum class SettingsSubPage {
    ROOT,
    APPEARANCE,
    PRAYER_TIMES,
    JAMAAT,
    REMINDERS,
    BACKUP,
    ABOUT
}

@Composable
fun SettingsScreen(
    state: SabeelUiState,
    viewModel: SabeelViewModel,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onExportCsv: () -> Unit,
    contentPadding: PaddingValues
) {
    var subPage by rememberSaveable { mutableStateOf(SettingsSubPage.ROOT) }

    // Android BackHandler for all secondary settings sub-pages
    BackHandler(enabled = subPage != SettingsSubPage.ROOT) {
        subPage = SettingsSubPage.ROOT
    }

    when (subPage) {
        SettingsSubPage.ROOT -> SettingsRootList(
            state = state,
            onNavigate = { subPage = it },
            contentPadding = contentPadding
        )
        SettingsSubPage.APPEARANCE -> AppearanceSubPage(
            state = state,
            viewModel = viewModel,
            onBack = { subPage = SettingsSubPage.ROOT },
            contentPadding = contentPadding
        )
        SettingsSubPage.PRAYER_TIMES -> PrayerTimesSubPage(
            state = state,
            viewModel = viewModel,
            onBack = { subPage = SettingsSubPage.ROOT },
            contentPadding = contentPadding
        )
        SettingsSubPage.JAMAAT -> JamaatSubPage(
            state = state,
            viewModel = viewModel,
            onBack = { subPage = SettingsSubPage.ROOT },
            contentPadding = contentPadding
        )
        SettingsSubPage.REMINDERS -> RemindersSubPage(
            state = state,
            viewModel = viewModel,
            onBack = { subPage = SettingsSubPage.ROOT },
            contentPadding = contentPadding
        )
        SettingsSubPage.BACKUP -> BackupSubPage(
            state = state,
            viewModel = viewModel,
            onExportJson = onExportJson,
            onImportJson = onImportJson,
            onExportCsv = onExportCsv,
            onBack = { subPage = SettingsSubPage.ROOT },
            contentPadding = contentPadding
        )
        SettingsSubPage.ABOUT -> AboutSubPage(
            viewModel = viewModel,
            onBack = { subPage = SettingsSubPage.ROOT },
            contentPadding = contentPadding
        )
    }
}

@Composable
private fun SettingsRootList(
    state: SabeelUiState,
    onNavigate: (SettingsSubPage) -> Unit,
    contentPadding: PaddingValues
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val cityName = if (lang == AppLanguage.BN) state.settings.cityNameBn else state.settings.cityNameEn

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(title = strings.tabSettings)
        }

        // Group 1: Worship & Location
        item {
            SabeelCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                ListRow(
                    title = strings.settingsPrayerTimes,
                    subtitle = "$cityName • ${strings.methodName(state.settings.calculationMethod, lang)}",
                    leadingIcon = Icons.Outlined.Schedule,
                    trailingContent = { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = colors.text3) },
                    onClick = { onNavigate(SettingsSubPage.PRAYER_TIMES) },
                    modifier = Modifier.testTag("settings_row_prayer_times")
                )
                ListRow(
                    title = strings.settingsJamaat,
                    subtitle = if (state.settings.jamaat.globalEnabled) {
                        "${strings.jamaatWeeklyGoal}: ${Formatters.formatNumber(state.settings.jamaat.weeklyGoal, lang)}"
                    } else "—",
                    leadingIcon = Icons.Outlined.Groups,
                    trailingContent = { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = colors.text3) },
                    onClick = { onNavigate(SettingsSubPage.JAMAAT) },
                    modifier = Modifier.testTag("settings_row_jamaat")
                )
                ListRow(
                    title = strings.settingsReminders,
                    subtitle = if (state.settings.reminders.enabled) {
                        "${strings.beforePrayerOffset}: ${Formatters.formatNumber(state.settings.reminders.beforePrayerMinutes, lang)}"
                    } else "—",
                    leadingIcon = Icons.Outlined.Notifications,
                    trailingContent = { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = colors.text3) },
                    showDivider = false,
                    onClick = { onNavigate(SettingsSubPage.REMINDERS) },
                    modifier = Modifier.testTag("settings_row_reminders")
                )
            }
        }

        // Group 2: Personalization & Data
        item {
            SabeelCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                ListRow(
                    title = strings.settingsAppearance,
                    subtitle = "${strings.themePaletteName(state.settings.themePalette, lang)} • ${if (lang == AppLanguage.BN) "বাংলা" else "English"}",
                    leadingIcon = Icons.Outlined.Palette,
                    trailingContent = { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = colors.text3) },
                    onClick = { onNavigate(SettingsSubPage.APPEARANCE) },
                    modifier = Modifier.testTag("settings_row_appearance")
                )
                ListRow(
                    title = strings.settingsDataBackup,
                    subtitle = "JSON • CSV",
                    leadingIcon = Icons.Outlined.Backup,
                    trailingContent = { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = colors.text3) },
                    onClick = { onNavigate(SettingsSubPage.BACKUP) },
                    modifier = Modifier.testTag("settings_row_backup")
                )
                ListRow(
                    title = strings.settingsAbout,
                    subtitle = "${strings.appTitle} (${strings.appSubtitle})",
                    leadingIcon = Icons.Outlined.Info,
                    trailingContent = { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = colors.text3) },
                    showDivider = false,
                    onClick = { onNavigate(SettingsSubPage.ABOUT) },
                    modifier = Modifier.testTag("settings_row_about")
                )
            }
        }
    }
}

@Composable
private fun SubPageHeader(title: String, onBack: () -> Unit) {
    val colors = LocalSabeelColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("settings_subpage_back")) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = colors.text)
        }
        Spacer(Modifier.width(4.dp))
        Text(text = title, style = MaterialTheme.typography.headlineMedium, color = colors.text)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSubPage(
    state: SabeelUiState,
    viewModel: SabeelViewModel,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SubPageHeader(strings.settingsAppearance, onBack) }

        item {
            SabeelCard {
                Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall, color = colors.text)
                Spacer(Modifier.height(10.dp))
                SegmentedControl(
                    options = listOf(AppLanguage.BN, AppLanguage.EN),
                    selected = state.settings.language,
                    labelOf = { if (it == AppLanguage.BN) "বাংলা" else "English" },
                    onSelect = { selected ->
                        viewModel.updateSettings(immediate = true) { it.copy(language = selected) }
                    },
                    testTagPrefix = "settings_lang"
                )
            }
        }

        item {
            SabeelCard {
                Text(strings.themeModeLabel, style = MaterialTheme.typography.titleSmall, color = colors.text)
                Spacer(Modifier.height(10.dp))
                SegmentedControl(
                    options = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK),
                    selected = state.settings.themeMode,
                    labelOf = {
                        when (it) {
                            ThemeMode.SYSTEM -> strings.modeSystem
                            ThemeMode.LIGHT -> strings.modeLight
                            ThemeMode.DARK -> strings.modeDark
                        }
                    },
                    onSelect = { mode ->
                        viewModel.updateSettings(immediate = true) { it.copy(themeMode = mode) }
                    },
                    testTagPrefix = "settings_theme_mode"
                )

                Spacer(Modifier.height(18.dp))
                Text(strings.themePaletteLabel, style = MaterialTheme.typography.titleSmall, color = colors.text)
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemePalette.entries.forEach { palette ->
                        val active = state.settings.themePalette == palette
                        Pill(
                            text = strings.themePaletteName(palette, lang),
                            containerColor = if (active) colors.accent else colors.surface2,
                            contentColor = if (active) colors.onAccent else colors.text,
                            onClick = { viewModel.updateSettings(immediate = true) { it.copy(themePalette = palette) } }
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Text(strings.accentColorLabel, style = MaterialTheme.typography.titleSmall, color = colors.text)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AccentOption.entries.forEach { accent ->
                        val previewColor = buildSabeelColors(state.settings.themePalette, accent, colors.isDark).accent
                        val active = state.settings.accentOption == accent
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.updateSettings(immediate = true) { it.copy(accentOption = accent) }
                                }
                                .padding(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(previewColor)
                                    .then(
                                        if (active) Modifier.border(3.dp, colors.text, CircleShape) else Modifier
                                    )
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = strings.accentName(accent, lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) colors.accent else colors.text2
                            )
                        }
                    }
                }
            }
        }

        item {
            SabeelCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                ListRow(
                    title = strings.hapticFeedback,
                    trailingContent = {
                        SabeelSwitch(
                            checked = state.settings.hapticEnabled,
                            onCheckedChange = { enabled ->
                                viewModel.updateSettings(immediate = true) { it.copy(hapticEnabled = enabled) }
                            }
                        )
                    }
                )
                ListRow(
                    title = strings.showTransliterationLabel,
                    showDivider = false,
                    trailingContent = {
                        SabeelSwitch(
                            checked = state.settings.showTransliteration,
                            onCheckedChange = { show ->
                                viewModel.updateSettings(immediate = true) { it.copy(showTransliteration = show) }
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun PrayerTimesSubPage(
    state: SabeelUiState,
    viewModel: SabeelViewModel,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    var showCitySheet by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val ok = viewModel.applyDeviceCoarseLocation()
            if (ok) viewModel.showToast(strings.permissionGranted)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SubPageHeader(strings.settingsPrayerTimes, onBack) }

        // City / GPS
        item {
            val cityName = if (lang == AppLanguage.BN) state.settings.cityNameBn else state.settings.cityNameEn
            SabeelCard {
                Text(strings.cityLocation, style = MaterialTheme.typography.titleSmall, color = colors.text)
                Spacer(Modifier.height(4.dp))
                Text(cityName, style = MaterialTheme.typography.titleLarge, color = colors.accent)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { showCitySheet = true },
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(1.dp, colors.line)
                    ) {
                        Text(strings.chooseCity, color = colors.text)
                    }
                    Button(
                        onClick = { locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                        shape = RoundedCornerShape(99.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                    ) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.useCurrentLocation, color = colors.onAccent)
                    }
                }
            }
        }

        // Method & Asr Madhab
        item {
            SabeelCard {
                Text(strings.calculationMethodLabel, style = MaterialTheme.typography.titleSmall, color = colors.text)
                Spacer(Modifier.height(8.dp))
                PrayerCalculationMethod.entries.forEachIndexed { idx, method ->
                    val selected = state.settings.calculationMethod == method
                    ListRow(
                        title = strings.methodName(method, lang),
                        showDivider = idx < PrayerCalculationMethod.entries.lastIndex,
                        trailingContent = {
                            if (selected) {
                                Pill(text = strings.done, containerColor = colors.accentSoft, contentColor = colors.accent)
                            }
                        },
                        onClick = {
                            viewModel.updateSettings(immediate = true) { it.copy(calculationMethod = method) }
                        }
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text(strings.asrMadhabLabel, style = MaterialTheme.typography.titleSmall, color = colors.text)
                Spacer(Modifier.height(8.dp))
                SegmentedControl(
                    options = listOf(AsrMadhab.HANAFI, AsrMadhab.SHAFII),
                    selected = state.settings.asrMadhab,
                    labelOf = {
                        if (it == AsrMadhab.HANAFI) {
                            if (lang == AppLanguage.BN) "হানাফি (২×)" else "Hanafi (2x)"
                        } else {
                            if (lang == AppLanguage.BN) "শাফেয়ি (১×)" else "Shafi'i (1x)"
                        }
                    },
                    onSelect = { madhab ->
                        viewModel.updateSettings(immediate = true) { it.copy(asrMadhab = madhab) }
                    },
                    testTagPrefix = "settings_madhab"
                )
            }
        }

        // Hijri ±1 day & Per-Prayer ±30m offsets
        item {
            SabeelCard {
                StepperRow(
                    label = strings.hijriAdjustmentLabel,
                    valueText = Formatters.formatNumber(state.settings.hijriAdjustmentDays, lang),
                    onMinus = {
                        viewModel.updateSettings(immediate = true) {
                            it.copy(hijriAdjustmentDays = (it.hijriAdjustmentDays - 1).coerceIn(-1, 1))
                        }
                    },
                    onPlus = {
                        viewModel.updateSettings(immediate = true) {
                            it.copy(hijriAdjustmentDays = (it.hijriAdjustmentDays + 1).coerceIn(-1, 1))
                        }
                    },
                    tagPrefix = "hijri_adj"
                )
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = colors.line)
                Spacer(Modifier.height(14.dp))
                Text(strings.manualAdjustmentsLabel, style = MaterialTheme.typography.titleSmall, color = colors.text)
                Spacer(Modifier.height(8.dp))
                PrayerKey.entries.forEach { key ->
                    val adj = state.settings.prayerAdjustments[key] ?: 0
                    StepperRow(
                        label = strings.prayerName(key),
                        valueText = Formatters.formatSignedMinutes(adj, lang),
                        onMinus = {
                            viewModel.updateSettings { s ->
                                val next = ((s.prayerAdjustments[key] ?: 0) - 1).coerceIn(-30, 30)
                                s.copy(prayerAdjustments = s.prayerAdjustments + (key to next))
                            }
                        },
                        onPlus = {
                            viewModel.updateSettings { s ->
                                val next = ((s.prayerAdjustments[key] ?: 0) + 1).coerceIn(-30, 30)
                                s.copy(prayerAdjustments = s.prayerAdjustments + (key to next))
                            }
                        },
                        tagPrefix = "adj_${key.id}"
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        // Manual Prayer Times Mode
        item {
            SabeelCard {
                ListRow(
                    title = strings.manualPrayerMode,
                    showDivider = state.settings.manualMode,
                    trailingContent = {
                        SabeelSwitch(
                            checked = state.settings.manualMode,
                            onCheckedChange = { manual ->
                                viewModel.updateSettings(immediate = true) { it.copy(manualMode = manual) }
                            }
                        )
                    }
                )
                if (state.settings.manualMode) {
                    Spacer(Modifier.height(8.dp))
                    val mt = state.settings.manualTimes
                    ManualTimeStepper(strings.fajr, mt.fajrMinutes, lang) { v ->
                        viewModel.updateSettings { it.copy(manualTimes = it.manualTimes.copy(fajrMinutes = v)) }
                    }
                    ManualTimeStepper(strings.dhuhr, mt.dhuhrMinutes, lang) { v ->
                        viewModel.updateSettings { it.copy(manualTimes = it.manualTimes.copy(dhuhrMinutes = v)) }
                    }
                    ManualTimeStepper(strings.asr, mt.asrMinutes, lang) { v ->
                        viewModel.updateSettings { it.copy(manualTimes = it.manualTimes.copy(asrMinutes = v)) }
                    }
                    ManualTimeStepper(strings.maghrib, mt.maghribMinutes, lang) { v ->
                        viewModel.updateSettings { it.copy(manualTimes = it.manualTimes.copy(maghribMinutes = v)) }
                    }
                    ManualTimeStepper(strings.isha, mt.ishaMinutes, lang) { v ->
                        viewModel.updateSettings { it.copy(manualTimes = it.manualTimes.copy(ishaMinutes = v)) }
                    }
                }
            }
        }
    }

    if (showCitySheet) {
        SabeelBottomSheet(
            onDismiss = { showCitySheet = false },
            title = strings.chooseCity
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
            ) {
                items(QuotesAndAdhkarCorpus.presetCities, key = { it.id }) { city ->
                    val name = if (lang == AppLanguage.BN) "${city.nameBn}, ${city.countryBn}" else "${city.nameEn}, ${city.countryEn}"
                    ListRow(
                        title = name,
                        onClick = {
                            viewModel.selectCity(city)
                            showCitySheet = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ManualTimeStepper(
    label: String,
    minutes: Int,
    lang: AppLanguage,
    onChange: (Int) -> Unit
) {
    StepperRow(
        label = label,
        valueText = Formatters.formatCompactTime(minutes, lang),
        onMinus = { onChange(((minutes - 5) + 1440) % 1440) },
        onPlus = { onChange((minutes + 5) % 1440) },
        tagPrefix = "manual_$label"
    )
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun JamaatSubPage(
    state: SabeelUiState,
    viewModel: SabeelViewModel,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val jamaat = state.settings.jamaat

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SubPageHeader(strings.settingsJamaat, onBack) }
        item {
            SabeelCard {
                ListRow(
                    title = strings.jamaatGlobalToggle,
                    trailingContent = {
                        SabeelSwitch(
                            checked = jamaat.globalEnabled,
                            onCheckedChange = { enabled ->
                                viewModel.updateSettings(immediate = true) {
                                    it.copy(jamaat = it.jamaat.copy(globalEnabled = enabled))
                                }
                            }
                        )
                    }
                )
                Spacer(Modifier.height(10.dp))
                StepperRow(
                    label = strings.jamaatWeeklyGoal,
                    valueText = Formatters.formatNumber(jamaat.weeklyGoal, lang),
                    onMinus = {
                        viewModel.updateSettings {
                            it.copy(jamaat = it.jamaat.copy(weeklyGoal = (it.jamaat.weeklyGoal - 1).coerceIn(1, 35)))
                        }
                    },
                    onPlus = {
                        viewModel.updateSettings {
                            it.copy(jamaat = it.jamaat.copy(weeklyGoal = (it.jamaat.weeklyGoal + 1).coerceIn(1, 35)))
                        }
                    },
                    tagPrefix = "jamaat_goal"
                )
            }
        }
        item {
            SabeelCard {
                Text(strings.jamaatPerPrayer, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                PrayerKey.entries.forEachIndexed { idx, key ->
                    val enabled = jamaat.perPrayerEnabled[key] ?: true
                    ListRow(
                        title = strings.prayerName(key),
                        showDivider = idx < PrayerKey.entries.lastIndex,
                        trailingContent = {
                            SabeelSwitch(
                                checked = enabled,
                                enabled = jamaat.globalEnabled,
                                onCheckedChange = { checked ->
                                    viewModel.updateSettings(immediate = true) { s ->
                                        s.copy(
                                            jamaat = s.jamaat.copy(
                                                perPrayerEnabled = s.jamaat.perPrayerEnabled + (key to checked)
                                            )
                                        )
                                    }
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RemindersSubPage(
    state: SabeelUiState,
    viewModel: SabeelViewModel,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val rem = state.settings.reminders

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.showToast(strings.permissionGranted)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SubPageHeader(strings.settingsReminders, onBack) }

        // Honest Android notification reliability note
        item {
            SabeelCard(containerColor = colors.goldSoft, borderColor = colors.gold.copy(alpha = 0.30f)) {
                Text(strings.reminderHonestNoteTitle, style = MaterialTheme.typography.titleSmall, color = colors.text)
                Spacer(Modifier.height(4.dp))
                Text(strings.reminderHonestNoteBody, style = MaterialTheme.typography.bodySmall, color = colors.text2)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        shape = RoundedCornerShape(99.dp)
                    ) {
                        Text(strings.grantNotificationPermission, color = colors.text)
                    }
                }
            }
        }

        item {
            SabeelCard {
                ListRow(
                    title = strings.remindersGlobalToggle,
                    trailingContent = {
                        SabeelSwitch(
                            checked = rem.enabled,
                            onCheckedChange = { enabled ->
                                viewModel.updateSettings(immediate = true) {
                                    it.copy(reminders = it.reminders.copy(enabled = enabled))
                                }
                            }
                        )
                    }
                )
                Spacer(Modifier.height(10.dp))
                StepperRow(
                    label = strings.beforePrayerOffset,
                    valueText = "${Formatters.formatNumber(rem.beforePrayerMinutes, lang)} ${if (lang == AppLanguage.BN) "মি." else "m"}",
                    onMinus = {
                        viewModel.updateSettings(immediate = true) {
                            it.copy(reminders = it.reminders.copy(beforePrayerMinutes = (it.reminders.beforePrayerMinutes - 5).coerceIn(5, 30)))
                        }
                    },
                    onPlus = {
                        viewModel.updateSettings(immediate = true) {
                            it.copy(reminders = it.reminders.copy(beforePrayerMinutes = (it.reminders.beforePrayerMinutes + 5).coerceIn(5, 30)))
                        }
                    },
                    tagPrefix = "before_prayer"
                )
                Spacer(Modifier.height(8.dp))
                StepperRow(
                    label = strings.snoozeDuration,
                    valueText = "${Formatters.formatNumber(rem.snoozeMinutes, lang)} ${if (lang == AppLanguage.BN) "মি." else "m"}",
                    onMinus = {
                        viewModel.updateSettings(immediate = true) {
                            it.copy(reminders = it.reminders.copy(snoozeMinutes = (it.reminders.snoozeMinutes - 5).coerceIn(5, 30)))
                        }
                    },
                    onPlus = {
                        viewModel.updateSettings(immediate = true) {
                            it.copy(reminders = it.reminders.copy(snoozeMinutes = (it.reminders.snoozeMinutes + 5).coerceIn(5, 30)))
                        }
                    },
                    tagPrefix = "snooze_dur"
                )
            }
        }

        // Per-prayer switches + Adhkar / Witr / Daily Amal
        item {
            SabeelCard {
                PrayerKey.entries.forEach { key ->
                    val on = rem.prayerEnabled[key] ?: true
                    ListRow(
                        title = strings.prayerName(key),
                        trailingContent = {
                            SabeelSwitch(
                                checked = on,
                                enabled = rem.enabled,
                                onCheckedChange = { v ->
                                    viewModel.updateSettings(immediate = true) {
                                        it.copy(reminders = it.reminders.copy(prayerEnabled = it.reminders.prayerEnabled + (key to v)))
                                    }
                                }
                            )
                        }
                    )
                }
                ListRow(
                    title = strings.morningAdhkarReminder,
                    trailingContent = {
                        SabeelSwitch(rem.morningAdhkarEnabled, enabled = rem.enabled, onCheckedChange = { v ->
                            viewModel.updateSettings(immediate = true) { it.copy(reminders = it.reminders.copy(morningAdhkarEnabled = v)) }
                        })
                    }
                )
                ListRow(
                    title = strings.eveningAdhkarReminder,
                    trailingContent = {
                        SabeelSwitch(rem.eveningAdhkarEnabled, enabled = rem.enabled, onCheckedChange = { v ->
                            viewModel.updateSettings(immediate = true) { it.copy(reminders = it.reminders.copy(eveningAdhkarEnabled = v)) }
                        })
                    }
                )
                ListRow(
                    title = strings.witrReminder,
                    trailingContent = {
                        SabeelSwitch(rem.witrReminderEnabled, enabled = rem.enabled, onCheckedChange = { v ->
                            viewModel.updateSettings(immediate = true) { it.copy(reminders = it.reminders.copy(witrReminderEnabled = v)) }
                        })
                    }
                )
                ListRow(
                    title = strings.dailyAmalReminder,
                    showDivider = false,
                    trailingContent = {
                        SabeelSwitch(rem.dailyAmalReminderEnabled, enabled = rem.enabled, onCheckedChange = { v ->
                            viewModel.updateSettings(immediate = true) { it.copy(reminders = it.reminders.copy(dailyAmalReminderEnabled = v)) }
                        })
                    }
                )
            }
        }

        // Quiet Hours
        item {
            SabeelCard {
                ListRow(
                    title = strings.quietHours,
                    showDivider = rem.quietHoursEnabled,
                    trailingContent = {
                        SabeelSwitch(
                            checked = rem.quietHoursEnabled,
                            enabled = rem.enabled,
                            onCheckedChange = { v ->
                                viewModel.updateSettings(immediate = true) {
                                    it.copy(reminders = it.reminders.copy(quietHoursEnabled = v))
                                }
                            }
                        )
                    }
                )
                if (rem.quietHoursEnabled) {
                    Spacer(Modifier.height(8.dp))
                    ManualTimeStepper(strings.quietStart, rem.quietStartMinutes, lang) { v ->
                        viewModel.updateSettings(immediate = true) {
                            it.copy(reminders = it.reminders.copy(quietStartMinutes = v))
                        }
                    }
                    ManualTimeStepper(strings.quietEnd, rem.quietEndMinutes, lang) { v ->
                        viewModel.updateSettings(immediate = true) {
                            it.copy(reminders = it.reminders.copy(quietEndMinutes = v))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupSubPage(
    state: SabeelUiState,
    viewModel: SabeelViewModel,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    var resetStep by remember { mutableIntStateOf(0) } // 0=none, 1=step1, 2=step2

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SubPageHeader(strings.settingsDataBackup, onBack) }

        item {
            SabeelCard {
                Text(strings.preImportAutoBackupNotice, style = MaterialTheme.typography.bodySmall, color = colors.text2)
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onExportJson,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("export_json_btn"),
                    shape = RoundedCornerShape(99.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text(strings.exportJsonBackup, color = colors.onAccent)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onImportJson,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("import_json_btn"),
                    shape = RoundedCornerShape(99.dp),
                    border = BorderStroke(1.dp, colors.accent)
                ) {
                    Text(strings.importJsonBackup, color = colors.accent)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(99.dp),
                    border = BorderStroke(1.dp, colors.line)
                ) {
                    Text(strings.exportCsv, color = colors.text)
                }
            }
        }

        // 2-Step Reset Card
        item {
            SabeelCard(borderColor = colors.danger.copy(alpha = 0.35f)) {
                OutlinedButton(
                    onClick = { resetStep = 1 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("reset_all_btn"),
                    shape = RoundedCornerShape(99.dp),
                    border = BorderStroke(1.dp, colors.danger)
                ) {
                    Text(strings.resetAllData, color = colors.danger)
                }
            }
        }
    }

    if (resetStep == 1) {
        AlertDialog(
            onDismissRequest = { resetStep = 0 },
            containerColor = colors.surface,
            title = { Text(strings.resetStep1Title, color = colors.text) },
            text = { Text(strings.resetStep1Body, color = colors.text2) },
            confirmButton = {
                Button(
                    onClick = { resetStep = 2 },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.danger)
                ) {
                    Text(strings.onboardingNext)
                }
            },
            dismissButton = {
                TextButton(onClick = { resetStep = 0 }) { Text(strings.cancel, color = colors.text2) }
            }
        )
    } else if (resetStep == 2) {
        AlertDialog(
            onDismissRequest = { resetStep = 0 },
            containerColor = colors.surface,
            title = { Text(strings.resetStep2Title, color = colors.danger) },
            text = { Text(strings.resetStep2Body, color = colors.text2) },
            confirmButton = {
                Button(
                    onClick = {
                        resetStep = 0
                        viewModel.resetAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.danger)
                ) {
                    Text(strings.resetConfirmFinal)
                }
            },
            dismissButton = {
                TextButton(onClick = { resetStep = 0 }) { Text(strings.cancel, color = colors.text2) }
            }
        )
    }
}

@Composable
private fun AboutSubPage(
    viewModel: SabeelViewModel,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SubPageHeader(strings.settingsAbout, onBack) }
        item {
            SabeelCard {
                Text("${strings.appTitle} (${strings.appSubtitle})", style = MaterialTheme.typography.headlineMedium, color = colors.accent)
                Spacer(Modifier.height(10.dp))
                Text(strings.aboutPhilosophy, style = MaterialTheme.typography.bodyMedium, color = colors.text)
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = colors.line)
                Spacer(Modifier.height(12.dp))
                Text(strings.aboutSources, style = MaterialTheme.typography.bodySmall, color = colors.text2)
                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { viewModel.replayOnboarding() },
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(strings.replayOnboarding, color = colors.accent)
                }
            }
        }
    }
}
