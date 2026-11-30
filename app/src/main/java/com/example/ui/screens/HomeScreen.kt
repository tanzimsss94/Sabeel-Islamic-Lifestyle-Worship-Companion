package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.AyatCorpus
import com.example.data.HadithCorpus
import com.example.data.QuotesAndAdhkarCorpus
import com.example.domain.AppLanguage
import com.example.domain.DailyPrayerSchedule
import com.example.domain.FavoriteType
import com.example.domain.Formatters
import com.example.domain.PrayerKey
import com.example.domain.PrayerTimeCalculator
import com.example.domain.ReflectionMood
import com.example.domain.ReligiousTextItem
import com.example.ui.components.Pill
import com.example.ui.components.ProgressRing
import com.example.ui.components.SabeelCard
import com.example.ui.components.SabeelCheckbox
import com.example.ui.components.SabeelHaptics
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedControl
import com.example.ui.theme.ArabicDisplayStyle
import com.example.ui.theme.LocalSabeelColors
import com.example.ui.theme.LocalSabeelLanguage
import com.example.ui.theme.LocalSabeelStrings
import com.example.ui.viewmodel.SabeelUiState
import com.example.ui.viewmodel.SabeelViewModel
import kotlinx.coroutines.delay
import java.time.LocalTime

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: SabeelUiState,
    viewModel: SabeelViewModel,
    onNavigateToHistory: () -> Unit,
    contentPadding: PaddingValues
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val context = LocalContext.current

    var expandedPrayer by rememberSaveable { mutableStateOf<PrayerKey?>(null) }
    var extraSolarExpanded by rememberSaveable { mutableStateOf(false) }
    var wisdomTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Ayah, 1 = Hadith
    var showCustomTasbihDialog by remember { mutableStateOf(false) }

    val dailyAyah = remember(state.today) { AyatCorpus.forDate(state.today) }
    val dailyHadith = remember(state.today) { HadithCorpus.forDate(state.today) }
    val dailyQuote = remember(state.today) { QuotesAndAdhkarCorpus.quoteForDate(state.today) }

    val nowMinutes = remember(state.today) {
        val t = LocalTime.now()
        t.hour * 60 + t.minute
    }
    val showNightReflection = state.todaySchedule.isAfterIsha(nowMinutes) || state.todayLog.reflectionMood != null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Compact Header
        item(key = "header") {
            HomeHeader(state = state)
        }

        // 1b. Ramadan Mode Card (Auto-enabled during Hijri month 9)
        if (state.hijriDate.isRamadan) {
            item(key = "ramadan") {
                RamadanHomeCard(state = state, viewModel = viewModel)
            }
        }

        // 2. Hero Card + Expandable Extra Solar Times Drawer right beneath
        item(key = "hero_and_solar") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroCard(
                    state = state,
                    onStreakClick = onNavigateToHistory
                )
                ExtraSolarTimesDrawer(
                    schedule = state.todaySchedule,
                    expanded = extraSolarExpanded,
                    onToggle = { extraSolarExpanded = !extraSolarExpanded }
                )
            }
        }

        // 3. 5-Prayer Strip + Single-Open Independent Checklist
        item(key = "prayers") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = strings.prayersSection,
                    subtitle = strings.tapPrayerToTrack
                )
                PrayerStripCard(
                    state = state,
                    expandedPrayer = expandedPrayer,
                    onSelectPrayer = { clicked ->
                        SabeelHaptics.tick(context, state.settings.hapticEnabled)
                        expandedPrayer = if (expandedPrayer == clicked) null else clicked
                    },
                    viewModel = viewModel
                )
            }
        }

        // 4. Daily Ayah / Hadith 2-Tab Card
        item(key = "wisdom") {
            val activeItem = if (wisdomTab == 0) dailyAyah else dailyHadith
            val isSaved = state.favorites.any { it.id == activeItem.id }
            DailyWisdomCard(
                wisdomTab = wisdomTab,
                onTabChange = { wisdomTab = it },
                item = activeItem,
                showTransliteration = state.settings.showTransliteration,
                onToggleTransliteration = {
                    viewModel.updateSettings { it.copy(showTransliteration = !it.showTransliteration) }
                },
                isSaved = isSaved,
                onToggleFavorite = {
                    SabeelHaptics.tick(context, state.settings.hapticEnabled)
                    viewModel.toggleFavorite(activeItem.id, activeItem.type)
                },
                onCopy = {
                    copyTextToClipboard(context, formatItemForShare(activeItem, lang))
                    viewModel.showToast(strings.copiedToast)
                },
                onShare = {
                    shareText(context, formatItemForShare(activeItem, lang))
                }
            )
        }

        // 5. Good Deed & Tasbih (Adaptive side-by-side on wide screens, comfortable stack on narrow)
        item(key = "deed_and_tasbih") {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 600.dp
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            GoodDeedCard(state = state, viewModel = viewModel)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            TasbihCard(
                                state = state,
                                viewModel = viewModel,
                                onOpenCustomTarget = { showCustomTasbihDialog = true }
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        GoodDeedCard(state = state, viewModel = viewModel)
                        TasbihCard(
                            state = state,
                            viewModel = viewModel,
                            onOpenCustomTarget = { showCustomTasbihDialog = true }
                        )
                    }
                }
            }
        }

        // 6. Night Soft Reflection Card (after Isha)
        if (showNightReflection) {
            item(key = "reflection") {
                NightReflectionCard(state = state, viewModel = viewModel)
            }
        }

        // 7. Daily Quote Card
        item(key = "quote") {
            val isSaved = state.favorites.any { it.id == dailyQuote.id }
            DailyQuoteCard(
                quote = dailyQuote,
                showTransliteration = state.settings.showTransliteration,
                isSaved = isSaved,
                onToggleFavorite = {
                    SabeelHaptics.tick(context, state.settings.hapticEnabled)
                    viewModel.toggleFavorite(dailyQuote.id, FavoriteType.QUOTE)
                },
                onCopy = {
                    copyTextToClipboard(context, formatItemForShare(dailyQuote, lang))
                    viewModel.showToast(strings.copiedToast)
                },
                onShare = {
                    shareText(context, formatItemForShare(dailyQuote, lang))
                }
            )
        }
    }

    if (showCustomTasbihDialog) {
        CustomTasbihTargetDialog(
            currentTarget = state.todayLog.tasbihTarget,
            onDismiss = { showCustomTasbihDialog = false },
            onConfirm = { target ->
                viewModel.setTasbihTarget(target)
                showCustomTasbihDialog = false
            }
        )
    }
}

