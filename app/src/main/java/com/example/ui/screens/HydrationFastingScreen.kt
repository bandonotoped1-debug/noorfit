package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.FastingType
import com.example.data.PrayerWindow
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
import com.example.ui.theme.SapphireHydration
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HydrationFastingScreen(
    state: NoorFitDashboardState,
    onLogWater: (Int, PrayerWindow, String?) -> Unit,
    onDeleteLog: (String) -> Unit,
    onUpdateWaterTarget: (Int) -> Unit,
    onToggleFasting: (Boolean, FastingType) -> Unit,
    onToggleFastingCompleted: (Boolean) -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val waterTarget = state.profile.dailyWaterTargetMl.toInt().coerceAtLeast(1000)
    val progress = (state.todayWaterMl.toFloat() / waterTarget).coerceIn(0f, 1f)
    val remainingMl = (waterTarget - state.todayWaterMl).coerceAtLeast(0)
    var sliderTarget by remember(waterTarget) { mutableIntStateOf(waterTarget) }
    var permissionDeniedHint by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedHint = false
            onToggleReminders(true)
        } else {
            permissionDeniedHint = true
            onToggleReminders(false)
        }
    }

    val currentFastingType = FastingType.fromRaw(state.profile.fastingType)
    val completedFastingDays = state.recentDailyLogs.count { it.fastingCompleted }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Giant Glowing Hydration Ring
            item {
                SectionHeader(
                    title = "Hidrasi & Puasa",
                    subtitle = if (state.profile.fastingActive)
                        "Jadwal minum otomatis digeser ke rentang Maghrib - Sahur"
                    else
                        "Pengingat minum selaras jeda 5 waktu sholat harian"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LuxuryGlassCard(highlightGold = true) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GlowingCircularMetricIndicator(
                            progress = progress,
                            valueText = "${state.todayWaterMl}",
                            unitText = "dari $waterTarget ml",
                            label = if (remainingMl == 0) "Target Hidrasi Tercapai!" else "Sisa $remainingMl ml lagi",
                            accentColor = SapphireHydration,
                            secondaryColor = EmeraldNoor,
                            size = 178.dp,
                            strokeWidth = 12.dp,
                            transitionStyle = state.transitionStyle
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Adab Sunnah: Minum duduk perlahan dalam 3 tegukan dengan Basmalah.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LuminousGold
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(200, 300, 500).forEach { ml ->
                                Button(
                                    onClick = { onLogWater(ml, state.schedule.currentWindow, null) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (ml == 500) LuxuryGold else ObsidianElevated,
                                        contentColor = if (ml == 500) ObsidianVoid else SapphireHydration
                                    ),
                                    border = if (ml == 500) null else BorderStroke(1.dp, SapphireHydration.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("log_water_${ml}")
                                ) {
                                    Icon(Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("+${ml}ml", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // 2. Fasting Mode & Sunnah Tracker Card
            item {
                LuxuryGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NightsStay, contentDescription = null, tint = AmberSahur)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Pelacak Puasa", style = MaterialTheme.typography.titleMedium, color = LuminousGold)
                                Text(
                                    text = "${state.schedule.hijri.formatted} • $completedFastingDays hari tercatat",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSilver
                                )
                            }
                        }
                        Switch(
                            checked = state.profile.fastingActive,
                            onCheckedChange = { on ->
                                val nextType = if (on) {
                                    if (currentFastingType != FastingType.NONE) currentFastingType
                                    else if (state.schedule.hijri.recommendedFasting != FastingType.NONE) state.schedule.hijri.recommendedFasting
                                    else FastingType.SENIN_KAMIS
                                } else FastingType.NONE
                                onToggleFasting(on, nextType)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianVoid,
                                checkedTrackColor = LuxuryGold
                            ),
                            modifier = Modifier.testTag("hydration_fasting_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FastingType.entries.filter { it != FastingType.NONE }.forEach { fType ->
                            val selected = state.profile.fastingActive && currentFastingType == fType
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleFasting(true, fType) },
                                label = { Text("${fType.labelId} (${fType.badgeId})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberSahur,
                                    selectedLabelColor = ObsidianVoid
                                ),
                                modifier = Modifier.testTag("fasting_chip_${fType.name.lowercase()}")
                            )
                        }
                    }

                    if (state.profile.fastingActive) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, AmberSahur.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Batas Sahur: ${state.schedule.imsak.formattedTime} • Berbuka: ${state.schedule.maghrib.formattedTime}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AmberSahur
                                    )
                                    Text(
                                        text = if (state.todayDailyLog.fastingCompleted)
                                            "Alhamdulillah, puasa hari ini sudah selesai!"
                                        else "Tandai selesai setelah waktu Maghrib tiba",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSilver
                                    )
                                }
                                Button(
                                    onClick = { onToggleFastingCompleted(!state.todayDailyLog.fastingCompleted) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (state.todayDailyLog.fastingCompleted) EmeraldNoor else LuxuryGold,
                                        contentColor = ObsidianVoid
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("complete_fasting_button")
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (state.todayDailyLog.fastingCompleted) "Selesai" else "Tandai")
                                }
                            }
                        }
                    }
                }
            }

            // 3. Prayer-Synced Hydration Schedule & Notification Reminders
            item {
                LuxuryGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = LuminousGold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Pengingat Hidrasi Terjadwal", style = MaterialTheme.typography.titleMedium, color = PearlText)
                                Text(
                                    text = if (state.profile.fastingActive) "Aktif pada waktu Sahur & Pasca Maghrib-Isya"
                                    else "Aktif di setiap jeda waktu sholat",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSilver
                                )
                            }
                        }
                        Switch(
                            checked = state.profile.remindersEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        onToggleReminders(true)
                                    } else {
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    onToggleReminders(enable)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianVoid,
                                checkedTrackColor = LuxuryGold
                            ),
                            modifier = Modifier.testTag("hydration_reminders_switch")
                        )
                    }

                    if (permissionDeniedHint) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Izin notifikasi ditolak. Aktifkan izin notifikasi di pengaturan agar alarm hidrasi berbunyi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmberSahur
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Target Air Harian", style = MaterialTheme.typography.bodyMedium, color = MutedSilver)
                        Text("$sliderTarget ml", style = MaterialTheme.typography.titleSmall, color = SapphireHydration)
                    }
                    Slider(
                        value = sliderTarget.toFloat(),
                        onValueChange = { sliderTarget = ((it / 100f).roundToInt() * 100) },
                        onValueChangeFinished = { onUpdateWaterTarget(sliderTarget) },
                        valueRange = 1500f..4500f,
                        colors = SliderDefaults.colors(
                            thumbColor = SapphireHydration,
                            activeTrackColor = SapphireHydration,
                            inactiveTrackColor = ObsidianBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (state.profile.fastingActive) "Pola Minum Sahur - Berbuka" else "Pola Minum Selaras Sholat",
                        style = MaterialTheme.typography.titleSmall,
                        color = LuminousGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.hydrationSlots.forEach { slot ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, ObsidianBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(slot.timeLabel, style = MaterialTheme.typography.titleSmall, color = LuminousGold)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(slot.title, style = MaterialTheme.typography.titleSmall, color = PearlText)
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${slot.targetMl} ml • ${slot.guidance}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedSilver
                                        )
                                    }
                                    IconButton(
                                        onClick = { onLogWater(slot.targetMl, slot.prayerWindow, slot.title) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = "Catat ${slot.targetMl} ml untuk ${slot.title}",
                                            tint = SapphireHydration
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Today's Hydration Log History
            item {
                SectionHeader(
                    title = "Catatan Minum Hari Ini",
                    subtitle = "${state.todayHydrationLogs.size} kali minum tercatat"
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (state.todayHydrationLogs.isEmpty()) {
                    LuxuryGlassCard {
                        Text(
                            text = "Belum ada catatan minum hari ini. Mulai dengan segelas air hangat 250 ml!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                    }
                } else {
                    LuxuryGlassCard {
                        state.todayHydrationLogs.forEach { log ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.WaterDrop, contentDescription = null, tint = SapphireHydration, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "${log.amountMl} ml • ${PrayerWindow.fromRaw(log.prayerWindow).labelId}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PearlText
                                        )
                                        if (!log.note.isNullOrBlank()) {
                                            Text(log.note, style = MaterialTheme.typography.bodyMedium, color = MutedSilver)
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteLog(log.id) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Hapus catatan hidrasi",
                                        tint = MutedSilver
                                    )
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
