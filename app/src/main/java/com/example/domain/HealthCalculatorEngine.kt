package com.example.domain

import com.example.data.ActivityLevel
import com.example.data.FitnessGoal
import com.example.data.Gender
import com.example.data.UserHealthProfile
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

data class ComputedHealthMetrics(
    val bmi: Double,
    val bmiCategory: String,
    val bmiAdvice: String,
    val bmr: Double,
    val tdee: Double,
    val targetCalories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val bodyFatPercent: Double,
    val bodyFatCategory: String,
    val leanMassKg: Double,
    val fatMassKg: Double,
    val idealWeightKg: Double,
    val waistToHeightRatio: Double,
    val whtrStatus: String,
    val recommendedWaterMl: Int
)

object HealthCalculatorEngine {

    fun calculateAll(profile: UserHealthProfile): ComputedHealthMetrics {
        val gender = Gender.fromRaw(profile.gender)
        val activity = ActivityLevel.fromRaw(profile.activityLevel)
        val goal = FitnessGoal.fromRaw(profile.fitnessGoal)

        val heightM = (profile.heightCm / 100.0).coerceAtLeast(1.0)
        val bmi = profile.weightKg / heightM.pow(2)
        val (bmiCategory, bmiAdvice) = when {
            bmi < 18.5 -> "Berat Kurang" to "Tingkatkan asupan protein & karbohidrat kompleks halal."
            bmi < 23.0 -> "Ideal (Asia)" to "Pertahankan keseimbangan nutrisi & olahraga rutin."
            bmi < 25.0 -> "Batas Atas Ideal" to "Jaga porsi makan sepertiga lambung & aktif bergerak."
            bmi < 30.0 -> "Berlebih" to "Terapkan defisit kalori lembut & puasa Sunnah teratur."
            else -> "Obesitas" to "Fokus defisit bertahap, jalan cepat harian, & hidrasi optimal."
        }

        // Mifflin-St Jeor BMR
        val bmr = if (gender == Gender.MALE) {
            10.0 * profile.weightKg + 6.25 * profile.heightCm - 5.0 * profile.age + 5.0
        } else {
            10.0 * profile.weightKg + 6.25 * profile.heightCm - 5.0 * profile.age - 161.0
        }

        val tdee = bmr * activity.multiplier
        val targetCalories = (tdee + goal.calorieDelta).roundToInt().coerceIn(1200, 4500)

        // Balanced Halal Performance Macros
        val proteinRatio = when (goal) {
            FitnessGoal.CUTTING -> 0.30
            FitnessGoal.MAINTENANCE -> 0.25
            FitnessGoal.BULKING -> 0.25
        }
        val fatRatio = 0.28
        val carbRatio = 1.0 - proteinRatio - fatRatio

        val proteinGrams = ((targetCalories * proteinRatio) / 4.0).roundToInt()
        val fatGrams = ((targetCalories * fatRatio) / 9.0).roundToInt()
        val carbsGrams = ((targetCalories * carbRatio) / 4.0).roundToInt()

        // US Navy Body Fat %
        val bodyFat = if (gender == Gender.MALE) {
            val abdomenMinusNeck = (profile.waistCm - profile.neckCm).coerceAtLeast(5.0)
            val denom = 1.0324 - 0.19077 * log10(abdomenMinusNeck) + 0.15456 * log10(profile.heightCm)
            ((495.0 / denom) - 450.0).coerceIn(4.0, 55.0)
        } else {
            val sum = (profile.waistCm + profile.hipCm - profile.neckCm).coerceAtLeast(10.0)
            val denom = 1.29579 - 0.35004 * log10(sum) + 0.22100 * log10(profile.heightCm)
            ((495.0 / denom) - 450.0).coerceIn(8.0, 60.0)
        }

        val bfCategory = if (gender == Gender.MALE) {
            when {
                bodyFat < 14.0 -> "Atletis"
                bodyFat < 18.0 -> "Bugar"
                bodyFat < 25.0 -> "Normal"
                else -> "Tinggi"
            }
        } else {
            when {
                bodyFat < 21.0 -> "Atletis"
                bodyFat < 25.0 -> "Bugar"
                bodyFat < 32.0 -> "Normal"
                else -> "Tinggi"
            }
        }

        val fatMass = profile.weightKg * (bodyFat / 100.0)
        val leanMass = (profile.weightKg - fatMass).coerceAtLeast(20.0)

        // Devine Ideal Body Weight (kg)
        val heightInches = profile.heightCm / 2.54
        val over60Inches = (heightInches - 60.0).coerceAtLeast(0.0)
        val idealWeight = if (gender == Gender.MALE) {
            50.0 + 2.3 * over60Inches
        } else {
            45.5 + 2.3 * over60Inches
        }

        // Waist-to-Height Ratio (WHtR)
        val whtr = (profile.waistCm / profile.heightCm).coerceIn(0.25, 1.2)
        val whtrStatus = when {
            whtr < 0.43 -> "Ramping"
            whtr <= 0.50 -> "Sehat Optimal"
            whtr <= 0.57 -> "Waspada Sentral"
            else -> "Risiko Metabolik"
        }

        // Hydration target: 35 ml/kg + activity bonus
        val activityBonus = when (activity) {
            ActivityLevel.SEDENTARY -> 0
            ActivityLevel.LIGHT -> 250
            ActivityLevel.MODERATE -> 450
            ActivityLevel.ACTIVE -> 700
            ActivityLevel.ATHLETE -> 950
        }
        val rawWater = (profile.weightKg * 35.0 + activityBonus).roundToInt()
        val recommendedWaterMl = (((rawWater + 50) / 100) * 100).coerceIn(1800, 4500)

        return ComputedHealthMetrics(
            bmi = bmi,
            bmiCategory = bmiCategory,
            bmiAdvice = bmiAdvice,
            bmr = bmr,
            tdee = tdee,
            targetCalories = targetCalories,
            proteinGrams = proteinGrams,
            carbsGrams = carbsGrams,
            fatGrams = fatGrams,
            bodyFatPercent = bodyFat,
            bodyFatCategory = bfCategory,
            leanMassKg = leanMass,
            fatMassKg = fatMass,
            idealWeightKg = idealWeight,
            waistToHeightRatio = whtr,
            whtrStatus = whtrStatus,
            recommendedWaterMl = recommendedWaterMl
        )
    }