@Composable
private fun HomeHeader(state: SabeelUiState) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val cityLabel = if (lang == AppLanguage.BN) state.settings.cityNameBn else state.settings.cityNameEn

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.appTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.text
                )
                Text(
                    text = strings.appSubtitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.gold
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = state.hijriDate.formatted(lang),
                style = MaterialTheme.typography.titleSmall,
                color = colors.accent
            )
            Text(
                text = Formatters.formatGregorianDate(state.today, lang),
                style = MaterialTheme.typography.bodySmall,
                color = colors.text2
            )
        }
        Pill(
            text = cityLabel,
            icon = Icons.Outlined.LocationOn,
            containerColor = colors.surface,
            contentColor = colors.text2
        )
    }
}

@Composable
private fun RamadanHomeCard(state: SabeelUiState, viewModel: SabeelViewModel) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val context = LocalContext.current

    val totalQuranPages = state.quranLogs.values.sumOf { it.pagesRead }
    val khatamRatio = (totalQuranPages.toFloat() / state.settings.quran.totalPagesGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    SabeelCard(
        containerColor = colors.goldSoft,
        borderColor = colors.gold.copy(alpha = 0.30f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Outlined.NightsStay,
                    contentDescription = null,
                    tint = colors.gold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = strings.ramadanModeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.text
                )
            }
            Pill(
                text = "${strings.sehriEnds} ${Formatters.formatCompactTime(state.todaySchedule.fajr, lang)} • ${strings.iftarTime} ${Formatters.formatCompactTime(state.todaySchedule.maghrib, lang)}",
                containerColor = colors.surface,
                contentColor = colors.text
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                SabeelCheckbox(
                    checked = state.todayLog.ramadanFasted,
                    onCheckedChange = {
                        SabeelHaptics.tick(context, state.settings.hapticEnabled)
                        viewModel.setRamadanFasted(it)
                    },
                    contentDesc = strings.fastedToday,
                    accentColor = colors.gold
                )
                Text(strings.fastedToday, style = MaterialTheme.typography.bodyMedium, color = colors.text)
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                SabeelCheckbox(
                    checked = state.todayLog.taraweehDone,
                    onCheckedChange = {
                        SabeelHaptics.tick(context, state.settings.hapticEnabled)
                        viewModel.setTaraweehDone(it)
                    },
                    contentDesc = strings.taraweehPrayed,
                    accentColor = colors.gold
                )
                Text(strings.taraweehPrayed, style = MaterialTheme.typography.bodyMedium, color = colors.text)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "${strings.khatamProgress}: ${Formatters.formatNumber(totalQuranPages, lang)} / ${Formatters.formatNumber(state.settings.quran.totalPagesGoal, lang)}",
            style = MaterialTheme.typography.labelMedium,
            color = colors.text2
        )
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { khatamRatio },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = colors.gold,
            trackColor = colors.surface
        )
    }
}

