package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.QuotesAndAdhkarCorpus
import com.example.domain.AppLanguage
import com.example.domain.AsrMadhab
import com.example.domain.PrayerCalculationMethod
import com.example.ui.components.GeometricPatternBackground
import com.example.ui.components.Pill
import com.example.ui.components.SabeelCard
import com.example.ui.components.SegmentedControl
import com.example.ui.theme.LocalSabeelColors
import com.example.ui.theme.LocalSabeelLanguage
import com.example.ui.theme.LocalSabeelStrings
import com.example.ui.viewmodel.SabeelUiState
import com.example.ui.viewmodel.SabeelViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    state: SabeelUiState,
    viewModel: SabeelViewModel
) {
    val colors = LocalSabeelColors.current
    val strings = LocalSabeelStrings.current
    val lang = LocalSabeelLanguage.current

    var step by rememberSaveable { mutableIntStateOf(0) }
    var locationGranted by rememberSaveable { mutableStateOf(false) }
    var notifGranted by rememberSaveable { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        locationGranted = granted
        if (granted) viewModel.applyDeviceCoarseLocation()
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
    }

    GeometricPatternBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top bar: step indicator + Skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(3) { idx ->
                            Box(
                                modifier = Modifier
                                    .width(if (idx == step) 28.dp else 8.dp)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(if (idx <= step) colors.accent else colors.line)
                            )
                        }
                    }
                    TextButton(
                        onClick = { viewModel.completeOnboarding() },
                        modifier = Modifier.testTag("onboarding_skip_btn")
                    ) {
                        Text(strings.onboardingSkip, color = colors.text2)
                    }
                }

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 20.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    val icon = when (step) {
                        0 -> Icons.Outlined.Language
                        1 -> Icons.Outlined.LocationOn
                        else -> Icons.Outlined.Notifications
                    }
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(colors.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.height(18.dp))

                    when (step) {
                        0 -> {
                            Text(strings.onboardingStep1Title, style = MaterialTheme.typography.headlineMedium, color = colors.text)
                            Spacer(Modifier.height(8.dp))
                            Text(strings.onboardingStep1Body, style = MaterialTheme.typography.bodyLarge, color = colors.text2)
                            Spacer(Modifier.height(20.dp))
                            SabeelCard {
                                Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall, color = colors.text)
                                Spacer(Modifier.height(12.dp))
                                SegmentedControl(
                                    options = listOf(AppLanguage.BN, AppLanguage.EN),
                                    selected = state.settings.language,
                                    labelOf = { if (it == AppLanguage.BN) "বাংলা (ডিফল্ট)" else "English" },
                                    onSelect = { chosen ->
                                        viewModel.updateSettings(immediate = true) { it.copy(language = chosen) }
                                    },
                                    testTagPrefix = "onboarding_lang"
                                )
                            }
                        }

                        1 -> {
                            Text(strings.onboardingStep2Title, style = MaterialTheme.typography.headlineMedium, color = colors.text)
                            Spacer(Modifier.height(8.dp))
                            Text(strings.onboardingStep2Body, style = MaterialTheme.typography.bodyLarge, color = colors.text2)
                            Spacer(Modifier.height(16.dp))
                            SabeelCard {
                                OutlinedButton(
                                    onClick = { locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp),
                                    shape = RoundedCornerShape(99.dp),
                                    border = BorderStroke(1.dp, colors.accent)
                                ) {
                                    Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (locationGranted) strings.permissionGranted else strings.grantLocationPermission,
                                        color = colors.accent
                                    )
                                }
                                Spacer(Modifier.height(14.dp))
                                Text(strings.chooseCity, style = MaterialTheme.typography.labelMedium, color = colors.text2)
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    QuotesAndAdhkarCorpus.presetCities.take(10).forEach { city ->
                                        val active = state.settings.cityId == city.id
                                        Pill(
                                            text = if (lang == AppLanguage.BN) city.nameBn else city.nameEn,
                                            containerColor = if (active) colors.accent else colors.surface2,
                                            contentColor = if (active) colors.onAccent else colors.text,
                                            onClick = { viewModel.selectCity(city) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                Text(strings.asrMadhabLabel, style = MaterialTheme.typography.labelMedium, color = colors.text2)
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
                                    onSelect = { m -> viewModel.updateSettings(immediate = true) { it.copy(asrMadhab = m) } }
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = strings.methodName(state.settings.calculationMethod, lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.gold
                                )
                            }
                        }

                        else -> {
                            Text(strings.onboardingStep3Title, style = MaterialTheme.typography.headlineMedium, color = colors.text)
                            Spacer(Modifier.height(8.dp))
                            Text(strings.onboardingStep3Body, style = MaterialTheme.typography.bodyLarge, color = colors.text2)
                            Spacer(Modifier.height(18.dp))
                            SabeelCard {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    Button(
                                        onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("onboarding_notif_btn"),
                                        shape = RoundedCornerShape(99.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                                    ) {
                                        Text(
                                            text = if (notifGranted) strings.permissionGranted else strings.grantNotificationPermission,
                                            color = colors.onAccent
                                        )
                                    }
                                    Spacer(Modifier.height(12.dp))
                                }
                                Text(strings.reminderHonestNoteBody, style = MaterialTheme.typography.bodySmall, color = colors.text2)
                            }
                        }
                    }
                }

                // Bottom navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step-- },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Text(strings.onboardingBack, color = colors.text)
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }

                    Button(
                        onClick = {
                            if (step < 2) step++ else viewModel.completeOnboarding()
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("onboarding_primary_btn"),
                        shape = RoundedCornerShape(99.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                    ) {
                        Text(
                            text = if (step < 2) strings.onboardingNext else strings.onboardingStart,
                            color = colors.onAccent,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }
        }
    }
}