    fun computeWellnessScore(
        hydrationMl: Int,
        hydrationTargetMl: Int,
        caloriesConsumed: Int,
        targetCalories: Int,
        completedWorkouts: Int,
        totalWorkouts: Int,
        completedSunnah: Int,
        totalSunnah: Int,
        fastingActive: Boolean,
        fastingCompleted: Boolean
    ): Int {
        val hydroScore = (hydrationMl.toFloat() / hydrationTargetMl.coerceAtLeast(1)).coerceIn(0f, 1f) * 35f
        val calRatio = if (targetCalories > 0) (caloriesConsumed.toFloat() / targetCalories).coerceIn(0f, 1.2f) else 0f
        val nutritionScore = (if (calRatio <= 1f) calRatio else (2f - calRatio).coerceAtLeast(0f)) * 25f
        val workoutScore = if (totalWorkouts > 0) (completedWorkouts.toFloat() / totalWorkouts).coerceIn(0f, 1f) * 20f else 0f
        val sunnahScore = if (totalSunnah > 0) (completedSunnah.toFloat() / totalSunnah).coerceIn(0f, 1f) * 20f else 0f
        val fastingBonus = if (fastingActive && fastingCompleted) 5f else 0f
        return (hydroScore + nutritionScore + workoutScore + sunnahScore + fastingBonus).roundToInt().coerceIn(0, 100)
    }
}
