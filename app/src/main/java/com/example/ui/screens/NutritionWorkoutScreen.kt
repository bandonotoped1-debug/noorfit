package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FitnessGoal
import com.example.domain.MealPlanItem
import com.example.domain.WorkoutPlanItem
import com.example.ui.NoorFitDashboardState
import com.example.ui.components.GlowingCircularMetricIndicator
import com.example.ui.components.LuxuryGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SmoothTabTransition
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
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun NutritionWorkoutScreen(
    state: NoorFitDashboardState,
    onToggleMeal: (MealPlanItem) -> Unit,
    onToggleWorkout: (WorkoutPlanItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSegment by remember { mutableIntStateOf(0) } // 0 = Nutrisi, 1 = Olahraga
    var activeWorkoutId by remember { mutableStateOf<String?>(null) }
    var secondsElapsed by remember { mutableIntStateOf(0) }

    LaunchedEffect(activeWorkoutId) {
        if (activeWorkoutId != null) {
            while (true) {
                delay(1000L)
                secondsElapsed += 1
            }
        }
    }

    val goal = FitnessGoal.fromRaw(state.profile.fitnessGoal)
    val completedMeals = state.mealPlan.filter { state.todayDailyLog.completedMeals.contains(it.id) }
    val consumedProtein = completedMeals.sumOf { it.proteinG }
    val consumedCarbs = completedMeals.sumOf { it.carbsG }
    val consumedFat = completedMeals.sumOf { it.fatG }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeader(
                    title = "Nutrisi & Olahraga",
                    subtitle = "${goal.labelId} • ${if (state.profile.fastingActive) "Selaras Sahur & Berbuka" else "Selaras Waktu Sholat"}"
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Segmented Toggle
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf(
                            0 to Pair("Plan Nutrisi", Icons.Default.Restaurant),
                            1 to Pair("Plan Olahraga", Icons.Default.DirectionsRun)
                        ).forEach { (index, pair) ->
                            val selected = selectedSegment == index
                            Surface(
                                onClick = { selectedSegment = index },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) LuxuryGold else androidx.compose.ui.graphics.Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("plan_tab_$index")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = pair.second,
                                        contentDescription = null,
                                        tint = if (selected) ObsidianVoid else MutedSilver,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = pair.first,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) ObsidianVoid else PearlText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SmoothTabTransition(
                    targetState = selectedSegment,
                    transitionStyle = state.transitionStyle
                ) { segment ->
                    if (segment == 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            LuxuryGlassCard(highlightGold = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    GlowingCircularMetricIndicator(
                                        progress = (state.todayDailyLog.caloriesConsumed.toFloat() / state.metrics.targetCalories.coerceAtLeast(1)),
                                        valueText = "${state.todayDailyLog.caloriesConsumed}",
                                        unitText = "/${state.metrics.targetCalories}",
                                        label = "Kalori",
                                        accentColor = LuxuryGold,
                                        secondaryColor = LuminousGold,
                                        size = 110.dp,
                                        transitionStyle = state.transitionStyle
                                    )
                                    GlowingCircularMetricIndicator(
                                        progress = (consumedProtein.toFloat() / state.metrics.proteinGrams.coerceAtLeast(1)),
                                        valueText = "${consumedProtein}g",
                                        unitText = "/${state.metrics.proteinGrams}g",
                                        label = "Protein",
                                        accentColor = EmeraldNoor,
                                        secondaryColor = SapphireHydration,
                                        size = 100.dp,
                                        transitionStyle = state.transitionStyle
                                    )
                                    GlowingCircularMetricIndicator(
                                        progress = (consumedCarbs.toFloat() / state.metrics.carbsGrams.coerceAtLeast(1)),
                                        valueText = "${consumedCarbs}g",
                                        unitText = "/${state.metrics.carbsGrams}g",
                                        label = "Karbo",
                                        accentColor = AmberSahur,
                                        secondaryColor = LuminousGold,
                                        size = 100.dp,
                                        transitionStyle = state.transitionStyle
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Target Lemak Sehat: ${consumedFat}/${state.metrics.fatGrams}g (Zaitun, alpukat, ikan, kacang)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSilver
                                )
                            }

                            state.mealPlan.forEach { meal ->
                                val done = state.todayDailyLog.completedMeals.contains(meal.id)
                                LuxuryGlassCard(
                                    onClick = { onToggleMeal(meal) },
                                    modifier = Modifier.testTag("meal_card_${meal.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = meal.timingLabel,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = AmberSahur
                                            )
                                            Text(
                                                text = meal.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (done) LuminousGold else PearlText
                                            )
                                        }
                                        Icon(
                                            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = if (done) "Menu selesai" else "Tandai menu selesai",
                                            tint = if (done) EmeraldNoor else MutedSilver,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = meal.menuDescription,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = PearlText
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        MacroChip("${meal.calories} kkal")
                                        MacroChip("P ${meal.proteinG}g")
                                        MacroChip("K ${meal.carbsG}g")
                                        MacroChip("L ${meal.fatG}g")
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Sunnah: ${meal.sunnahHighlight}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = EmeraldNoor
                                    )
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            val totalPlannedMin = state.workoutPlan.sumOf { it.durationMinutes }.coerceAtLeast(1)
                            LuxuryGlassCard(highlightGold = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    GlowingCircularMetricIndicator(
                                        progress = (state.todayDailyLog.workoutMinutes.toFloat() / totalPlannedMin),
                                        valueText = "${state.todayDailyLog.workoutMinutes}",
                                        unitText = "/$totalPlannedMin mnt",
                                        label = "Progres Latihan",
                                        accentColor = EmeraldNoor,
                                        secondaryColor = LuxuryGold,
                                        size = 124.dp,
                                        transitionStyle = state.transitionStyle
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (state.profile.fastingActive) "Latihan Aman Saat Puasa" else "Jadwal Energi Optimal",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = LuminousGold
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = if (state.profile.fastingActive)
                                                "Sesi intensitas ringan menjelang berbuka dan latihan kekuatan setelah Isya menjaga massa otot tanpa dehidrasi."
                                            else
                                                "Kombinasi kardio pagi pasca Subuh dan latihan utama pasca Ashar memaksimalkan pembakaran energi.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedSilver
                                        )
                                    }
                                }
                            }

                            state.workoutPlan.forEach { wo ->
                                val done = state.todayDailyLog.completedWorkoutIds.contains(wo.id)
                                val isTiming = activeWorkoutId == wo.id
                                LuxuryGlassCard(modifier = Modifier.testTag("workout_card_${wo.id}")) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${wo.timingLabel} • ${wo.durationMinutes} menit (${wo.intensityLabel})",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = EmeraldNoor
                                            )
                                            Text(
                                                text = wo.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (done) LuminousGold else PearlText
                                            )
                                        }
                                        Icon(
                                            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = if (done) "Latihan selesai" else "Tandai latihan selesai",
                                            tint = if (done) LuxuryGold else MutedSilver,
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onToggleWorkout(wo) }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = wo.description,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = PearlText
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = wo.prayerSynergy,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSilver
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                if (isTiming) {
                                                    activeWorkoutId = null
                                                    secondsElapsed = 0
                                                } else {
                                                    secondsElapsed = 0
                                                    activeWorkoutId = wo.id
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isTiming) RoseVitality else ObsidianElevated,
                                                contentColor = if (isTiming) ObsidianVoid else LuminousGold
                                            ),
                                            border = if (isTiming) null else BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.5f)),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isTiming) Icons.Default.Stop else Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isTiming) {
                                                    String.format(Locale.US, "Stop (%02d:%02d)", secondsElapsed / 60, secondsElapsed % 60)
                                                } else "Mulai Timer"
                                            )
                                        }
                                        Button(
                                            onClick = { onToggleWorkout(wo) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (done) EmeraldNoor else LuxuryGold,
                                                contentColor = ObsidianVoid
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Text(if (done) "Selesai" else "Tandai Selesai")
                                        }
                                    }
                                }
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
private fun MacroChip(text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ObsidianElevated,
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = LuminousGold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
