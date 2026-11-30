package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.QuotesAndAdhkarCorpus
import com.example.domain.DailyLog
import com.example.domain.Formatters
import com.example.domain.PrayerKey
import com.example.domain.ProgressAndStreakEngine
import com.example.domain.ReflectionMood
import com.example.ui.components.EmptyState
import com.example.ui.components.Pill
import com.example.ui.components.SabeelBottomSheet
import com.example.ui.components.SabeelCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalSabeelColors
import com.example.ui.theme.LocalSabeelLanguage
import com.example.ui.theme.LocalSabeelStrings
import com.example.ui.viewmodel.SabeelUiState
import com.example.ui.viewmodel.SabeelViewModel
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HistoryScreen(
    state: SabeelUiState,
    viewModel: SabeelViewModel,
    onExportCsv: () -> Unit,
    contentPadding: PaddingValues
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var visibleMonth by remember { mutableStateOf(YearMonth.from(state.today)) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    val weeklyAvg = remember(state.dailyLogs, state.today) {
        ProgressAndStreakEngine.averagePercentOverDays(
            state.dailyLogs,
            state.today,
            7,
            QuotesAndAdhkarCorpus.morningAdhkar,
            QuotesAndAdhkarCorpus.eveningAdhkar,
            QuotesAndAdhkarCorpus.afterPrayerAdhkar
        )
    }
    val monthlyAvg = remember(state.dailyLogs, state.today) {
        ProgressAndStreakEngine.averagePercentOverDays(
            state.dailyLogs,
            state.today,
            30,
            QuotesAndAdhkarCorpus.morningAdhkar,
            QuotesAndAdhkarCorpus.eveningAdhkar,
            QuotesAndAdhkarCorpus.afterPrayerAdhkar
        )
    }
    val chart7 = remember(state.dailyLogs, state.today) {
        ProgressAndStreakEngine.buildLast7DaysChart(
            state.dailyLogs,
            state.today,
            QuotesAndAdhkarCorpus.morningAdhkar,
            QuotesAndAdhkarCorpus.eveningAdhkar,
            QuotesAndAdhkarCorpus.afterPrayerAdhkar
        )
    }
    val heatmap = remember(state.dailyLogs, state.today) {
        ProgressAndStreakEngine.buildAnnualHeatmap(
            state.dailyLogs,
            state.today,
            QuotesAndAdhkarCorpus.morningAdhkar,
            QuotesAndAdhkarCorpus.eveningAdhkar,
            QuotesAndAdhkarCorpus.afterPrayerAdhkar
        )
    }
    val searchResults = remember(searchQuery, state.dailyLogs, state.favorites) {
        if (searchQuery.isBlank()) emptyList() else viewModel.searchAll(searchQuery)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("history_screen"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "history_header") {
            SectionHeader(
                title = strings.tabHistory,
                trailing = {
                    Pill(
                        text = strings.exportCsv,
                        icon = Icons.Outlined.Download,
                        containerColor = colors.surface,
                        contentColor = colors.accent,
                        onClick = onExportCsv,
                        modifier = Modifier.testTag("history_export_csv_btn")
                    )
                }
            )
        }

        // Search box across notes, dhikr, favorites
        item(key = "history_search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchPlaceholder, style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = colors.text2) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = strings.close, tint = colors.text2)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.line,
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface
                )
            )
        }

        if (searchQuery.isNotBlank()) {
            item(key = "search_results") {
                if (searchResults.isEmpty()) {
                    SabeelCard {
                        EmptyState(
                            icon = Icons.Outlined.Search,
                            title = strings.searchEmptyTitle,
                            description = strings.searchEmptyDesc
                        )
                    }
                } else {
                    SabeelCard {
                        searchResults.forEachIndexed { idx, match ->
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(match.title, style = MaterialTheme.typography.titleSmall, color = colors.text)
                                    Pill(
                                        text = Formatters.formatDigits(match.badge, lang),
                                        containerColor = colors.surface2,
                                        contentColor = colors.text2
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(match.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.text2)
                            }
                            if (idx < searchResults.lastIndex) {
                                HorizontalDivider(color = colors.line)
                            }
                        }
                    }
                }
            }
        } else {
            // 2x2 Summary Cards
            item(key = "summary_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricCard(
                            label = strings.currentStreak,
                            value = "${Formatters.formatNumber(state.streakSummary.currentStreak, lang)} ${strings.daysUnit}",
                            accent = true,
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            label = strings.bestStreak,
                            value = "${Formatters.formatNumber(state.streakSummary.bestStreak, lang)} ${strings.daysUnit}",
                            accent = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricCard(
                            label = strings.weeklyAvg,
                            value = Formatters.formatPercent(weeklyAvg, lang),
                            accent = false,
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            label = strings.monthlyAvg,
                            value = Formatters.formatPercent(monthlyAvg, lang),
                            accent = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (state.dailyLogs.isEmpty()) {
                item(key = "fresh_empty_state") {
                    SabeelCard {
                        EmptyState(
                            icon = Icons.Outlined.History,
                            title = strings.emptyHistoryTitle,
                            description = strings.emptyHistoryDesc
                        )
                    }
                }
            }

            // 7-day Progress Chart + 7-day Jamaat Summary
            item(key = "seven_day_chart") {
                val jamaatTotal7 = chart7.sumOf { it.jamaatCount }
                val jamaatGoal = state.settings.jamaat.weeklyGoal
                val jamaatRatio = (jamaatTotal7.toFloat() / jamaatGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

                SabeelCard {
                    Text(strings.last7Days, style = MaterialTheme.typography.titleMedium, color = colors.text)
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(124.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        chart7.forEach { point ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedDate = point.date }
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = Formatters.formatNumber(point.percent, lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.text3
                                )
                                Spacer(Modifier.height(4.dp))
                                val barHeight = (point.percent * 0.72f).dp.coerceAtLeast(6.dp)
                                Box(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .height(barHeight)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(if (point.percent > 0) colors.accent else colors.surface2)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = Formatters.shortWeekdayLabel(point.date, lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.text2
                                )
                            }
                        }
                    }

                    if (state.settings.jamaat.globalEnabled) {
                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = colors.line)
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(strings.jamaat7Days, style = MaterialTheme.typography.labelMedium, color = colors.text2)
                            Text(
                                text = "${Formatters.formatNumber(jamaatTotal7, lang)} / ${Formatters.formatNumber(jamaatGoal, lang)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.accent
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { jamaatRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = colors.accent,
                            trackColor = colors.surface2
                        )
                    }
                }
            }

            // Monthly Color-Dot Calendar
            item(key = "monthly_calendar") {
                MonthlyCalendarCard(
                    yearMonth = visibleMonth,
                    today = state.today,
                    dailyLogs = state.dailyLogs,
                    onPrevMonth = { visibleMonth = visibleMonth.minusMonths(1) },
                    onNextMonth = { visibleMonth = visibleMonth.plusMonths(1) },
                    onSelectDate = { selectedDate = it }
                )
            }

            // 365-Day GitHub-Style Annual Heatmap
            item(key = "annual_heatmap") {
                SabeelCard {
                    Text(strings.annualHeatmap, style = MaterialTheme.typography.titleMedium, color = colors.text)
                    Spacer(Modifier.height(2.dp))
                    Text(strings.annualHeatmapSubtitle, style = MaterialTheme.typography.bodySmall, color = colors.text2)
                    Spacer(Modifier.height(12.dp))

                    val weeks = remember(heatmap) { heatmap.chunked(7) }
                    val scrollState = rememberScrollState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        weeks.forEach { week ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                week.forEach { cell ->
                                    val cellColor = when (cell.level) {
                                        0 -> colors.surface2
                                        1 -> colors.accent.copy(alpha = 0.25f)
                                        2 -> colors.accent.copy(alpha = 0.50f)
                                        3 -> colors.accent.copy(alpha = 0.75f)
                                        else -> colors.accent
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(cellColor)
                                            .clickable { selectedDate = cell.date }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedDate?.let { date ->
        DayDetailBottomSheet(
            date = date,
            log = state.dailyLogs[date.toString()],
            onDismiss = { selectedDate = null }
        )
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    accent: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalSabeelColors.current
    SabeelCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        containerColor = if (accent) colors.accentSoft else colors.surface
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = colors.text2)
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = if (accent) colors.accent else colors.text
        )
    }
}

@Composable
private fun MonthlyCalendarCard(
    yearMonth: YearMonth,
    today: LocalDate,
    dailyLogs: Map<String, DailyLog>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit
) {
    val colors = LocalSabeelColors.current
    val lang = LocalSabeelLanguage.current
    val firstDay = yearMonth.atDay(1)
    val startOffset = firstDay.dayOfWeek.value % 7 // Sunday = 0
    val daysInMonth = yearMonth.lengthOfMonth()
    val weekdays = Formatters.shortWeekdayInitials(lang)

    SabeelCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevMonth) {
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = null, tint = colors.text2)
            }
            Text(
                text = Formatters.formatShortMonthYear(firstDay, lang),
                style = MaterialTheme.typography.titleMedium,
                color = colors.text
            )
            IconButton(onClick = onNextMonth) {
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = colors.text2)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdays.forEach { w ->
                Text(
                    text = w,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.text3,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        val totalSlots = startOffset + daysInMonth
        val rows = (totalSlots + 6) / 7
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (c in 0 until 7) {
                        val slot = r * 7 + c
                        val dayNum = slot - startOffset + 1
                        if (dayNum in 1..daysInMonth) {
                            val date = yearMonth.atDay(dayNum)
                            val log = dailyLogs[date.toString()]
                            val summary = ProgressAndStreakEngine.calculateDailyProgress(
                                log,
                                QuotesAndAdhkarCorpus.morningAdhkar,
                                QuotesAndAdhkarCorpus.eveningAdhkar,
                                QuotesAndAdhkarCorpus.afterPrayerAdhkar
                            )
                            val isToday = date == today
                            val dotColor = when {
                                summary.fardCount == 5 -> colors.accent
                                summary.percent > 0 -> colors.gold
                                else -> null
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .then(
                                        if (isToday) Modifier.border(1.dp, colors.accent, RoundedCornerShape(12.dp)) else Modifier
                                    )
                                    .clickable { onSelectDate(date) }
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = Formatters.formatNumber(dayNum, lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isToday) colors.accent else colors.text
                                )
                                Spacer(Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(dotColor ?: colors.line)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayDetailBottomSheet(
    date: LocalDate,
    log: DailyLog?,
    onDismiss: () -> Unit
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val summary = ProgressAndStreakEngine.calculateDailyProgress(
        log,
        QuotesAndAdhkarCorpus.morningAdhkar,
        QuotesAndAdhkarCorpus.eveningAdhkar,
        QuotesAndAdhkarCorpus.afterPrayerAdhkar
    )

    SabeelBottomSheet(
        onDismiss = onDismiss,
        title = strings.dayDetailTitle,
        subtitle = Formatters.formatGregorianDate(date, lang)
    ) {
        if (log == null) {
            Text(strings.noActivityLogged, style = MaterialTheme.typography.bodyMedium, color = colors.text2)
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(
                    text = "${strings.dailyProgress}: ${Formatters.formatPercent(summary.percent, lang)}",
                    containerColor = colors.accentSoft,
                    contentColor = colors.accent
                )
                if (summary.naflBonusCount > 0) {
                    Pill(
                        text = "${strings.bonusNafl} +${Formatters.formatNumber(summary.naflBonusCount, lang)}",
                        containerColor = colors.goldSoft,
                        contentColor = colors.gold
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            PrayerKey.entries.forEach { key ->
                val e = log.prayer(key)
                val tags = buildList {
                    if (e.fard) add(strings.fard)
                    if (e.sunnahBefore) add(strings.sunnahBefore)
                    if (e.sunnahAfter) add(strings.sunnahAfter)
                    if (e.jamaat) add(strings.jamaat)
                    if (e.witr) add(strings.witr)
                    if (e.qada) add(strings.qada)
                    if (e.postDhikr) add(strings.postPrayerDhikr)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.prayerName(key), style = MaterialTheme.typography.titleSmall, color = colors.text)
                    Text(
                        text = if (tags.isEmpty()) "—" else tags.joinToString(", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (e.fard) colors.accent else colors.text3,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f).padding(start = 12.dp)
                    )
                }
                HorizontalDivider(color = colors.line)
            }
            if (log.goodDeedDone || log.goodDeedNote.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(strings.goodDeedTitle, style = MaterialTheme.typography.labelMedium, color = colors.accent)
                Text(
                    text = log.goodDeedNote.ifBlank { strings.completedLabel },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.text
                )
            }
            if (log.reflectionMood != null || log.reflectionNote.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                val moodLabel = when (log.reflectionMood) {
                    ReflectionMood.ALHAMDULILLAH -> strings.moodAlhamdulillah
                    ReflectionMood.OKAY -> strings.moodOkay
                    ReflectionMood.HARD -> strings.moodHard
                    null -> ""
                }
                Text(
                    text = "${strings.reflectionTitle} ${if (moodLabel.isNotBlank()) "• $moodLabel" else ""}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.gold
                )
                if (log.reflectionNote.isNotBlank()) {
                    Text(log.reflectionNote, style = MaterialTheme.typography.bodyMedium, color = colors.text)
                }
            }
        }
    }
}
