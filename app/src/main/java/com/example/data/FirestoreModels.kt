package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

enum class Gender(val labelId: String) {
    MALE("Pria"),
    FEMALE("Wanita");

    companion object {
        fun fromRaw(raw: String?): Gender =
            entries.firstOrNull { it.name == raw } ?: MALE
    }
}

enum class ActivityLevel(val labelId: String, val multiplier: Double, val descId: String) {
    SEDENTARY("Sedenter", 1.2, "Minim aktivitas fisik"),
    LIGHT("Ringan", 1.375, "Olahraga 1-3x/minggu"),
    MODERATE("Moderat", 1.55, "Olahraga 3-5x/minggu"),
    ACTIVE("Aktif", 1.725, "Latihan intens 6-7x/minggu"),
    ATHLETE("Atlet", 1.9, "Latihan fisik berat setiap hari");

    companion object {
        fun fromRaw(raw: String?): ActivityLevel =
            entries.firstOrNull { it.name == raw } ?: MODERATE
    }
}

enum class FitnessGoal(val labelId: String, val calorieDelta: Int, val descId: String) {
    CUTTING("Turun Lemak", -400, "Defisit sehat untuk pembakaran lemak"),
    MAINTENANCE("Jaga Ideal", 0, "Keseimbangan energi & vitalitas Sunnah"),
    BULKING("Tambah Massa", 350, "Surplus bersih untuk kekuatan otot");

    companion object {
        fun fromRaw(raw: String?): FitnessGoal =
            entries.firstOrNull { it.name == raw } ?: MAINTENANCE
    }
}

enum class FastingType(val labelId: String, val badgeId: String) {
    NONE("Tidak Puasa", "Hari Biasa"),
    SENIN_KAMIS("Puasa Senin-Kamis", "Sunnah Pekan"),
    AYYAMUL_BIDH("Puasa Ayyamul Bidh", "13-15 Hijriah"),
    DAUD("Puasa Daud", "Selang-Seling"),
    RAMADHAN("Puasa Ramadhan", "Wajib"),
    QADHA("Puasa Qadha", "Pengganti");

    companion object {
        fun fromRaw(raw: String?): FastingType =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class PrayerWindow(val labelId: String) {
    SAHUR("Sahur"),
    SUBUH("Subuh"),
    DHUHA("Dhuha"),
    DZUHUR("Dzuhur"),
    ASHAR("Ashar"),
    MAGHRIB_IFTAR("Berbuka / Maghrib"),
    ISYA("Isya"),
    MALAM("Malam");

    companion object {
        fun fromRaw(raw: String?): PrayerWindow =
            entries.firstOrNull { it.name == raw } ?: DZUHUR
    }
}

enum class TransitionStyle(val labelId: String, val descId: String) {
    SPRING_FLOW("Aliran Halus", "Animasi pegas & geser lembut"),
    LUMINOUS_FADE("Cahaya Tenang", "Transisi memudar bercahaya"),
    CRISP("Minimalis Cepat", "Perpindahan instan & ringan");

    companion object {
        fun fromRaw(raw: String?): TransitionStyle =
            entries.firstOrNull { it.name == raw } ?: SPRING_FLOW
    }
}

@Keep
@IgnoreExtraProperties
data class UserHealthProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Muslim Sehat",
    val gender: String = Gender.MALE.name,
    val age: Long = 27L,
    val heightCm: Double = 170.0,
    val weightKg: Double = 68.0,
    val neckCm: Double = 37.0,
    val waistCm: Double = 80.0,
    val hipCm: Double = 94.0,
    val activityLevel: String = ActivityLevel.MODERATE.name,
    val fitnessGoal: String = FitnessGoal.MAINTENANCE.name,
    val cityName: String = "Jakarta",
    val latitude: Double = -6.2088,
    val longitude: Double = 106.8456,
    val dailyWaterTargetMl: Long = 2500L,
    val fastingActive: Boolean = false,
    val fastingType: String = FastingType.NONE.name,
    val remindersEnabled: Boolean = true,
    val transitionStyle: String = TransitionStyle.SPRING_FLOW.name,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "displayName" to displayName.trim().take(60).ifBlank { "Muslim Sehat" },
        "gender" to Gender.fromRaw(gender).name,
        "age" to age.coerceIn(10L, 120L),
        "heightCm" to heightCm.coerceIn(100.0, 250.0),
        "weightKg" to weightKg.coerceIn(25.0, 300.0),
        "neckCm" to neckCm.coerceIn(20.0, 70.0),
        "waistCm" to waistCm.coerceIn(40.0, 200.0),
        "hipCm" to hipCm.coerceIn(50.0, 200.0),
        "activityLevel" to ActivityLevel.fromRaw(activityLevel).name,
        "fitnessGoal" to FitnessGoal.fromRaw(fitnessGoal).name,
        "cityName" to cityName.trim().take(60).ifBlank { "Jakarta" },
        "latitude" to latitude.coerceIn(-90.0, 90.0),
        "longitude" to longitude.coerceIn(-180.0, 180.0),
        "dailyWaterTargetMl" to dailyWaterTargetMl.coerceIn(1000L, 6000L),
        "fastingActive" to fastingActive,
        "fastingType" to FastingType.fromRaw(fastingType).name,
        "remindersEnabled" to remindersEnabled,
        "transitionStyle" to TransitionStyle.fromRaw(transitionStyle).name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class HydrationLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val amountMl: Long = 250L,
    val prayerWindow: String = PrayerWindow.DZUHUR.name,
    val note: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HealthMetricSnapshot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bmi: Double = 0.0,
    val bmr: Double = 0.0,
    val tdee: Double = 0.0,
    val bodyFatPercent: Double = 0.0,
    val idealWeightKg: Double = 0.0,
    val waistToHeightRatio: Double = 0.0,
    val weightKg: Double = 0.0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyWellnessLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val fastingType: String = FastingType.NONE.name,
    val fastingCompleted: Boolean = false,
    val completedMeals: List<String> = emptyList(),
    val completedWorkoutIds: List<String> = emptyList(),
    val completedSunnahIds: List<String> = emptyList(),
    val caloriesConsumed: Long = 0L,
    val workoutMinutes: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)
