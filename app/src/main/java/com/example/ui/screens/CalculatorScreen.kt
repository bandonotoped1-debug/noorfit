package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ActivityLevel
import com.example.data.FitnessGoal
import com.example.data.Gender
import com.example.domain.HealthCalculatorEngine
import com.example.ui.NoorFitDashboardState
import com.example.ui.components.GlowingCircularMetricIndicator
import com.example.ui.components.LuxuryGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberSahur
import com.example.ui.theme.EmeraldNoor
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PearlText
import com.example.ui.theme.RoseVitality
import com.example.ui.theme.SapphireHydration
import kotlin.math.roundToInt

@Composable
fun CalculatorScreen(
    state: NoorFitDashboardState,
    isSaving: Boolean,
    onSaveBiometrics: (
        Gender, Int, Double, Double, Double, Double, Double, ActivityLevel, FitnessGoal
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var gender by remember { mutableStateOf(Gender.fromRaw(state.profile.gender)) }
    var age by remember { mutableIntStateOf(state.profile.age.toInt()) }
    var heightCm by remember { mutableDoubleStateOf(state.profile.heightCm) }
    var weightKg by remember { mutableDoubleStateOf(state.profile.weightKg) }
    var neckCm by remember { mutableDoubleStateOf(state.profile.neckCm) }
    var waistCm by remember { mutableDoubleStateOf(state.profile.waistCm) }
    var hipCm by remember { mutableDoubleStateOf(state.profile.hipCm) }
    var activity by remember { mutableStateOf(ActivityLevel.fromRaw(state.profile.activityLevel)) }
    var goal by remember { mutableStateOf(FitnessGoal.fromRaw(state.profile.fitnessGoal)) }

    LaunchedEffect(state.profile.userId, state.profile.updatedAt) {
        gender = Gender.fromRaw(state.profile.gender)
        age = state.profile.age.toInt()
        heightCm = state.profile.heightCm
        weightKg = state.profile.weightKg
        neckCm = state.profile.neckCm
        waistCm = state.profile.waistCm
        hipCm = state.profile.hipCm
        activity = ActivityLevel.fromRaw(state.profile.activityLevel)
        goal = FitnessGoal.fromRaw(state.profile.fitnessGoal)
    }

    val liveProfile = state.profile.copy(
        gender = gender.name,
        age = age.toLong(),
        heightCm = heightCm,
        weightKg = weightKg,
        neckCm = neckCm,
        waistCm = waistCm,
        hipCm = hipCm,
        activityLevel = activity.name,
        fitnessGoal = goal.name
    )
    val liveMetrics = remember(liveProfile) {
        HealthCalculatorEngine.calculateAll(liveProfile)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SectionHeader(
                    title = "Kalkulator Biometrik",
                    subtitle = "Analisis BMI, BMR, TDEE, Lemak Tubuh, Berat Ideal & WHtR secara real-time"
                )
            }

            // Live Glowing Gauges Preview
            item {
                LuxuryGlassCard(highlightGold = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        GlowingCircularMetricIndicator(
                            progress = ((liveMetrics.bmi - 14.0) / 22.0).toFloat().coerceIn(0.1f, 1f),
                            valueText = String.format("%.1f", liveMetrics.bmi),
                            unitText = "BMI",
                            label = liveMetrics.bmiCategory,
                            accentColor = LuxuryGold,
                            secondaryColor = LuminousGold,
                            size = 118.dp,
                            transitionStyle = state.transitionStyle
                        )
                        GlowingCircularMetricIndicator(
                            progress = (liveMetrics.bodyFatPercent / 45.0).toFloat().coerceIn(0.1f, 1f),
                            valueText = String.format("%.1f%%", liveMetrics.bodyFatPercent),
                            unitText = "Lemak",
                            label = liveMetrics.bodyFatCategory,
                            accentColor = RoseVitality,
                            secondaryColor = AmberSahur,
                            size = 118.dp,
                            transitionStyle = state.transitionStyle
                        )
                        GlowingCircularMetricIndicator(
                            progress = (liveMetrics.targetCalories / 3500f).coerceIn(0.1f, 1f),
                            valueText = "${liveMetrics.targetCalories}",
                            unitText = "kkal",
                            label = "Target Harian",
                            accentColor = EmeraldNoor,
                            secondaryColor = SapphireHydration,
                            size = 118.dp,
                            transitionStyle = state.transitionStyle
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = liveMetrics.bmiAdvice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PearlText
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Detail Metric Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricMiniPill(
                            title = "BMR (Istirahat)",
                            value = "${liveMetrics.bmr.roundToInt()} kkal",
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniPill(
                            title = "TDEE (Total)",
                            value = "${liveMetrics.tdee.roundToInt()} kkal",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricMiniPill(
                            title = "Berat Ideal",
                            value = "${String.format("%.1f", liveMetrics.idealWeightKg)} kg",
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniPill(
                            title = "Rasio Pinggang/Tinggi",
                            value = "${String.format("%.2f", liveMetrics.waistToHeightRatio)} (${liveMetrics.whtrStatus})",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricMiniPill(
                            title = "Massa Otot / Bebas Lemak",
                            value = "${String.format("%.1f", liveMetrics.leanMassKg)} kg",
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniPill(
                            title = "Rekomendasi Air Harian",
                            value = "${liveMetrics.recommendedWaterMl} ml",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Input Sliders & Controls
            item {
                LuxuryGlassCard {
                    Text("Parameter Tubuh", style = MaterialTheme.typography.titleMedium, color = LuminousGold)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Gender.entries.forEach { g ->
                            FilterChip(
                                selected = gender == g,
                                onClick = { gender = g },
                                label = { Text(g.labelId) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LuxuryGold,
                                    selectedLabelColor = ObsidianVoid
                                ),
                                modifier = Modifier.testTag("calc_gender_${g.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    BiometricSlider(
                        label = "Usia",
                        valueText = "$age tahun",
                        value = age.toFloat(),
                        range = 14f..85f,
                        onValueChange = { age = it.roundToInt() }
                    )
                    BiometricSlider(
                        label = "Tinggi Badan",
                        valueText = "${heightCm.roundToInt()} cm",
                        value = heightCm.toFloat(),
                        range = 135f..215f,
                        onValueChange = { heightCm = it.roundToInt().toDouble() }
                    )
                    BiometricSlider(
                        label = "Berat Badan",
                        valueText = "${String.format("%.1f", weightKg)} kg",
                        value = weightKg.toFloat(),
                        range = 35f..160f,
                        onValueChange = { weightKg = (it * 2).roundToInt() / 2.0 }
                    )
                    BiometricSlider(
                        label = "Lingkar Leher",
                        valueText = "${String.format("%.1f", neckCm)} cm",
                        value = neckCm.toFloat(),
                        range = 25f..55f,
                        onValueChange = { neckCm = (it * 2).roundToInt() / 2.0 }
                    )
                    BiometricSlider(
                        label = "Lingkar Pinggang",
                        valueText = "${String.format("%.1f", waistCm)} cm",
                        value = waistCm.toFloat(),
                        range = 50f..145f,
                        onValueChange = { waistCm = (it * 2).roundToInt() / 2.0 }
                    )
                    if (gender == Gender.FEMALE) {
                        BiometricSlider(
                            label = "Lingkar Pinggul",
                            valueText = "${String.format("%.1f", hipCm)} cm",
                            value = hipCm.toFloat(),
                            range = 60f..150f,
                            onValueChange = { hipCm = (it * 2).roundToInt() / 2.0 }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Tingkat Aktivitas", style = MaterialTheme.typography.titleSmall, color = LuminousGold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ActivityLevel.entries.forEach { lvl ->
                            val selected = activity == lvl
                            Surface(
                                onClick = { activity = lvl },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) LuxuryGold.copy(alpha = 0.16f) else ObsidianElevated,
                                border = BorderStroke(1.dp, if (selected) LuxuryGold else ObsidianBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(lvl.labelId, style = MaterialTheme.typography.titleSmall, color = if (selected) LuminousGold else PearlText)
                                    Text(lvl.descId, style = MaterialTheme.typography.bodyMedium, color = MutedSilver)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Tujuan Kebugaran", style = MaterialTheme.typography.titleSmall, color = LuminousGold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FitnessGoal.entries.forEach { g ->
                            val selected = goal == g
                            Surface(
                                onClick = { goal = g },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) LuxuryGold else ObsidianElevated,
                                border = BorderStroke(1.dp, if (selected) LuminousGold else ObsidianBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = g.labelId,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) ObsidianVoid else PearlText
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = {
                            onSaveBiometrics(
                                gender, age, heightCm, weightKg, neckCm, waistCm, hipCm, activity, goal
                            )
                        },
                        enabled = !isSaving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuxuryGold,
                            contentColor = ObsidianVoid
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_biometrics_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = ObsidianVoid,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Simpan Profil & Perbarui Rencana",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Snapshot History
            item {
                SectionHeader(
                    title = "Riwayat Pengukuran",
                    subtitle = "Rekam jejak komposisi tubuh tersimpan di cloud"
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (state.metricSnapshots.isEmpty()) {
                    LuxuryGlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MonitorWeight, contentDescription = null, tint = LuxuryGold)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Belum ada riwayat tersimpan. Tekan 'Simpan Profil & Perbarui Rencana' untuk mencatat snapshot pertama Anda.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSilver
                            )
                        }
                    }
                } else {
                    LuxuryGlassCard {
                        state.metricSnapshots.take(5).forEachIndexed { idx, snap ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${String.format("%.1f", snap.weightKg)} kg • BMI ${String.format("%.1f", snap.bmi)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PearlText
                                    )
                                    Text(
                                        text = "Lemak ${String.format("%.1f", snap.bodyFatPercent)}% • TDEE ${snap.tdee.roundToInt()} kkal",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSilver
                                    )
                                }
                                Text(
                                    text = "#${state.metricSnapshots.size - idx}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LuminousGold
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MetricMiniPill(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ObsidianElevated,
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = MutedSilver)
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = value, style = MaterialTheme.typography.titleSmall, color = LuminousGold)
        }
    }
}

@Composable
private fun BiometricSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge, color = PearlText)
            Text(text = valueText, style = MaterialTheme.typography.titleSmall, color = LuminousGold)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = LuminousGold,
                activeTrackColor = LuxuryGold,
                inactiveTrackColor = ObsidianBorder
            )
        )
    }
}
