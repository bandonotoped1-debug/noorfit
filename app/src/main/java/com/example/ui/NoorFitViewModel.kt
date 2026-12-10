package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityLevel
import com.example.data.DailyWellnessLog
import com.example.data.FastingType
import com.example.data.FitnessGoal
import com.example.data.Gender
import com.example.data.HealthMetricSnapshot
import com.example.data.HydrationLog
import com.example.data.NoorFitRepository
import com.example.data.PrayerWindow
import com.example.data.TransitionStyle
import com.example.data.UserHealthProfile
import com.example.domain.CityCoordinate
import com.example.domain.ComputedHealthMetrics
import com.example.domain.DailyPrayerSchedule
import com.example.domain.HealthCalculatorEngine
import com.example.domain.HydrationAndPlanEngine
import com.example.domain.HydrationSlotPlan
import com.example.domain.MealPlanItem
import com.example.domain.PrayerAndHijriEngine
import com.example.domain.WorkoutPlanItem
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class NoorFitDashboardState(
    val profile: UserHealthProfile,
    val schedule: DailyPrayerSchedule,
    val metrics: ComputedHealthMetrics,
    val todayHydrationLogs: List<HydrationLog>,
    val todayWaterMl: Int,
    val hydrationSlots: List<HydrationSlotPlan>,
    val mealPlan: List<MealPlanItem>,
    val workoutPlan: List<WorkoutPlanItem>,
    val todayDailyLog: DailyWellnessLog,
    val recentDailyLogs: List<DailyWellnessLog>,
    val metricSnapshots: List<HealthMetricSnapshot>,
    val wellnessScore: Int,
    val transitionStyle: TransitionStyle
)

