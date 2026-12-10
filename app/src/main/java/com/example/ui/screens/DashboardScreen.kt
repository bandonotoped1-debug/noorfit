package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FastingType
import com.example.data.PrayerWindow
import com.example.domain.HydrationAndPlanEngine
import com.example.domain.PrayerAndHijriEngine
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
fun DashboardScreen(
    state: NoorFitDashboardState,
    onQuickWater: (Int, PrayerWindow) -> Unit,
    onToggleFasting: (Boolean, FastingType) -> Unit,
    onToggleSunnahHabit: (String) -> Unit,
    onNavigateToHydration: () -> Unit,
    onNavigateToCalculators: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    modifier: Modifier = Modifier
) {
    val waterTarget = state.profile.dailyWaterTargetMl.toInt().coerceAtLeast(1000)
    val waterProgress = (state.todayWaterMl.toFloat() / waterTarget).coerceIn(0f, 1f)
    val calProgress = (state.todayDailyLog.caloriesConsumed.toFloat() / state.metrics.targetCalories.coerceAtLeast(1)).coerceIn(0f, 1f)
    val woTotal = state.workoutPlan.size.coerceAtLeast(1)
    val woProgress = (state.todayDailyLog.completedWorkoutIds.size.toFloat() / woTotal).coerceIn(0f, 1f)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hero Prayer & Hijri Banner Card
            item {
                LuxuryGlassCard(highlightGold = true, contentPadding = 0.dp) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_wellness),
                            contentDescription = "Latar masjid futuristik NoorFit",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            ObsidianVoid.copy(alpha = 0.94f),
                                            ObsidianVoid.copy(alpha = 0.72f),
                                            ObsidianVoid.copy(alpha = 0.45f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Assalamu'alaikum, ${state.profile.displayName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PearlText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = state.schedule.hijri.formatted,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = LuminousGold
                                    )
                                }
                                Surface(
                                    color = ObsidianElevated.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = "Kota jadwal sholat",
                                            tint = LuminousGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = state.schedule.cityName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PearlText
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = "Sholat Berikutnya: ${state.schedule.nextPrayer.label}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSilver
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = state.schedule.nextPrayer.formattedTime,
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = LuminousGold
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Surface(
                                            color = EmeraldNoor.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = "dalam ${PrayerAndHijriEngine.formatCountdown(state.schedule.minutesToNextPrayer)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = EmeraldNoor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                if (state.schedule.hijri.recommendedFasting != FastingType.NONE) {
                                    Surface(
                                        color = AmberSahur.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, AmberSahur.copy(alpha = 0.55f))
                                    ) {
                                        Text(
                                            text = state.schedule.hijri.recommendedReason,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AmberSahur,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Horizontal Prayer Times Strip (with Sahur/Imsak & Maghrib Berbuka highlights)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.schedule.allEntries.forEach { entry ->
                        val isNext = entry.id == state.schedule.nextPrayer.id
                        Surface(
                            color = if (isNext) LuxuryGold.copy(alpha = 0.18f) else ObsidianElevated.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isNext -> LuminousGold
                                    entry.isFastingAnchor -> AmberSahur.copy(alpha = 0.45f)
                                    else -> ObsidianBorder
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = entry.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isNext) LuminousGold else MutedSilver,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = entry.formattedTime,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PearlText
                                )
                            }
                        }
                    }
                }
            }

            // 3. Glowing Circular Progress Rings for Core Health Metrics
            item {
                SectionHeader(
                    title = "Ringkasan Vitalitas",
                    subtitle = "Indikator bercahaya real-time untuk kesehatan jasmani & ibadah"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LuxuryGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        GlowingCircularMetricIndicator(
                            progress = state.wellnessScore / 100f,
                            valueText = "${state.wellnessScore}",
                            unitText = "/100",
                            label = "Skor Afiyah",
                            accentColor = LuxuryGold,
                            secondaryColor = LuminousGold,
                            size = 132.dp,
                            transitionStyle = state.transitionStyle
                        )
                        GlowingCircularMetricIndicator(
                            progress = waterProgress,
                            valueText = "${state.todayWaterMl}",
                            unitText = "/${waterTarget} ml",
                            label = "Hidrasi",
                            accentColor = SapphireHydration,
                            secondaryColor = EmeraldNoor,
                            size = 132.dp,
                            transitionStyle = state.transitionStyle,
                            modifier = Modifier.clickable { onNavigateToHydration() }
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        GlowingCircularMetricIndicator(
                            progress = calProgress,
                            valueText = "${state.todayDailyLog.caloriesConsumed}",
                            unitText = "/${state.metrics.targetCalories} kkal",
                            label = "Nutrisi",
                            accentColor = AmberSahur,
                            secondaryColor = LuminousGold,
                            size = 118.dp,
                            transitionStyle = state.transitionStyle,
                            modifier = Modifier.clickable { onNavigateToNutrition() }
                        )
                        GlowingCircularMetricIndicator(
                            progress = woProgress,
                            valueText = "${state.todayDailyLog.workoutMinutes}",
                            unitText = "menit",
                            label = "Olahraga",
                            accentColor = EmeraldNoor,
                            secondaryColor = SapphireHydration,
                            size = 118.dp,
                            transitionStyle = state.transitionStyle,
                            modifier = Modifier.clickable { onNavigateToNutrition() }
                        )
                        val bmiNorm = ((state.metrics.bmi - 15.0) / 20.0).toFloat().coerceIn(0.15f, 1f)
                        GlowingCircularMetricIndicator(
                            progress = bmiNorm,
                            valueText = String.format("%.1f", state.metrics.bmi),
                            unitText = state.metrics.bmiCategory.split(" ").first(),
                            label = "BMI",
                            accentColor = RoseVitality,
                            secondaryColor = LuxuryGold,
                            size = 118.dp,
                            transitionStyle = state.transitionStyle,
                            modifier = Modifier.clickable { onNavigateToCalculators() }
                        )
                    }
                }
            }

            // 4. Quick Fasting & Hydration Sync Card
            item {
                LuxuryGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (state.profile.fastingActive) AmberSahur.copy(alpha = 0.2f)
                                        else SapphireHydration.copy(alpha = 0.16f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (state.profile.fastingActive) Icons.Default.NightsStay else Icons.Default.WbSunny,
                                    contentDescription = "Status puasa",
                                    tint = if (state.profile.fastingActive) AmberSahur else SapphireHydration
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (state.profile.fastingActive) {
                                        FastingType.fromRaw(state.profile.fastingType).labelId
                                    } else "Mode Hari Biasa",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PearlText
                                )
                                Text(
                                    text = if (state.profile.fastingActive) {
                                        "Sahur hingga ${state.schedule.imsak.formattedTime} • Buka ${state.schedule.maghrib.formattedTime}"
                                    } else {
                                        "Hidrasi & nutrisi terdistribusi di jeda 5 waktu sholat"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSilver
                                )
                            }
                        }
                        Switch(
                            checked = state.profile.fastingActive,
                            onCheckedChange = { checked ->
                                val rec = state.schedule.hijri.recommendedFasting
                                val nextType = if (checked) {
                                    if (rec != FastingType.NONE) rec else FastingType.SENIN_KAMIS
                                } else FastingType.NONE
                                onToggleFasting(checked, nextType)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianVoid,
                                checkedTrackColor = LuxuryGold
                            ),
                            modifier = Modifier.testTag("dashboard_fasting_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Catat Minum Cepat (${state.schedule.currentWindow.labelId})",
                        style = MaterialTheme.typography.labelLarge,
                        color = LuminousGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onQuickWater(250, state.schedule.currentWindow) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SapphireHydration.copy(alpha = 0.22f),
                                contentColor = SapphireHydration
                            ),
                            border = BorderStroke(1.dp, SapphireHydration.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_water_250")
                        ) {
                            Icon(Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+250 ml", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { onQuickWater(500, state.schedule.currentWindow) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LuxuryGold,
                                contentColor = ObsidianVoid
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_water_500")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+500 ml", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // 5. Daily Recommendations & Action Shortcuts
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LuxuryGlassCard(
                        onClick = onNavigateToNutrition,
                        modifier = Modifier.weight(1f),
                        contentPadding = 14.dp
                    ) {
                        Icon(
                            Icons.Default.Restaurant,
                            contentDescription = "Rencana Nutrisi",
                            tint = AmberSahur
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Nutrisi Harian", style = MaterialTheme.typography.titleSmall, color = PearlText)
                        Text(
                            "${state.metrics.targetCalories} kkal • P ${state.metrics.proteinGrams}g",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                    }
                    LuxuryGlassCard(
                        onClick = onNavigateToNutrition,
                        modifier = Modifier.weight(1f),
                        contentPadding = 14.dp
                    ) {
                        Icon(
                            Icons.Default.DirectionsRun,
                            contentDescription = "Rencana Olahraga",
                            tint = EmeraldNoor
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Olahraga Terjadwal", style = MaterialTheme.typography.titleSmall, color = PearlText)
                        Text(
                            "${state.todayDailyLog.completedWorkoutIds.size}/${state.workoutPlan.size} sesi selesai",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                    }
                }
            }

            // 6. Sunnah Daily Wellness Checklist
            item {
                SectionHeader(
                    title = "Amalan Sehat Sunnah",
                    subtitle = "Kebiasaan terkurasi untuk kebugaran fisik & ketenangan hati"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LuxuryGlassCard {
                    HydrationAndPlanEngine.sunnahHabits.forEachIndexed { index, habit ->
                        val checked = state.todayDailyLog.completedSunnahIds.contains(habit.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onToggleSunnahHabit(habit.id) }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                                .testTag("sunnah_habit_${habit.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = if (checked) "Selesai" else "Belum selesai",
                                tint = if (checked) LuxuryGold else MutedSilver,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = habit.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (checked) LuminousGold else PearlText
                                )
                                Text(
                                    text = "${habit.timeHint} • ${habit.benefit}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSilver
                                )
                            }
                        }
                        if (index < HydrationAndPlanEngine.sunnahHabits.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(ObsidianBorder.copy(alpha = 0.5f))
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