@Composable
private fun HeroCard(
    state: SabeelUiState,
    onStreakClick: () -> Unit
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current

    SabeelCard(
        modifier = Modifier.testTag("home_hero_card"),
        contentPadding = PaddingValues(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Isolated 1-second countdown clock (never recomposes parent!)
            Column(modifier = Modifier.weight(1f)) {
                HeroCountdownBlock(schedule = state.todaySchedule)
                Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Pill(
                        text = "${strings.streakLabel}: ${Formatters.formatNumber(state.streakSummary.currentStreak, lang)} ${strings.daysUnit}",
                        icon = Icons.Outlined.LocalFireDepartment,
                        containerColor = colors.goldSoft,
                        contentColor = colors.gold,
                        onClick = onStreakClick,
                        modifier = Modifier.testTag("home_streak_pill")
                    )
                    if (state.todayProgress.naflBonusCount > 0) {
                        Pill(
                            text = "${strings.bonusNafl} +${Formatters.formatNumber(state.todayProgress.naflBonusCount, lang)}",
                            containerColor = colors.accentSoft,
                            contentColor = colors.accent
                        )
                    }
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ProgressRing(percent = state.todayProgress.percent, size = 86.dp)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${Formatters.formatNumber(state.todayProgress.completedCore, lang)}/${Formatters.formatNumber(state.todayProgress.totalCore, lang)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.text2
                )
            }
        }
    }
}

/**
 * Isolated 1-second clock ticker: ONLY this composable recomposes every second.
 */
@Composable
private fun HeroCountdownBlock(schedule: DailyPrayerSchedule) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current

    var nowSeconds by remember { mutableLongStateOf(LocalTime.now().toSecondOfDay().toLong()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowSeconds = LocalTime.now().toSecondOfDay().toLong()
        }
    }

    val nextInfo = remember(schedule, nowSeconds / 60L) {
        PrayerTimeCalculator.nextPrayer(schedule, nowSeconds)
    }
    val liveRemaining = remember(schedule, nowSeconds) {
        PrayerTimeCalculator.nextPrayer(schedule, nowSeconds).remainingSeconds
    }

    Text(
        text = strings.nextPrayer,
        style = MaterialTheme.typography.labelMedium,
        color = colors.text2
    )
    Spacer(Modifier.height(2.dp))
    Text(
        text = strings.prayerName(nextInfo.prayer),
        style = MaterialTheme.typography.headlineMedium,
        color = colors.accent
    )
    Text(
        text = Formatters.formatTime12h(nextInfo.timeMinutes, lang),
        style = MaterialTheme.typography.displayMedium,
        color = colors.text
    )
    Spacer(Modifier.height(4.dp))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = null,
            tint = colors.text2,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = "${strings.remaining} ${Formatters.formatCountdown(liveRemaining, lang)}",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.text2
        )
    }
}

