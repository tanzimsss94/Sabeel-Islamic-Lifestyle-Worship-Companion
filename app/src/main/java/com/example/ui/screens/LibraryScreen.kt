package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.QuotesAndAdhkarCorpus
import com.example.domain.AppLanguage
import com.example.domain.FavoriteRecord
import com.example.domain.Formatters
import com.example.domain.QadaKey
import com.example.domain.QuranLog
import com.example.ui.components.EmptyState
import com.example.ui.components.Pill
import com.example.ui.components.SabeelCard
import com.example.ui.components.SabeelHaptics
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedControl
import com.example.ui.theme.ArabicDisplayStyle
import com.example.ui.theme.LocalSabeelColors
import com.example.ui.theme.LocalSabeelLanguage
import com.example.ui.theme.LocalSabeelStrings
import com.example.ui.viewmodel.SabeelUiState
import com.example.ui.viewmodel.SabeelViewModel
import kotlin.math.ceil

@Composable
fun LibraryScreen(
    state: SabeelUiState,
    viewModel: SabeelViewModel,
    contentPadding: PaddingValues
) {
    val strings = LocalSabeelStrings.current
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0=Favorites, 1=Quran, 2=Qada
    var favSearch by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("library_screen"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "lib_header") {
            SectionHeader(title = strings.tabLibrary)
        }

        item(key = "lib_segment") {
            SegmentedControl(
                options = listOf(0, 1, 2),
                selected = subTab,
                labelOf = {
                    when (it) {
                        0 -> strings.subTabFavorites
                        1 -> strings.subTabQuran
                        else -> strings.subTabQada
                    }
                },
                onSelect = { subTab = it },
                testTagPrefix = "library_tab"
            )
        }

        when (subTab) {
            0 -> {
                item(key = "fav_search") {
                    if (state.favorites.isNotEmpty()) {
                        val colors = LocalSabeelColors.current
                        OutlinedTextField(
                            value = favSearch,
                            onValueChange = { favSearch = it },
                            placeholder = { Text(strings.searchPlaceholder, style = MaterialTheme.typography.bodySmall) },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = colors.text2) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accent,
                                unfocusedBorderColor = colors.line,
                                focusedContainerColor = colors.surface,
                                unfocusedContainerColor = colors.surface
                            )
                        )
                    }
                }

                val filtered = state.favorites.filter { fav ->
                    if (favSearch.isBlank()) true
                    else {
                        val q = favSearch.trim().lowercase()
                        val rel = QuotesAndAdhkarCorpus.findReligiousItem(fav.id)
                        val dh = QuotesAndAdhkarCorpus.findDhikrItem(fav.id)
                        (rel != null && "${rel.translationBn} ${rel.translationEn} ${rel.referenceBn} ${rel.referenceEn}".lowercase().contains(q)) ||
                            (dh != null && "${dh.titleBn} ${dh.titleEn} ${dh.meaningBn} ${dh.meaningEn}".lowercase().contains(q))
                    }
                }

                if (filtered.isEmpty()) {
                    item(key = "fav_empty") {
                        SabeelCard {
                            EmptyState(
                                icon = Icons.Outlined.BookmarkBorder,
                                title = if (favSearch.isBlank()) strings.favoritesEmptyTitle else strings.searchEmptyTitle,
                                description = if (favSearch.isBlank()) strings.favoritesEmptyDesc else strings.searchEmptyDesc
                            )
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { fav ->
                        FavoriteItemCard(
                            record = fav,
                            onRemove = { viewModel.toggleFavorite(fav.id, fav.type) }
                        )
                    }
                }
            }

            1 -> {
                item(key = "quran_tracker") {
                    QuranTrackerSection(state = state, viewModel = viewModel)
                }
            }

            else -> {
                item(key = "qada_tracker") {
                    QadaTrackerSection(state = state, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun FavoriteItemCard(
    record: FavoriteRecord,
    onRemove: () -> Unit
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current

    val religious = QuotesAndAdhkarCorpus.findReligiousItem(record.id)
    val dhikr = QuotesAndAdhkarCorpus.findDhikrItem(record.id)

    SabeelCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val badge = when {
                religious != null && lang == AppLanguage.BN -> religious.referenceBn
                religious != null -> religious.referenceEn
                dhikr != null && lang == AppLanguage.BN -> dhikr.titleBn
                dhikr != null -> dhikr.titleEn
                else -> record.type.id
            }
            Text(
                text = badge,
                style = MaterialTheme.typography.titleSmall,
                color = colors.gold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onRemove) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.removeFavorite, tint = colors.text3)
            }
        }
        val arabic = religious?.arabic ?: dhikr?.arabic.orEmpty()
        if (arabic.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = arabic,
                    style = ArabicDisplayStyle,
                    color = colors.text,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        val body = when {
            religious != null && lang == AppLanguage.BN -> religious.translationBn
            religious != null -> religious.translationEn
            dhikr != null && lang == AppLanguage.BN -> dhikr.meaningBn
            dhikr != null -> dhikr.meaningEn
            else -> ""
        }
        Text(text = body, style = MaterialTheme.typography.bodyMedium, color = colors.text2)
    }
}

@Composable
private fun QuranTrackerSection(
    state: SabeelUiState,
    viewModel: SabeelViewModel
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val context = LocalContext.current

    val todayQuran = state.quranLogs[state.today.toString()] ?: QuranLog(state.today.toString())
    val totalPages = state.quranLogs.values.sumOf { it.pagesRead }
    val khatamDays = state.settings.quran.khatamDaysGoal.coerceAtLeast(1)
    val totalGoalPages = state.settings.quran.totalPagesGoal.coerceAtLeast(1)
    val remainingPages = (totalGoalPages - totalPages).coerceAtLeast(0)
    val dailyNeeded = ceil(totalGoalPages.toDouble() / khatamDays).toInt().coerceAtLeast(1)
    val ratio = (totalPages.toFloat() / totalGoalPages).coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Daily Recitation Log
        SabeelCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                Text(strings.quranDailyLog, style = MaterialTheme.typography.titleMedium, color = colors.text)
            }
            Spacer(Modifier.height(14.dp))
            StepperRow(
                label = strings.pagesReadToday,
                valueText = Formatters.formatNumber(todayQuran.pagesRead, lang),
                onMinus = {
                    SabeelHaptics.tick(context, state.settings.hapticEnabled)
                    viewModel.logQuranToday(pagesDelta = -1)
                },
                onPlus = {
                    SabeelHaptics.tick(context, state.settings.hapticEnabled)
                    viewModel.logQuranToday(pagesDelta = 1)
                },
                tagPrefix = "quran_pages"
            )
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = colors.line)
            Spacer(Modifier.height(8.dp))
            StepperRow(
                label = strings.versesReadToday,
                valueText = Formatters.formatNumber(todayQuran.versesRead, lang),
                onMinus = {
                    SabeelHaptics.tick(context, state.settings.hapticEnabled)
                    viewModel.logQuranToday(versesDelta = -5)
                },
                onPlus = {
                    SabeelHaptics.tick(context, state.settings.hapticEnabled)
                    viewModel.logQuranToday(versesDelta = 5)
                },
                tagPrefix = "quran_verses"
            )
        }

        // Khatam Planner
        SabeelCard {
            Text(strings.khatamPlanner, style = MaterialTheme.typography.titleMedium, color = colors.text)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 30, 60, 90).forEach { days ->
                    val selected = khatamDays == days
                    Pill(
                        text = "${Formatters.formatNumber(days, lang)} ${strings.daysUnit}",
                        containerColor = if (selected) colors.accent else colors.surface2,
                        contentColor = if (selected) colors.onAccent else colors.text2,
                        onClick = { viewModel.updateKhatamGoalDays(days) }
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(strings.pagesPerDayNeeded, style = MaterialTheme.typography.bodySmall, color = colors.text2)
                Text(Formatters.formatNumber(dailyNeeded, lang), style = MaterialTheme.typography.titleSmall, color = colors.accent)
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(strings.totalPagesLogged, style = MaterialTheme.typography.bodySmall, color = colors.text2)
                Text(
                    text = "${Formatters.formatNumber(totalPages, lang)} / ${Formatters.formatNumber(totalGoalPages, lang)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.text
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = colors.accent,
                trackColor = colors.surface2
            )
            if (remainingPages > 0) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${strings.remaining}: ${Formatters.formatNumber(remainingPages, lang)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.text3
                )
            }
        }

        // Surah & Ayah Bookmark
        SabeelCard {
            Text(strings.bookmarkTitle, style = MaterialTheme.typography.titleMedium, color = colors.text)
            Spacer(Modifier.height(12.dp))
            StepperRow(
                label = strings.surahNumberLabel,
                valueText = Formatters.formatNumber(state.settings.quran.bookmarkSurahNumber, lang),
                onMinus = {
                    viewModel.updateQuranBookmark(
                        state.settings.quran.bookmarkSurahNumber - 1,
                        state.settings.quran.bookmarkAyahNumber
                    )
                },
                onPlus = {
                    viewModel.updateQuranBookmark(
                        state.settings.quran.bookmarkSurahNumber + 1,
                        state.settings.quran.bookmarkAyahNumber
                    )
                },
                tagPrefix = "quran_surah"
            )
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = colors.line)
            Spacer(Modifier.height(8.dp))
            StepperRow(
                label = strings.ayahNumberLabel,
                valueText = Formatters.formatNumber(state.settings.quran.bookmarkAyahNumber, lang),
                onMinus = {
                    viewModel.updateQuranBookmark(
                        state.settings.quran.bookmarkSurahNumber,
                        state.settings.quran.bookmarkAyahNumber - 1
                    )
                },
                onPlus = {
                    viewModel.updateQuranBookmark(
                        state.settings.quran.bookmarkSurahNumber,
                        state.settings.quran.bookmarkAyahNumber + 1
                    )
                },
                tagPrefix = "quran_ayah"
            )
        }
    }
}