class NoorFitViewModel(
    private val repository: NoorFitRepository,
    private val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    private val todayScheduleSeed = PrayerAndHijriEngine.computeSchedule(-6.2088, 106.8456, "Jakarta")
    private val todayKey = todayScheduleSeed.dateKey

    private val _statusMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val statusMessage = _statusMessage.asSharedFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving = _isSaving.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialProfile(initialDisplayName)
                .onFailure { Log.w(TAG, "Gagal inisialisasi profil awal: ${it.message}") }
        }
    }

    val uiState: StateFlow<UiState<NoorFitDashboardState>> = combine(
        repository.observeProfile(currentUserId),
        repository.observeHydrationLogs(currentUserId, todayKey),
        repository.observeDailyLogs(currentUserId),
        repository.observeMetricSnapshots(currentUserId)
    ) { profileOpt, hydrationLogs, dailyLogs, snapshots ->
        val profile = profileOpt ?: UserHealthProfile(
            userId = currentUserId,
            displayName = initialDisplayName.ifBlank { "Muslim Sehat" }
        )
        val schedule = PrayerAndHijriEngine.computeSchedule(
            latitude = profile.latitude,
            longitude = profile.longitude,
            cityName = profile.cityName
        )
        val metrics = HealthCalculatorEngine.calculateAll(profile)
        val todayWaterMl = hydrationLogs.sumOf { it.amountMl }.toInt()
        val hydrationSlots = HydrationAndPlanEngine.buildHydrationSchedule(
            targetMl = profile.dailyWaterTargetMl.toInt(),
            fastingActive = profile.fastingActive,
            schedule = schedule
        )
        val goal = FitnessGoal.fromRaw(profile.fitnessGoal)
        val mealPlan = HydrationAndPlanEngine.buildNutritionPlan(
            metrics = metrics,
            goal = goal,
            fastingActive = profile.fastingActive,
            schedule = schedule
        )
        val workoutPlan = HydrationAndPlanEngine.buildWorkoutPlan(
            goal = goal,
            fastingActive = profile.fastingActive,
            schedule = schedule
        )
        val todayLog = dailyLogs.firstOrNull { it.dateKey == schedule.dateKey } ?: DailyWellnessLog(
            userId = currentUserId,
            dateKey = schedule.dateKey,
            fastingType = profile.fastingType
        )
        val score = HealthCalculatorEngine.computeWellnessScore(
            hydrationMl = todayWaterMl,
            hydrationTargetMl = profile.dailyWaterTargetMl.toInt(),
            caloriesConsumed = todayLog.caloriesConsumed.toInt(),
            targetCalories = metrics.targetCalories,
            completedWorkouts = todayLog.completedWorkoutIds.size,
            totalWorkouts = workoutPlan.size,
            completedSunnah = todayLog.completedSunnahIds.size,
            totalSunnah = HydrationAndPlanEngine.sunnahHabits.size,
            fastingActive = profile.fastingActive,
            fastingCompleted = todayLog.fastingCompleted
        )
        UiState.Success(
            NoorFitDashboardState(
                profile = profile,
                schedule = schedule,
                metrics = metrics,
                todayHydrationLogs = hydrationLogs,
                todayWaterMl = todayWaterMl,
                hydrationSlots = hydrationSlots,
                mealPlan = mealPlan,
                workoutPlan = workoutPlan,
                todayDailyLog = todayLog,
                recentDailyLogs = dailyLogs,
                metricSnapshots = snapshots,
                wellnessScore = score,
                transitionStyle = TransitionStyle.fromRaw(profile.transitionStyle)
            )
        ) as UiState<NoorFitDashboardState>
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing dashboard state", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Gagal memuat data kesehatan"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    fun logWater(amountMl: Int, window: PrayerWindow, note: String? = null) {
        val state = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.addHydrationLog(
                dateKey = state.schedule.dateKey,
                amountMl = amountMl.toLong(),
                prayerWindow = window,
                note = note
            ).onSuccess {
                _statusMessage.tryEmit("+${amountMl} ml tercatat (${window.labelId})")
            }.onFailure {
                _statusMessage.tryEmit("Gagal mencatat air: ${it.localizedMessage ?: "coba lagi"}")
            }
        }
    }

    fun deleteWaterLog(logId: String) {
        viewModelScope.launch {
            repository.deleteHydrationLog(logId)
                .onSuccess { _statusMessage.tryEmit("Catatan hidrasi dihapus") }
                .onFailure { _statusMessage.tryEmit("Gagal menghapus catatan") }
        }
    }

    fun updateFastingMode(active: Boolean, type: FastingType) {
        val state = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val resolvedType = if (active && type == FastingType.NONE) {
                if (state.schedule.hijri.recommendedFasting != FastingType.NONE) {
                    state.schedule.hijri.recommendedFasting
                } else FastingType.SENIN_KAMIS
            } else if (!active) {
                FastingType.NONE
            } else type

            val updatedProfile = state.profile.copy(
                fastingActive = active,
                fastingType = resolvedType.name
            )
            repository.saveProfileUpdates(updatedProfile)
            repository.upsertDailyLog(
                dateKey = state.schedule.dateKey,
                fastingType = resolvedType,
                fastingCompleted = if (!active) false else state.todayDailyLog.fastingCompleted,
                completedMeals = state.todayDailyLog.completedMeals,
                completedWorkoutIds = state.todayDailyLog.completedWorkoutIds,
                completedSunnahIds = state.todayDailyLog.completedSunnahIds,
                caloriesConsumed = state.todayDailyLog.caloriesConsumed,
                workoutMinutes = state.todayDailyLog.workoutMinutes
            ).onSuccess {
                _statusMessage.tryEmit(
                    if (active) "Mode ${resolvedType.labelId} aktif — jadwal hidrasi & nutrisi disinkronkan"
                    else "Mode hari biasa aktif"
                )
            }
        }
    }

    fun toggleFastingCompleted(completed: Boolean) {
        val state = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val fType = FastingType.fromRaw(state.profile.fastingType)
            repository.upsertDailyLog(
                dateKey = state.schedule.dateKey,
                fastingType = if (fType == FastingType.NONE) FastingType.SENIN_KAMIS else fType,
                fastingCompleted = completed,
                completedMeals = state.todayDailyLog.completedMeals,
                completedWorkoutIds = state.todayDailyLog.completedWorkoutIds,
                completedSunnahIds = state.todayDailyLog.completedSunnahIds,
                caloriesConsumed = state.todayDailyLog.caloriesConsumed,
                workoutMinutes = state.todayDailyLog.workoutMinutes
            ).onSuccess {
                _statusMessage.tryEmit(
                    if (completed) "Alhamdulillah, puasa hari ini tercatat selesai!"
                    else "Status selesai puasa diperbarui"
                )
            }
        }
    }

    fun toggleMealCompleted(meal: MealPlanItem) {
        val state = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val current = state.todayDailyLog.completedMeals.toMutableList()
            if (current.contains(meal.id)) current.remove(meal.id) else current.add(meal.id)
            val totalCal = state.mealPlan.filter { current.contains(it.id) }.sumOf { it.calories }.toLong()
            repository.upsertDailyLog(
                dateKey = state.schedule.dateKey,
                fastingType = FastingType.fromRaw(state.profile.fastingType),
                fastingCompleted = state.todayDailyLog.fastingCompleted,
                completedMeals = current,
                completedWorkoutIds = state.todayDailyLog.completedWorkoutIds,
                completedSunnahIds = state.todayDailyLog.completedSunnahIds,
                caloriesConsumed = totalCal,
                workoutMinutes = state.todayDailyLog.workoutMinutes
            )
        }
    }

    fun toggleWorkoutCompleted(workout: WorkoutPlanItem) {
        val state = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val current = state.todayDailyLog.completedWorkoutIds.toMutableList()
            if (current.contains(workout.id)) current.remove(workout.id) else current.add(workout.id)
            val totalMins = state.workoutPlan.filter { current.contains(it.id) }.sumOf { it.durationMinutes }.toLong()
            repository.upsertDailyLog(
                dateKey = state.schedule.dateKey,
                fastingType = FastingType.fromRaw(state.profile.fastingType),
                fastingCompleted = state.todayDailyLog.fastingCompleted,
                completedMeals = state.todayDailyLog.completedMeals,
                completedWorkoutIds = current,
                completedSunnahIds = state.todayDailyLog.completedSunnahIds,
                caloriesConsumed = state.todayDailyLog.caloriesConsumed,
                workoutMinutes = totalMins
            )
        }
    }

    fun toggleSunnahHabit(habitId: String) {
        val state = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val current = state.todayDailyLog.completedSunnahIds.toMutableList()
            if (current.contains(habitId)) current.remove(habitId) else current.add(habitId)
            repository.upsertDailyLog(
                dateKey = state.schedule.dateKey,
                fastingType = FastingType.fromRaw(state.profile.fastingType),
                fastingCompleted = state.todayDailyLog.fastingCompleted,
                completedMeals = state.todayDailyLog.completedMeals,
                completedWorkoutIds = state.todayDailyLog.completedWorkoutIds,
                completedSunnahIds = current,
                caloriesConsumed = state.todayDailyLog.caloriesConsumed,
                workoutMinutes = state.todayDailyLog.workoutMinutes
            )
        }
    }

    fun saveBiometricsAndSnapshot(
        gender: Gender,
        age: Int,
        heightCm: Double,
        weightKg: Double,
        neckCm: Double,
        waistCm: Double,
        hipCm: Double,
        activity: ActivityLevel,
        goal: FitnessGoal
    ) {
        val state = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isSaving.value = true
            val updated = state.profile.copy(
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
            val computed = HealthCalculatorEngine.calculateAll(updated)
            val profileWithWater = updated.copy(
                dailyWaterTargetMl = computed.recommendedWaterMl.toLong()
            )
            val res1 = repository.saveProfileUpdates(profileWithWater)
            val res2 = repository.saveMetricSnapshot(
                HealthMetricSnapshot(
                    userId = currentUserId,
                    bmi = computed.bmi,
                    bmr = computed.bmr,
                    tdee = computed.tdee,
                    bodyFatPercent = computed.bodyFatPercent,
                    idealWeightKg = computed.idealWeightKg,
                    waistToHeightRatio = computed.waistToHeightRatio,
                    weightKg = weightKg
                )
            )
            _isSaving.value = false
            if (res1.isSuccess && res2.isSuccess) {
                _statusMessage.tryEmit("Profil biometrik & rencana harian tersimpan!")
            } else {
                _statusMessage.tryEmit("Gagal menyimpan perubahan ke cloud")
            }
        }
    }

    fun updateCity(city: CityCoordinate) {
        val state = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.saveProfileUpdates(
                state.profile.copy(
                    cityName = city.name,
                    latitude = city.latitude,
                    longitude = city.longitude
                )
            ).onSuccess {
                _statusMessage.tryEmit("Jadwal sholat disesuaikan ke ${city.name}")
            }
        }
    }

    fun updateCoordinates(cityName: String, latitude: Double, longitude: Double) {
        val state = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.saveProfileUpdates(
                state.profile.copy(
                    cityName = cityName.take(60),
                    latitude = latitude,
                    longitude = longitude
                )
            ).onSuccess {
                _statusMessage.tryEmit("Lokasi koordinat diperbarui ($cityName)")
            }
        }
    }

    fun updateWaterTarget(targetMl: Int) {
        val state = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.saveProfileUpdates(
                state.profile.copy(dailyWaterTargetMl = targetMl.toLong().coerceIn(1000L, 6000L))
            ).onSuccess {
                _statusMessage.tryEmit("Target hidrasi harian diatur ke $targetMl ml")
            }
        }
    }

    fun updateRemindersEnabled(enabled: Boolean) {
        val state = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.saveProfileUpdates(
                state.profile.copy(remindersEnabled = enabled)
            ).onSuccess {
                _statusMessage.tryEmit(
                    if (enabled) "Pengingat hidrasi selaras waktu sholat diaktifkan"
                    else "Pengingat hidrasi dinonaktifkan"
                )
            }
        }
    }

    fun updateTransitionStyle(style: TransitionStyle) {
        val state = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.saveProfileUpdates(
                state.profile.copy(transitionStyle = style.name)
            ).onSuccess {
                _statusMessage.tryEmit("Gaya transisi diubah ke ${style.labelId}")
            }
        }
    }

    private companion object {
        const val TAG = "NoorFitVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
