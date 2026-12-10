package com.example.domain

import android.icu.util.IslamicCalendar
import com.example.data.FastingType
import com.example.data.PrayerWindow
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class CityCoordinate(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

data class PrayerTimeEntry(
    val id: String,
    val label: String,
    val minutesFromMidnight: Int,
    val formattedTime: String,
    val isFastingAnchor: Boolean = false
)

data class HijriDateInfo(
    val day: Int,
    val month: Int,
    val monthName: String,
    val year: Int,
    val formatted: String,
    val isAyyamulBidh: Boolean,
    val isRamadhan: Boolean,
    val isSeninKamis: Boolean,
    val recommendedFasting: FastingType,
    val recommendedReason: String
)

data class DailyPrayerSchedule(
    val dateKey: String,
    val cityName: String,
    val hijri: HijriDateInfo,
    val imsak: PrayerTimeEntry,
    val subuh: PrayerTimeEntry,
    val terbit: PrayerTimeEntry,
    val dhuha: PrayerTimeEntry,
    val dzuhur: PrayerTimeEntry,
    val ashar: PrayerTimeEntry,
    val maghrib: PrayerTimeEntry,
    val isya: PrayerTimeEntry,
    val allEntries: List<PrayerTimeEntry>,
    val nextPrayer: PrayerTimeEntry,
    val minutesToNextPrayer: Int,
    val currentWindow: PrayerWindow,
    val isWithinFastingDaylight: Boolean
)

object PrayerAndHijriEngine {

    val curatedCities = listOf(
        CityCoordinate("Jakarta", "DKI Jakarta (WIB)", -6.2088, 106.8456, "Asia/Jakarta"),
        CityCoordinate("Bandung", "Jawa Barat (WIB)", -6.9175, 107.6191, "Asia/Jakarta"),
        CityCoordinate("Surabaya", "Jawa Timur (WIB)", -7.2575, 112.7521, "Asia/Jakarta"),
        CityCoordinate("Yogyakarta", "DI Yogyakarta (WIB)", -7.7956, 110.3695, "Asia/Jakarta"),
        CityCoordinate("Semarang", "Jawa Tengah (WIB)", -6.9667, 110.4167, "Asia/Jakarta"),
        CityCoordinate("Medan", "Sumatera Utara (WIB)", 3.5952, 98.6722, "Asia/Jakarta"),
        CityCoordinate("Padang", "Sumatera Barat (WIB)", -0.9471, 100.4172, "Asia/Jakarta"),
        CityCoordinate("Banda Aceh", "Aceh (WIB)", 5.5483, 95.3238, "Asia/Jakarta"),
        CityCoordinate("Palembang", "Sumatera Selatan (WIB)", -2.9761, 104.7754, "Asia/Jakarta"),
        CityCoordinate("Makassar", "Sulawesi Selatan (WITA)", -5.1477, 119.4327, "Asia/Makassar"),
        CityCoordinate("Balikpapan", "Kalimantan Timur (WITA)", -1.2379, 116.8529, "Asia/Makassar"),
        CityCoordinate("Denpasar", "Bali (WITA)", -8.6705, 115.2126, "Asia/Makassar"),
        CityCoordinate("Jayapura", "Papua (WIT)", -2.5916, 140.6690, "Asia/Jayapura"),
        CityCoordinate("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CityCoordinate("Singapura", "Singapura", 1.3521, 103.8198, "Asia/Singapore"),
        CityCoordinate("Makkah", "Arab Saudi", 21.3891, 39.8579, "Asia/Riyadh"),
        CityCoordinate("Madinah", "Arab Saudi", 24.5247, 39.5692, "Asia/Riyadh")
    )

    private val hijriMonthsId = listOf(
        "Muharram",
        "Safar",
        "Rabiul Awal",
        "Rabiul Akhir",
        "Jumadil Awal",
        "Jumadil Akhir",
        "Rajab",
        "Syaban",
        "Ramadhan",
        "Syawal",
        "Dzulqaidah",
        "Dzulhijjah"
    )

    fun computeSchedule(
        latitude: Double,
        longitude: Double,
        cityName: String,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyPrayerSchedule {
        val matchedCity = curatedCities.firstOrNull { it.name.equals(cityName, ignoreCase = true) }
        val tz = if (matchedCity != null) TimeZone.getTimeZone(matchedCity.timeZoneId) else TimeZone.getDefault()
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }

        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
        val tzOffsetHours = tz.getOffset(nowMillis) / 3600000.0
        val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        // Astronomical solar calculation (Kemenag RI standard: Fajr 20°, Isha 18°, Asr Shafi'i 1)
        val jd = julianDay(year, month, day) - longitude / (15.0 * 24.0)
        val (declination, eqTime) = sunPosition(jd + 0.5)

        val dhuhrHour = 12.0 + tzOffsetHours - longitude / 15.0 - eqTime
        val sunriseHour = dhuhrHour - sunAngleHourOffset(0.833, latitude, declination)
        val sunsetHour = dhuhrHour + sunAngleHourOffset(0.833, latitude, declination)
        val fajrHour = dhuhrHour - sunAngleHourOffset(20.0, latitude, declination)
        val ishaHour = dhuhrHour + sunAngleHourOffset(18.0, latitude, declination)
        val asrHour = dhuhrHour + asrHourOffset(1.0, latitude, declination)

        // Kemenag Ihtiyat (+2 min safety margin on core prayers)
        val subuhMin = hoursToMinutes(fajrHour) + 2
        val imsakMin = subuhMin - 10
        val terbitMin = hoursToMinutes(sunriseHour)
        val dhuhaMin = terbitMin + 20
        val dzuhurMin = hoursToMinutes(dhuhrHour) + 2
        val asharMin = hoursToMinutes(asrHour) + 2
        val maghribMin = hoursToMinutes(sunsetHour) + 2
        val isyaMin = hoursToMinutes(ishaHour) + 2

        val imsakEntry = PrayerTimeEntry("imsak", "Imsak (Batas Sahur)", imsakMin, formatMinutes(imsakMin), true)
        val subuhEntry = PrayerTimeEntry("subuh", "Subuh", subuhMin, formatMinutes(subuhMin), true)
        val terbitEntry = PrayerTimeEntry("terbit", "Terbit", terbitMin, formatMinutes(terbitMin))
        val dhuhaEntry = PrayerTimeEntry("dhuha", "Dhuha", dhuhaMin, formatMinutes(dhuhaMin))
        val dzuhurEntry = PrayerTimeEntry("dzuhur", "Dzuhur", dzuhurMin, formatMinutes(dzuhurMin))
        val asharEntry = PrayerTimeEntry("ashar", "Ashar", asharMin, formatMinutes(asharMin))
        val maghribEntry = PrayerTimeEntry("maghrib", "Maghrib (Berbuka)", maghribMin, formatMinutes(maghribMin), true)
        val isyaEntry = PrayerTimeEntry("isya", "Isya", isyaMin, formatMinutes(isyaMin))

        val coreList = listOf(subuhEntry, terbitEntry, dzuhurEntry, asharEntry, maghribEntry, isyaEntry)
        val upcoming = coreList.firstOrNull { it.minutesFromMidnight > currentMinutes }
        val nextPrayer = upcoming ?: subuhEntry
        val minutesUntil = if (upcoming != null) {
            upcoming.minutesFromMidnight - currentMinutes
        } else {
            (24 * 60 - currentMinutes) + subuhEntry.minutesFromMidnight
        }

        val currentWindow = when {
            currentMinutes < imsakMin -> PrayerWindow.SAHUR
            currentMinutes < terbitMin -> PrayerWindow.SUBUH
            currentMinutes < dzuhurMin -> PrayerWindow.DHUHA
            currentMinutes < asharMin -> PrayerWindow.DZUHUR
            currentMinutes < maghribMin -> PrayerWindow.ASHAR
            currentMinutes < isyaMin -> PrayerWindow.MAGHRIB_IFTAR
            currentMinutes < 22 * 60 -> PrayerWindow.ISYA
            else -> PrayerWindow.MALAM
        }

        val hijri = computeHijriDate(cal)
        val isDaylightFasting = currentMinutes in subuhMin until maghribMin

        return DailyPrayerSchedule(
            dateKey = dateKey,
            cityName = cityName,
            hijri = hijri,
            imsak = imsakEntry,
            subuh = subuhEntry,
            terbit = terbitEntry,
            dhuha = dhuhaEntry,
            dzuhur = dzuhurEntry,
            ashar = asharEntry,
            maghrib = maghribEntry,
            isya = isyaEntry,
            allEntries = listOf(imsakEntry, subuhEntry, terbitEntry, dhuhaEntry, dzuhurEntry, asharEntry, maghribEntry, isyaEntry),
            nextPrayer = nextPrayer,
            minutesToNextPrayer = minutesUntil,
            currentWindow = currentWindow,
            isWithinFastingDaylight = isDaylightFasting
        )
    }

    fun computeHijriDate(gregorianCal: Calendar): HijriDateInfo {
        val islamicCal = IslamicCalendar().apply {
            time = Date(gregorianCal.timeInMillis)
        }
        val hDay = islamicCal.get(IslamicCalendar.DAY_OF_MONTH)
        val hMonthIndex = islamicCal.get(IslamicCalendar.MONTH) // 0-based
        val hYear = islamicCal.get(IslamicCalendar.YEAR)
        val monthName = hijriMonthsId.getOrElse(hMonthIndex) { "Muharram" }
        val dayOfWeek = gregorianCal.get(Calendar.DAY_OF_WEEK)

        val isSeninKamis = dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY
        val isAyyamulBidh = hDay in 13..15
        val isRamadhan = hMonthIndex == 8

        val (recType, reason) = when {
            isRamadhan -> FastingType.RAMADHAN to "Bulan suci Ramadhan"
            isAyyamulBidh -> FastingType.AYYAMUL_BIDH to "Hari Putih ($hDay $monthName)"
            isSeninKamis -> FastingType.SENIN_KAMIS to if (dayOfWeek == Calendar.MONDAY) "Sunnah Hari Senin" else "Sunnah Hari Kamis"
            else -> FastingType.NONE to "Hari biasa — hidrasi sepanjang hari"
        }

        return HijriDateInfo(
            day = hDay,
            month = hMonthIndex + 1,
            monthName = monthName,
            year = hYear,
            formatted = "$hDay $monthName $hYear H",
            isAyyamulBidh = isAyyamulBidh,
            isRamadhan = isRamadhan,
            isSeninKamis = isSeninKamis,
            recommendedFasting = recType,
            recommendedReason = reason
        )
    }

    fun formatCountdown(totalMinutes: Int): String {
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return if (h > 0) "${h}j ${m}m" else "${m}m"
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cosDeg(e) * sinDeg(l), cosDeg(l))) / 15.0
        val decl = radToDeg(asin(sinDeg(e) * sinDeg(l)))
        val eqTime = q / 15.0 - fixHour(ra)
        return decl to eqTime
    }

    private fun sunAngleHourOffset(angleDeg: Double, lat: Double, decl: Double): Double {
        val numerator = -sinDeg(angleDeg) - sinDeg(lat) * sinDeg(decl)
        val denominator = cosDeg(lat) * cosDeg(decl)
        val cosH = (numerator / denominator).coerceIn(-1.0, 1.0)
        return radToDeg(acos(cosH)) / 15.0
    }

    private fun asrHourOffset(factor: Double, lat: Double, decl: Double): Double {
        val angleRad = atan(1.0 / (factor + tan(degToRad(kotlin.math.abs(lat - decl)))))
        val angleDeg = radToDeg(angleRad)
        val numerator = sinDeg(angleDeg) - sinDeg(lat) * sinDeg(decl)
        val denominator = cosDeg(lat) * cosDeg(decl)
        val cosH = (numerator / denominator).coerceIn(-1.0, 1.0)
        return radToDeg(acos(cosH)) / 15.0
    }

    private fun hoursToMinutes(hours: Double): Int {
        val normalized = fixHour(hours)
        return (normalized * 60.0).toInt().coerceIn(0, 1439)
    }

    fun formatMinutes(minutesFromMidnight: Int): String {
        val safe = ((minutesFromMidnight % 1440) + 1440) % 1440
        val h = safe / 60
        val m = safe % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    private fun degToRad(d: Double) = d * Math.PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / Math.PI
    private fun sinDeg(d: Double) = sin(degToRad(d))
    private fun cosDeg(d: Double) = cos(degToRad(d))

    private fun fixAngle(a: Double): Double {
        var res = a % 360.0
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h % 24.0
        if (res < 0) res += 24.0
        return res
    }
}