@Composable
private fun ExtraSolarTimesDrawer(
    schedule: DailyPrayerSchedule,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current

    val nowMinutes = remember {
        val t = LocalTime.now()
        t.hour * 60 + t.minute
    }
    val activeMakruh = remember(schedule, nowMinutes) { schedule.activeMakruhWindow(nowMinutes) }

    SabeelCard(
        modifier = Modifier.testTag("extra_solar_drawer"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        containerColor = if (activeMakruh != null) colors.warningSoft else colors.surface,
        borderColor = if (activeMakruh != null) colors.warning.copy(alpha = 0.35f) else colors.line,
        onClick = onToggle
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (activeMakruh != null) Icons.Outlined.WarningAmber else Icons.Outlined.WbSunny,
                    contentDescription = null,
                    tint = if (activeMakruh != null) colors.warning else colors.gold,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = strings.extraSolarTimes,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.text
                    )
                    if (activeMakruh != null) {
                        Text(
                            text = strings.makruhActiveWarning,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.warning
                        )
                    }
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = strings.extraSolarTimes,
                tint = colors.text2
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(220)) + fadeIn(tween(220)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(180))
        ) {
            Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalDivider(color = colors.line)
                SolarTimeRow(strings.sunrise, Formatters.formatTime12h(schedule.sunrise, lang))
                SolarTimeRow(strings.ishraqChasht, Formatters.formatTime12h(schedule.ishraq, lang))
                SolarTimeRow(strings.tahajjudLastThird, Formatters.formatTime12h(schedule.tahajjudLastThird, lang))
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.makruhWindows,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.warning
                )
                schedule.makruhWindows.forEach { w ->
                    val label = when (w.id) {
                        "sunrise" -> strings.makruhSunrise
                        "zawal" -> strings.makruhZawal
                        else -> strings.makruhSunset
                    }
                    SolarTimeRow(
                        label = label,
                        value = "${Formatters.formatCompactTime(w.startMinutes, lang)} – ${Formatters.formatCompactTime(w.endMinutes, lang)}",
                        valueColor = colors.warning
                    )
                }
            }
        }
    }
}

@Composable
private fun SolarTimeRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = LocalSabeelColors.current.text
) {
    val colors = LocalSabeelColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = colors.text2)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = valueColor)
    }
}