@Composable
private fun QadaTrackerSection(
    state: SabeelUiState,
    viewModel: SabeelViewModel
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val context = LocalContext.current

    val qada = state.qadaState
    val todayCompleted = if (qada.lastCompletedDate == state.today.toString()) qada.completedToday else 0
    val goalRatio = (todayCompleted.toFloat() / qada.dailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Summary & Goal card
        SabeelCard(containerColor = colors.accentSoft) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.qadaBacklogTitle, style = MaterialTheme.typography.titleMedium, color = colors.text)
                    Text(strings.qadaBacklogSubtitle, style = MaterialTheme.typography.bodySmall, color = colors.text2)
                }
                Spacer(Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(strings.qadaTotalPending, style = MaterialTheme.typography.labelSmall, color = colors.text2)
                    Text(
                        text = Formatters.formatNumber(qada.totalPending, lang),
                        style = MaterialTheme.typography.displayMedium,
                        color = colors.accent
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            StepperRow(
                label = "${strings.qadaDailyGoal} (${Formatters.formatNumber(todayCompleted, lang)}/${Formatters.formatNumber(qada.dailyGoal, lang)})",
                valueText = Formatters.formatNumber(qada.dailyGoal, lang),
                onMinus = { viewModel.updateQadaDailyGoal(qada.dailyGoal - 1) },
                onPlus = { viewModel.updateQadaDailyGoal(qada.dailyGoal + 1) },
                tagPrefix = "qada_goal"
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { goalRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = colors.accent,
                trackColor = colors.surface
            )
        }

        // Per-prayer backlog list
        SabeelCard {
            QadaKey.entries.forEachIndexed { idx, key ->
                val count = qada.counts[key] ?: 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.qadaName(key), style = MaterialTheme.typography.titleSmall, color = colors.text)
                        Text(
                            text = Formatters.formatNumber(count, lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = if (count > 0) colors.accent else colors.text3
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (count > 0) {
                            Button(
                                onClick = {
                                    SabeelHaptics.tick(context, state.settings.hapticEnabled)
                                    viewModel.adjustQadaCount(key, -1)
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 44.dp)
                                    .testTag("qada_prayed_${key.id}"),
                                shape = RoundedCornerShape(99.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                            ) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.qadaPrayedOne, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Surface(
                            onClick = {
                                SabeelHaptics.tick(context, state.settings.hapticEnabled)
                                viewModel.adjustQadaCount(key, 1)
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("qada_add_${key.id}"),
                            shape = RoundedCornerShape(99.dp),
                            color = colors.surface2,
                            border = BorderStroke(1.dp, colors.line)
                        ) {
                            Icon(
                                Icons.Outlined.Add,
                                contentDescription = "+",
                                tint = colors.text,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
                if (idx < QadaKey.entries.lastIndex) {
                    HorizontalDivider(color = colors.line)
                }
            }
        }
    }
}

@Composable
fun StepperRow(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    tagPrefix: String
) {
    val colors = LocalSabeelColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.text,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onMinus,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("${tagPrefix}_minus"),
                shape = RoundedCornerShape(99.dp),
                color = colors.surface2,
                border = BorderStroke(1.dp, colors.line)
            ) {
                Icon(Icons.Outlined.Remove, contentDescription = "-", tint = colors.text, modifier = Modifier.padding(10.dp))
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium,
                color = colors.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.defaultMinSize(minWidth = 44.dp)
            )
            Surface(
                onClick = onPlus,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("${tagPrefix}_plus"),
                shape = RoundedCornerShape(99.dp),
                color = colors.surface2,
                border = BorderStroke(1.dp, colors.line)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "+", tint = colors.text, modifier = Modifier.padding(10.dp))
            }
        }
    }
}
