package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.TransitionStyle
import com.example.domain.CityCoordinate
import com.example.domain.HydrationAndPlanEngine
import com.example.domain.PrayerAndHijriEngine
import com.example.ui.NoorFitDashboardState
import com.example.ui.components.LuxuryGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldNoor
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PearlText
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideProfileScreen(
    state: NoorFitDashboardState,
    userEmail: String?,
    onSelectCity: (CityCoordinate) -> Unit,
    onUpdateCoordinates: (String, Double, Double) -> Unit,
    onChangeTransitionStyle: (TransitionStyle) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val categories = remember {
        listOf("Semua") + HydrationAndPlanEngine.curatedGuides.map { it.category }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var expandedGuideId by remember { mutableStateOf<String?>("guide_thibbun") }
    var showCitySheet by remember { mutableStateOf(false) }
    var locationStatusHint by remember { mutableStateOf<String?>(null) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val coords = readLastKnownCoarseLocation(context)
            if (coords != null) {
                val nearest = findNearestCity(coords.first, coords.second)
                onUpdateCoordinates("${nearest.name} (GPS)", coords.first, coords.second)
                locationStatusHint = "Koordinat terdeteksi dekat ${nearest.name}."
            } else {
                locationStatusHint = "Lokasi GPS belum tersedia. Pilih kota secara manual di bawah."
            }
        } else {
            locationStatusHint = "Izin lokasi ditolak. Pilih kota dari daftar tersedia."
        }
    }

    val filteredGuides = remember(selectedCategory) {
        if (selectedCategory == "Semua") HydrationAndPlanEngine.curatedGuides
        else HydrationAndPlanEngine.curatedGuides.filter { it.category == selectedCategory }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Featured Thibbun Nabawi Hero Card
            item {
                SectionHeader(
                    title = "Panduan Harian Terkurasi",
                    subtitle = "Rekomendasi gaya hidup sehat Muslim berlandaskan Thibbun Nabawi & sains modern"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LuxuryGlassCard(highlightGold = true, contentPadding = 0.dp) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(164.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_guide_sunnah),
                            contentDescription = "Ilustrasi Thibbun Nabawi madu, kurma, habbatussauda, dan air murni",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            ObsidianVoid.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "ENSIKLOPEDI KESEHATAN ISLAMI",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuminousGold
                            )
                            Text(
                                text = "Nutrisi Berkah, Sirkadian & Adab Hidrasi",
                                style = MaterialTheme.typography.titleMedium,
                                color = PearlText
                            )
                        }
                    }
                }
            }

            // 2. Category Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LuxuryGold,
                                selectedLabelColor = ObsidianVoid
                            )
                        )
                    }
                }
            }

            // 3. Curated Guide Cards
            items(filteredGuides, key = { it.id }) { guide ->
                val expanded = expandedGuideId == guide.id
                LuxuryGlassCard(
                    onClick = { expandedGuideId = if (expanded) null else guide.id },
                    modifier = Modifier.testTag("guide_card_${guide.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = guide.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldNoor
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = guide.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = LuminousGold
                            )
                            Text(
                                text = guide.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSilver
                            )
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (expanded) "Tutup panduan" else "Buka panduan",
                            tint = LuminousGold
                        )
                    }

                    AnimatedVisibility(visible = expanded) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = guide.summary,
                                style = MaterialTheme.typography.bodyLarge,
                                color = PearlText
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            guide.keySteps.forEachIndexed { idx, step ->
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "${idx + 1}.",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = LuxuryGold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PearlText
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Rujukan: ${guide.referenceNote}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldNoor
                            )
                        }
                    }
                }
            }

            // 4. Transition Style & Prayer Location Settings
            item {
                SectionHeader(
                    title = "Preferensi & Lokasi",
                    subtitle = "Sesuaikan gaya transisi halus & kota jadwal sholat"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LuxuryGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = LuminousGold)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Opsi Transisi Halus UI", style = MaterialTheme.typography.titleMedium, color = PearlText)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TransitionStyle.entries.forEach { style ->
                            val selected = state.transitionStyle == style
                            Surface(
                                onClick = { onChangeTransitionStyle(style) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) LuxuryGold.copy(alpha = 0.16f) else ObsidianElevated,
                                border = BorderStroke(1.dp, if (selected) LuxuryGold else ObsidianBorder),
                                modifier = Modifier.testTag("transition_style_${style.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = style.labelId,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) LuminousGold else PearlText
                                        )
                                        Text(
                                            text = style.descId,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedSilver
                                        )
                                    }
                                    if (selected) {
                                        Text("Aktif", style = MaterialTheme.typography.labelLarge, color = LuxuryGold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldNoor)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Kota Jadwal Sholat", style = MaterialTheme.typography.titleSmall, color = PearlText)
                                Text(
                                    text = "${state.profile.cityName} (${String.format("%.2f", state.profile.latitude)}, ${String.format("%.2f", state.profile.longitude)})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSilver
                                )
                            }
                        }
                    }
                    if (locationStatusHint != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(locationStatusHint ?: "", style = MaterialTheme.typography.bodyMedium, color = LuminousGold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showCitySheet = true },
                            border = BorderStroke(1.dp, LuxuryGold),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("choose_city_button")
                        ) {
                            Text("Pilih Kota", color = LuminousGold)
                        }
                        Button(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    val coords = readLastKnownCoarseLocation(context)
                                    if (coords != null) {
                                        val nearest = findNearestCity(coords.first, coords.second)
                                        onUpdateCoordinates("${nearest.name} (GPS)", coords.first, coords.second)
                                        locationStatusHint = "Lokasi diperbarui dekat ${nearest.name}."
                                    } else {
                                        locationStatusHint = "GPS belum memiliki data lokasi; pilih kota manual."
                                    }
                                } else {
                                    locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldNoor.copy(alpha = 0.2f),
                                contentColor = EmeraldNoor
                            ),
                            border = BorderStroke(1.dp, EmeraldNoor.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("detect_gps_button")
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Deteksi GPS")
                        }
                    }
                }
            }

            // 5. Account & Sign Out
            item {
                LuxuryGlassCard {
                    Text(
                        text = "Akun Terhubung",
                        style = MaterialTheme.typography.titleSmall,
                        color = LuminousGold
                    )
                    Text(
                        text = userEmail ?: state.profile.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = CrimsonError,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Keluar Akun", color = CrimsonError)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showCitySheet) {
        ModalBottomSheet(
            onDismissRequest = { showCitySheet = false },
            containerColor = ObsidianSurface,
            contentColor = PearlText
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Pilih Kota Jadwal Sholat",
                    style = MaterialTheme.typography.headlineMedium,
                    color = LuminousGold
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(PrayerAndHijriEngine.curatedCities) { city ->
                        val active = city.name.equals(state.profile.cityName, ignoreCase = true)
                        Surface(
                            onClick = {
                                onSelectCity(city)
                                showCitySheet = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) LuxuryGold.copy(alpha = 0.2f) else ObsidianElevated,
                            border = BorderStroke(1.dp, if (active) LuxuryGold else ObsidianBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(city.name, style = MaterialTheme.typography.titleSmall, color = PearlText)
                                Text(city.region, style = MaterialTheme.typography.bodyMedium, color = MutedSilver)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun readLastKnownCoarseLocation(context: Context): Pair<Double, Double>? {
    return try {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
        if (loc != null) loc.latitude to loc.longitude else null
    } catch (_: Exception) {
        null
    }
}

private fun findNearestCity(lat: Double, lon: Double): CityCoordinate {
    return PrayerAndHijriEngine.curatedCities.minByOrNull { city ->
        abs(city.latitude - lat) + abs(city.longitude - lon)
    } ?: PrayerAndHijriEngine.curatedCities.first()
}
