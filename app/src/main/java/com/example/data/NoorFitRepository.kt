package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class NoorFitRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")
    }

    fun observeProfile(userId: String): Flow<UserHealthProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID pengguna tidak sesuai." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserHealthProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeHydrationLogs(userId: String, dateKey: String): Flow<List<HydrationLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID pengguna tidak sesuai." }
        val path = "users/$uid/hydrationLogs"
        emitAll(
            db.collection("users").document(uid).collection("hydrationLogs")
                .whereEqualTo("dateKey", dateKey)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HydrationLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMetricSnapshots(userId: String): Flow<List<HealthMetricSnapshot>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID pengguna tidak sesuai." }
        val path = "users/$uid/metricSnapshots"
        emitAll(
            db.collection("users").document(uid).collection("metricSnapshots")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(12)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HealthMetricSnapshot::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeDailyLogs(userId: String): Flow<List<DailyWellnessLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID pengguna tidak sesuai." }
        val path = "users/$uid/dailyLogs"
        emitAll(
            db.collection("users").document(uid).collection("dailyLogs")
                .orderBy("dateKey", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DailyWellnessLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureInitialProfile(displayName: String): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val defaultProfile = UserHealthProfile(
                    userId = uid,
                    displayName = displayName.trim().take(60).ifBlank { "Muslim Sehat" }
                )
                docRef.set(defaultProfile.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveProfileUpdates(profile: UserHealthProfile): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(profile.toCreateMap(uid)).await()
            } else {
                val updates = mapOf(
                    "displayName" to profile.displayName.trim().take(60).ifBlank { "Muslim Sehat" },
                    "gender" to Gender.fromRaw(profile.gender).name,
                    "age" to profile.age.coerceIn(10L, 120L),
                    "heightCm" to profile.heightCm.coerceIn(100.0, 250.0),
                    "weightKg" to profile.weightKg.coerceIn(25.0, 300.0),
                    "neckCm" to profile.neckCm.coerceIn(20.0, 70.0),
                    "waistCm" to profile.waistCm.coerceIn(40.0, 200.0),
                    "hipCm" to profile.hipCm.coerceIn(50.0, 200.0),
                    "activityLevel" to ActivityLevel.fromRaw(profile.activityLevel).name,
                    "fitnessGoal" to FitnessGoal.fromRaw(profile.fitnessGoal).name,
                    "cityName" to profile.cityName.trim().take(60).ifBlank { "Jakarta" },
                    "latitude" to profile.latitude.coerceIn(-90.0, 90.0),
                    "longitude" to profile.longitude.coerceIn(-180.0, 180.0),
                    "dailyWaterTargetMl" to profile.dailyWaterTargetMl.coerceIn(1000L, 6000L),
                    "fastingActive" to profile.fastingActive,
                    "fastingType" to FastingType.fromRaw(profile.fastingType).name,
                    "remindersEnabled" to profile.remindersEnabled,
                    "transitionStyle" to TransitionStyle.fromRaw(profile.transitionStyle).name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addHydrationLog(
        dateKey: String,
        amountMl: Long,
        prayerWindow: PrayerWindow,
        note: String?
    ): Result<Unit> {
        var docPath = "users/unknown/hydrationLogs"
        return try {
            val uid = requireUserId()
            require(dateKey.length == 10) { "Format tanggal harus YYYY-MM-DD" }
            val clampedAmount = amountMl.coerceIn(50L, 2500L)
            val cleanNote = note?.trim()?.take(120)?.takeIf { it.isNotEmpty() }
            val docRef = db.collection("users").document(uid).collection("hydrationLogs").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "dateKey" to dateKey,
                "amountMl" to clampedAmount,
                "prayerWindow" to prayerWindow.name,
                "note" to cleanNote,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteHydrationLog(logId: String): Result<Unit> {
        var docPath = "users/unknown/hydrationLogs/$logId"
        return try {
            val uid = requireUserId()
            require(logId.isNotBlank()) { "ID log tidak boleh kosong" }
            val docRef = db.collection("users").document(uid).collection("hydrationLogs").document(logId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveMetricSnapshot(snapshot: HealthMetricSnapshot): Result<Unit> {
        var docPath = "users/unknown/metricSnapshots"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("metricSnapshots").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "bmi" to snapshot.bmi.coerceIn(5.0, 80.0),
                "bmr" to snapshot.bmr.coerceIn(500.0, 6000.0),
                "tdee" to snapshot.tdee.coerceIn(600.0, 8000.0),
                "bodyFatPercent" to snapshot.bodyFatPercent.coerceIn(2.0, 70.0),
                "idealWeightKg" to snapshot.idealWeightKg.coerceIn(25.0, 200.0),
                "waistToHeightRatio" to snapshot.waistToHeightRatio.coerceIn(0.2, 1.5),
                "weightKg" to snapshot.weightKg.coerceIn(25.0, 300.0),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertDailyLog(
        dateKey: String,
        fastingType: FastingType,
        fastingCompleted: Boolean,
        completedMeals: List<String>,
        completedWorkoutIds: List<String>,
        completedSunnahIds: List<String>,
        caloriesConsumed: Long,
        workoutMinutes: Long
    ): Result<Unit> {
        var docPath = "users/unknown/dailyLogs/$dateKey"
        return try {
            val uid = requireUserId()
            require(dateKey.length == 10) { "Format tanggal harus YYYY-MM-DD" }
            val docRef = db.collection("users").document(uid).collection("dailyLogs").document(dateKey)
            docPath = docRef.path
            val existing = docRef.get().await()
            val safeMeals = completedMeals.take(10)
            val safeWorkouts = completedWorkoutIds.take(15)
            val safeSunnah = completedSunnahIds.take(20)
            val safeCalories = caloriesConsumed.coerceIn(0L, 10000L)
            val safeMinutes = workoutMinutes.coerceIn(0L, 600L)

            if (!existing.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "fastingType" to fastingType.name,
                    "fastingCompleted" to fastingCompleted,
                    "completedMeals" to safeMeals,
                    "completedWorkoutIds" to safeWorkouts,
                    "completedSunnahIds" to safeSunnah,
                    "caloriesConsumed" to safeCalories,
                    "workoutMinutes" to safeMinutes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "fastingType" to fastingType.name,
                    "fastingCompleted" to fastingCompleted,
                    "completedMeals" to safeMeals,
                    "completedWorkoutIds" to safeWorkouts,
                    "completedSunnahIds" to safeSunnah,
                    "caloriesConsumed" to safeCalories,
                    "workoutMinutes" to safeMinutes,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