@Composable
private fun PrayerStripCard(
    state: SabeelUiState,
    expandedPrayer: PrayerKey?,
    onSelectPrayer: (PrayerKey) -> Unit,
    viewModel: SabeelViewModel
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val context = LocalContext.current

    SabeelCard(contentPadding = PaddingValues(14.dp)) {
        // 5-Prayer horizontal strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PrayerKey.entries.forEach { key ->
                val entry = state.todayLog.prayer(key)
                val isSelected = expandedPrayer == key
                val prayerTime = state.todaySchedule.timeFor(key)
                Surface(
                    onClick = { onSelectPrayer(key) },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 68.dp)
                        .testTag("prayer_strip_${key.id}"),
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isSelected -> colors.accent
                        entry.fard -> colors.accentSoft
                        else -> colors.surface2
                    },
                    border = if (isSelected) null else BorderStroke(1.dp, colors.line)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = strings.prayerName(key),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) colors.onAccent else colors.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = Formatters.formatCompactTime(prayerTime, lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) colors.onAccent.copy(alpha = 0.85f) else colors.text2,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        entry.fard && isSelected -> colors.onAccent
                                        entry.fard -> colors.accent
                                        else -> colors.text3.copy(alpha = 0.35f)
                                    }
                                )
                        )
                    }
                }
            }
        }

        // Single-open independent checklist
        AnimatedVisibility(
            visible = expandedPrayer != null,
            enter = expandVertically(tween(240)) + fadeIn(tween(220)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(180))
        ) {
            expandedPrayer?.let { key ->
                val entry = state.todayLog.prayer(key)
                val showJamaat = state.settings.jamaat.globalEnabled &&
                    (state.settings.jamaat.perPrayerEnabled[key] ?: true)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                ) {
                    HorizontalDivider(color = colors.line)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.prayerName(key)} • ${Formatters.formatTime12h(state.todaySchedule.timeFor(key), lang)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.accent
                        )
                    }
                    Spacer(Modifier.height(6.dp))

                    IndependentCheckItem(
                        label = strings.fard,
                        checked = entry.fard,
                        tag = "check_${key.id}_fard",
                        onToggle = {
                            SabeelHaptics.tick(context, state.settings.hapticEnabled)
                            viewModel.updatePrayerEntry(key) { e -> e.copy(fard = it) }
                        }
                    )

                    if (key == PrayerKey.FAJR || key == PrayerKey.DHUHR || key == PrayerKey.ASR) {
                        IndependentCheckItem(
                            label = strings.sunnahBefore,
                            checked = entry.sunnahBefore,
                            tag = "check_${key.id}_sunnah_before",
                            onToggle = {
                                SabeelHaptics.tick(context, state.settings.hapticEnabled)
                                viewModel.updatePrayerEntry(key) { e -> e.copy(sunnahBefore = it) }
                            }
                        )
                    }

                    if (key == PrayerKey.DHUHR || key == PrayerKey.MAGHRIB || key == PrayerKey.ISHA) {
                        IndependentCheckItem(
                            label = strings.sunnahAfter,
                            checked = entry.sunnahAfter,
                            tag = "check_${key.id}_sunnah_after",
                            onToggle = {
                                SabeelHaptics.tick(context, state.settings.hapticEnabled)
                                viewModel.updatePrayerEntry(key) { e -> e.copy(sunnahAfter = it) }
                            }
                        )
                    }

                    if (showJamaat) {
                        IndependentCheckItem(
                            label = strings.jamaat,
                            checked = entry.jamaat,
                            tag = "check_${key.id}_jamaat",
                            onToggle = {
                                SabeelHaptics.tick(context, state.settings.hapticEnabled)
                                viewModel.updatePrayerEntry(key) { e -> e.copy(jamaat = it) }
                            }
                        )
                    }

                    if (key == PrayerKey.ISHA) {
                        IndependentCheckItem(
                            label = strings.witr,
                            checked = entry.witr,
                            tag = "check_isha_witr",
                            onToggle = {
                                SabeelHaptics.tick(context, state.settings.hapticEnabled)
                                viewModel.updatePrayerEntry(key) { e -> e.copy(witr = it) }
                            }
                        )
                    }

                    IndependentCheckItem(
                        label = strings.qada,
                        checked = entry.qada,
                        tag = "check_${key.id}_qada",
                        onToggle = {
                            SabeelHaptics.tick(context, state.settings.hapticEnabled)
                            viewModel.updatePrayerEntry(key) { e -> e.copy(qada = it) }
                        }
                    )

                    IndependentCheckItem(
                        label = strings.postPrayerDhikr,
                        checked = entry.postDhikr,
                        tag = "check_${key.id}_post_dhikr",
                        onToggle = {
                            SabeelHaptics.tick(context, state.settings.hapticEnabled)
                            viewModel.updatePrayerEntry(key) { e -> e.copy(postDhikr = it) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun IndependentCheckItem(
    label: String,
    checked: Boolean,
    tag: String,
    onToggle: (Boolean) -> Unit
) {
    val colors = LocalSabeelColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onToggle(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SabeelCheckbox(
            checked = checked,
            onCheckedChange = onToggle,
            contentDesc = label,
            modifier = Modifier.testTag(tag)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (checked) colors.text else colors.text2
        )
    }
}

@Composable
private fun DailyWisdomCard(
    wisdomTab: Int,
    onTabChange: (Int) -> Unit,
    item: ReligiousTextItem,
    showTransliteration: Boolean,
    onToggleTransliteration: () -> Unit,
    isSaved: Boolean,
    onToggleFavorite: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current

    SabeelCard {
        SegmentedControl(
            options = listOf(0, 1),
            selected = wisdomTab,
            labelOf = { if (it == 0) strings.ayahTab else strings.hadithTab },
            onSelect = onTabChange,
            testTagPrefix = "wisdom_tab"
        )
        Spacer(Modifier.height(16.dp))

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = item.arabic,
                style = ArabicDisplayStyle,
                color = colors.text,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (showTransliteration) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.transliteration,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = colors.text2
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = if (lang == AppLanguage.BN) item.translationBn else item.translationEn,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.text
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (lang == AppLanguage.BN) item.referenceBn else item.referenceEn,
            style = MaterialTheme.typography.labelMedium,
            color = colors.gold
        )

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = colors.line)
        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleTransliteration,
                modifier = Modifier.testTag("toggle_transliteration_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Translate,
                    contentDescription = strings.transliteration,
                    tint = if (showTransliteration) colors.accent else colors.text3
                )
            }
            Row {
                IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("wisdom_favorite_btn")) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) strings.favorited else strings.favorite,
                        tint = if (isSaved) colors.gold else colors.text2
                    )
                }
                IconButton(onClick = onCopy, modifier = Modifier.testTag("wisdom_copy_btn")) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = strings.copy,
                        tint = colors.text2
                    )
                }
                IconButton(onClick = onShare, modifier = Modifier.testTag("wisdom_share_btn")) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = strings.share,
                        tint = colors.text2
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoodDeedCard(
    state: SabeelUiState,
    viewModel: SabeelViewModel
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val context = LocalContext.current
    val suggestions = if (lang == AppLanguage.BN) {
        QuotesAndAdhkarCorpus.goodDeedSuggestionsBn
    } else {
        QuotesAndAdhkarCorpus.goodDeedSuggestionsEn
    }

    SabeelCard(modifier = Modifier.testTag("good_deed_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SabeelCheckbox(
                checked = state.todayLog.goodDeedDone,
                onCheckedChange = {
                    SabeelHaptics.tick(context, state.settings.hapticEnabled)
                    viewModel.setGoodDeedDone(it)
                },
                contentDesc = strings.goodDeedTitle,
                modifier = Modifier.testTag("good_deed_checkbox")
            )
            Spacer(Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.goodDeedTitle, style = MaterialTheme.typography.titleMedium, color = colors.text)
                Text(strings.goodDeedSubtitle, style = MaterialTheme.typography.bodySmall, color = colors.text2)
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = state.todayLog.goodDeedNote,
            onValueChange = { viewModel.setGoodDeedNote(it) },
            placeholder = { Text(strings.goodDeedPlaceholder, style = MaterialTheme.typography.bodySmall) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("good_deed_note_input"),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.line,
                focusedContainerColor = colors.surface2,
                unfocusedContainerColor = colors.surface2
            )
        )
        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            suggestions.forEach { s ->
                Pill(
                    text = s,
                    containerColor = colors.surface2,
                    contentColor = colors.text2,
                    onClick = {
                        SabeelHaptics.tick(context, state.settings.hapticEnabled)
                        viewModel.applyGoodDeedSuggestion(s)
                    }
                )
            }
        }
    }
}

