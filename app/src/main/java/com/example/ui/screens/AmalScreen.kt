package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.QuotesAndAdhkarCorpus
import com.example.domain.AmalCategory
import com.example.domain.AppLanguage
import com.example.domain.DhikrItem
import com.example.domain.FavoriteType
import com.example.domain.Formatters
import com.example.domain.HijriCalendarEngine
import com.example.domain.NaflItem
import com.example.ui.components.Pill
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

@Composable
fun AmalScreen(
    state: SabeelUiState,
    viewModel: SabeelViewModel,
    contentPadding: PaddingValues
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val context = LocalContext.current

    var category by rememberSaveable { mutableStateOf(AmalCategory.MORNING) }
    var expandedDhikrId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCustomNaflDialog by remember { mutableStateOf(false) }

    val activeDhikrList = when (category) {
        AmalCategory.MORNING -> QuotesAndAdhkarCorpus.morningAdhkar
        AmalCategory.EVENING -> QuotesAndAdhkarCorpus.eveningAdhkar
        AmalCategory.AFTER_PRAYER -> QuotesAndAdhkarCorpus.afterPrayerAdhkar
        AmalCategory.NAFL -> emptyList()
    }

    val completedCount = if (category == AmalCategory.NAFL) {
        state.todayLog.naflCompleted.size
    } else {
        activeDhikrList.count { (state.todayLog.dhikrCounts[it.id] ?: 0) >= it.targetCount }
    }
    val totalCount = if (category == AmalCategory.NAFL) QuotesAndAdhkarCorpus.naflActs.size else activeDhikrList.size
    val ratio = if (totalCount == 0) 0f else (completedCount.toFloat() / totalCount).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("amal_screen"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "amal_header") {
            SectionHeader(
                title = strings.tabAmal,
                trailing = {
                    Pill(
                        text = "${Formatters.formatNumber(completedCount, lang)} / ${Formatters.formatNumber(totalCount, lang)}",
                        containerColor = colors.accentSoft,
                        contentColor = colors.accent
                    )
                }
            )
        }

        item(key = "amal_segment") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SegmentedControl(
                    options = AmalCategory.entries,
                    selected = category,
                    labelOf = {
                        when (it) {
                            AmalCategory.MORNING -> strings.amalMorning
                            AmalCategory.EVENING -> strings.amalEvening
                            AmalCategory.AFTER_PRAYER -> strings.amalAfterPrayer
                            AmalCategory.NAFL -> strings.amalNafl
                        }
                    },
                    onSelect = { category = it },
                    testTagPrefix = "amal_tab"
                )
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = if (category == AmalCategory.NAFL) colors.gold else colors.accent,
                    trackColor = colors.surface2
                )
            }
        }

        if (category != AmalCategory.NAFL) {
            items(activeDhikrList, key = { it.id }) { dhikr ->
                val count = state.todayLog.dhikrCounts[dhikr.id] ?: 0
                val isFav = state.favorites.any { it.id == dhikr.id }
                DhikrRowCard(
                    dhikr = dhikr,
                    count = count,
                    expanded = expandedDhikrId == dhikr.id,
                    showTransliteration = state.settings.showTransliteration,
                    isFavorite = isFav,
                    onToggleExpand = {
                        expandedDhikrId = if (expandedDhikrId == dhikr.id) null else dhikr.id
                    },
                    onTapCount = {
                        val willComplete = count + 1 == dhikr.targetCount
                        viewModel.incrementDhikr(dhikr.id, dhikr.targetCount)
                        if (willComplete) {
                            SabeelHaptics.doublePulse(context, state.settings.hapticEnabled)
                        } else {
                            SabeelHaptics.tick(context, state.settings.hapticEnabled)
                        }
                    },
                    onReset = {
                        SabeelHaptics.tick(context, state.settings.hapticEnabled)
                        viewModel.resetDhikr(dhikr.id)
                    },
                    onToggleFavorite = {
                        SabeelHaptics.tick(context, state.settings.hapticEnabled)
                        viewModel.toggleFavorite(dhikr.id, FavoriteType.DHIKR)
                    }
                )
            }
        } else {
            item(key = "nafl_bonus_notice") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.goldSoft
                ) {
                    Text(
                        text = strings.bonusNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.text,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            // Optional Nafl Fasting outside Ramadan (Mon/Thu or Ayyam al-Bid)
            if (!state.hijriDate.isRamadan) {
                item(key = "nafl_fasting") {
                    val isAyyam = state.hijriDate.isAyyamAlBid
                    val isMonThu = HijriCalendarEngine.isMondayOrThursday(state.today)
                    val subtitle = when {
                        isAyyam -> strings.ayyamAlBidHint
                        isMonThu -> strings.monThuFastHint
                        else -> strings.naflFastingHint
                    }
                    SabeelCard(
                        containerColor = if (isAyyam || isMonThu) colors.goldSoft else colors.surface,
                        borderColor = if (isAyyam || isMonThu) colors.gold.copy(alpha = 0.35f) else colors.line
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SabeelCheckbox(
                                checked = state.todayLog.naflFasted,
                                onCheckedChange = {
                                    SabeelHaptics.tick(context, state.settings.hapticEnabled)
                                    viewModel.setNaflFasted(it)
                                },
                                contentDesc = strings.naflFastingTitle,
                                accentColor = colors.gold
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.naflFastingTitle, style = MaterialTheme.typography.titleSmall, color = colors.text)
                                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.text2)
                            }
                            Icon(Icons.Outlined.NightsStay, contentDescription = null, tint = colors.gold, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            items(QuotesAndAdhkarCorpus.naflActs, key = { it.id }) { nafl ->
                val done = nafl.id in state.todayLog.naflCompleted
                NaflRowCard(
                    item = nafl,
                    customTitle = state.settings.customNaflTitle,
                    checked = done,
                    onToggle = {
                        SabeelHaptics.tick(context, state.settings.hapticEnabled)
                        viewModel.toggleNafl(nafl.id)
                    },
                    onEditCustom = { showCustomNaflDialog = true }
                )
            }
        }
    }

    if (showCustomNaflDialog) {
        var text by remember { mutableStateOf(state.settings.customNaflTitle) }
        AlertDialog(
            onDismissRequest = { showCustomNaflDialog = false },
            containerColor = colors.surface,
            title = { Text(strings.customNaflLabel, color = colors.text) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text(strings.customNaflPlaceholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateSettings(immediate = true) { it.copy(customNaflTitle = text.trim()) }
                        showCustomNaflDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text(strings.save, color = colors.onAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomNaflDialog = false }) {
                    Text(strings.cancel, color = colors.text2)
                }
            }
        )
    }
}

@Composable
private fun DhikrRowCard(
    dhikr: DhikrItem,
    count: Int,
    expanded: Boolean,
    showTransliteration: Boolean,
    isFavorite: Boolean,
    onToggleExpand: () -> Unit,
    onTapCount: () -> Unit,
    onReset: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current
    val isCompleted = count >= dhikr.targetCount

    SabeelCard(
        modifier = Modifier.testTag("dhikr_card_${dhikr.id}"),
        borderColor = if (isCompleted) colors.accent.copy(alpha = 0.40f) else colors.line
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (lang == AppLanguage.BN) dhikr.titleBn else dhikr.titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isCompleted) colors.accent else colors.text
                )
                Text(
                    text = if (lang == AppLanguage.BN) dhikr.referenceBn else dhikr.referenceEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.gold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = strings.favorite,
                        tint = if (isFavorite) colors.gold else colors.text3
                    )
                }
                IconButton(onClick = onToggleExpand) {
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = strings.meaningLabel,
                        tint = colors.text2
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = dhikr.arabic,
                style = ArabicDisplayStyle,
                color = colors.text,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (showTransliteration) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = dhikr.transliteration,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = colors.text2
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(220)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(180)) + fadeOut(tween(160))
        ) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                HorizontalDivider(color = colors.line)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.meaningLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.text3
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (lang == AppLanguage.BN) dhikr.meaningBn else dhikr.meaningEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.text2
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onTapCount,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("dhikr_counter_${dhikr.id}"),
                shape = RoundedCornerShape(99.dp),
                color = if (isCompleted) colors.accent else colors.accentSoft,
                border = if (isCompleted) null else BorderStroke(1.dp, colors.accent.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = strings.completedLabel,
                            tint = colors.onAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "+${Formatters.formatNumber(count, lang)}/${Formatters.formatNumber(dhikr.targetCount, lang)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isCompleted) colors.onAccent else colors.accent
                    )
                }
            }

            if (count > 0) {
                IconButton(onClick = onReset) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = strings.resetCounter,
                        tint = colors.text3
                    )
                }
            }
        }
    }
}

@Composable
private fun NaflRowCard(
    item: NaflItem,
    customTitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    onEditCustom: () -> Unit
) {
    val colors = LocalSabeelColors.current
    val lang = LocalSabeelLanguage.current
    val title = if (item.isCustom && customTitle.isNotBlank()) {
        customTitle
    } else if (lang == AppLanguage.BN) {
        item.titleBn
    } else {
        item.titleEn
    }
    val subtitle = if (lang == AppLanguage.BN) item.subtitleBn else item.subtitleEn
    val ref = if (lang == AppLanguage.BN) item.referenceBn else item.referenceEn

    SabeelCard(
        modifier = Modifier.testTag("nafl_card_${item.id}"),
        onClick = onToggle
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SabeelCheckbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                contentDesc = title,
                accentColor = colors.gold
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = colors.text)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = colors.text2)
                Spacer(Modifier.height(2.dp))
                Text(text = ref, style = MaterialTheme.typography.labelSmall, color = colors.gold)
            }
            if (item.isCustom) {
                IconButton(onClick = onEditCustom) {
                    Icon(Icons.Outlined.Edit, contentDescription = title, tint = colors.accent)
                }
            }
        }
    }
}