@Composable
private fun TasbihCard(
    state: SabeelUiState,
    viewModel: SabeelViewModel,
    onOpenCustomTarget: () -> Unit
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val context = LocalContext.current

    val count = state.todayLog.tasbihCount
    val target = state.todayLog.tasbihTarget
    val reached = count >= target

    SabeelCard(modifier = Modifier.testTag("tasbih_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.tasbihTitle, style = MaterialTheme.typography.titleMedium, color = colors.text)
            IconButton(
                onClick = {
                    SabeelHaptics.tick(context, state.settings.hapticEnabled)
                    viewModel.resetTasbih()
                },
                modifier = Modifier.testTag("tasbih_reset_btn")
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = strings.reset, tint = colors.text2)
            }
        }

        // Target selector pills: 33 / 100 / Custom
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(33, 100).forEach { preset ->
                val active = target == preset
                Pill(
                    text = Formatters.formatNumber(preset, lang),
                    containerColor = if (active) colors.accent else colors.surface2,
                    contentColor = if (active) colors.onAccent else colors.text2,
                    onClick = { viewModel.setTasbihTarget(preset) }
                )
            }
            val isCustom = target != 33 && target != 100
            Pill(
                text = if (isCustom) Formatters.formatNumber(target, lang) else strings.tasbihCustomTarget,
                containerColor = if (isCustom) colors.accent else colors.surface2,
                contentColor = if (isCustom) colors.onAccent else colors.text2,
                onClick = onOpenCustomTarget
            )
        }

        Spacer(Modifier.height(14.dp))

        Surface(
            onClick = {
                val justReached = viewModel.incrementTasbih()
                if (justReached) {
                    SabeelHaptics.doublePulse(context, state.settings.hapticEnabled)
                    viewModel.showToast(strings.tasbihTargetReached)
                } else {
                    SabeelHaptics.tick(context, state.settings.hapticEnabled)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 96.dp)
                .testTag("tasbih_tap_button"),
            shape = RoundedCornerShape(18.dp),
            color = if (reached) colors.accentSoft else colors.surface2,
            border = BorderStroke(1.dp, if (reached) colors.accent else colors.line)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${Formatters.formatNumber(count, lang)} / ${Formatters.formatNumber(target, lang)}",
                    style = MaterialTheme.typography.displayMedium,
                    color = if (reached) colors.accent else colors.text
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (reached) strings.tasbihTargetReached else strings.tasbihTapToCount,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (reached) colors.accent else colors.text2
                )
            }
        }
    }
}

@Composable
private fun NightReflectionCard(
    state: SabeelUiState,
    viewModel: SabeelViewModel
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val context = LocalContext.current
    val selected = state.todayLog.reflectionMood

    SabeelCard(
        modifier = Modifier.testTag("night_reflection_card"),
        containerColor = colors.surface
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.NightsStay, contentDescription = null, tint = colors.gold, modifier = Modifier.size(18.dp))
            Column {
                Text(strings.reflectionTitle, style = MaterialTheme.typography.titleMedium, color = colors.text)
                Text(strings.reflectionSubtitle, style = MaterialTheme.typography.bodySmall, color = colors.text2)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val moods = listOf(
                ReflectionMood.ALHAMDULILLAH to strings.moodAlhamdulillah,
                ReflectionMood.OKAY to strings.moodOkay,
                ReflectionMood.HARD to strings.moodHard
            )
            moods.forEach { (mood, label) ->
                val active = selected == mood
                Surface(
                    onClick = {
                        SabeelHaptics.tick(context, state.settings.hapticEnabled)
                        viewModel.setReflection(mood)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("reflection_mood_${mood.id}"),
                    shape = RoundedCornerShape(99.dp),
                    color = if (active) colors.accent else colors.surface2,
                    border = if (active) null else BorderStroke(1.dp, colors.line)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) colors.onAccent else colors.text,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (selected != null) {
            Spacer(Modifier.height(12.dp))
            val compassionMessage = when (selected) {
                ReflectionMood.ALHAMDULILLAH -> strings.alhamdulillahWarmMessage
                ReflectionMood.OKAY -> strings.okayGentleMessage
                ReflectionMood.HARD -> strings.hardDayCompassionMessage
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (selected == ReflectionMood.HARD) colors.goldSoft else colors.accentSoft
            ) {
                Text(
                    text = compassionMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.text,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = state.todayLog.reflectionNote,
            onValueChange = { viewModel.setReflectionNote(it) },
            placeholder = { Text(strings.reflectionNotePlaceholder, style = MaterialTheme.typography.bodySmall) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reflection_note_input"),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.line,
                focusedContainerColor = colors.surface2,
                unfocusedContainerColor = colors.surface2
            )
        )
    }
}

@Composable
private fun DailyQuoteCard(
    quote: ReligiousTextItem,
    showTransliteration: Boolean,
    isSaved: Boolean,
    onToggleFavorite: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current

    SabeelCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.quoteTitle, style = MaterialTheme.typography.titleSmall, color = colors.gold)
            Row {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = strings.favorite,
                        tint = if (isSaved) colors.gold else colors.text2
                    )
                }
                IconButton(onClick = onCopy) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = strings.copy, tint = colors.text2)
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Outlined.Share, contentDescription = strings.share, tint = colors.text2)
                }
            }
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = quote.arabic,
                style = ArabicDisplayStyle,
                color = colors.text,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (showTransliteration) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = quote.transliteration,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = colors.text2
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (lang == AppLanguage.BN) quote.translationBn else quote.translationEn,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.text
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (lang == AppLanguage.BN) quote.referenceBn else quote.referenceEn,
            style = MaterialTheme.typography.labelMedium,
            color = colors.text2
        )
    }
}

@Composable
private fun CustomTasbihTargetDialog(
    currentTarget: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val strings = LocalSabeelStrings.current
    val colors = LocalSabeelColors.current
    var input by remember { mutableStateOf(currentTarget.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = { Text(strings.tasbihCustomTarget, color = colors.text) },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) input = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = input.toIntOrNull()?.coerceIn(1, 9999) ?: 33
                    onConfirm(value)
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
            ) {
                Text(strings.save, color = colors.onAccent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = colors.text2)
            }
        }
    )
}

private fun formatItemForShare(item: ReligiousTextItem, lang: AppLanguage): String {
    val tr = if (lang == AppLanguage.BN) item.translationBn else item.translationEn
    val ref = if (lang == AppLanguage.BN) item.referenceBn else item.referenceEn
    return "${item.arabic}\n\n$tr\n— $ref\n(Sabeel سبيل)"
}

private fun copyTextToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText("Sabeel", text))
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, null))
}
