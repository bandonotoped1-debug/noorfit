package com.example.domain

import com.example.data.FitnessGoal
import com.example.data.PrayerWindow
import kotlin.math.roundToInt

data class HydrationSlotPlan(
    val id: String,
    val title: String,
    val timeLabel: String,
    val prayerWindow: PrayerWindow,
    val targetMl: Int,
    val guidance: String
)

data class MealPlanItem(
    val id: String,
    val title: String,
    val timingLabel: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val menuDescription: String,
    val sunnahHighlight: String
)

data class WorkoutPlanItem(
    val id: String,
    val title: String,
    val timingLabel: String,
    val durationMinutes: Int,
    val intensityLabel: String,
    val description: String,
    val prayerSynergy: String
)

data class SunnahHabitItem(
    val id: String,
    val title: String,
    val timeHint: String,
    val benefit: String
)

data class CuratedGuideArticle(
    val id: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val summary: String,
    val keySteps: List<String>,
    val referenceNote: String
)

object HydrationAndPlanEngine {

    fun buildHydrationSchedule(
        targetMl: Int,
        fastingActive: Boolean,
        schedule: DailyPrayerSchedule
    ): List<HydrationSlotPlan> {
        return if (fastingActive) {
            val maghribPlus15 = PrayerAndHijriEngine.formatMinutes(schedule.maghrib.minutesFromMidnight + 20)
            val malamTime = PrayerAndHijriEngine.formatMinutes(schedule.isya.minutesFromMidnight + 75)
            val sahurEarly = PrayerAndHijriEngine.formatMinutes(schedule.imsak.minutesFromMidnight - 45)
            listOf(
                HydrationSlotPlan(
                    id = "iftar_open",
                    title = "Tegukan Berbuka",
                    timeLabel = schedule.maghrib.formattedTime,
                    prayerWindow = PrayerWindow.MAGHRIB_IFTAR,
                    targetMl = (targetMl * 0.18).roundToInt(),
                    guidance = "Awali dengan air suhu ruang & 3 butir kurma sebelum makan berat."
                ),
                HydrationSlotPlan(
                    id = "post_maghrib",
                    title = "Pasca Sholat Maghrib",
                    timeLabel = maghribPlus15,
                    prayerWindow = PrayerWindow.MAGHRIB_IFTAR,
                    targetMl = (targetMl * 0.16).roundToInt(),
                    guidance = "Memulihkan cairan tubuh bertahap sebelum makan malam."
                ),
                HydrationSlotPlan(
                    id = "post_isya",
                    title = "Pasca Sholat Isya",
                    timeLabel = schedule.isya.formattedTime,
                    prayerWindow = PrayerWindow.ISYA,
                    targetMl = (targetMl * 0.18).roundToInt(),
                    guidance = "Hidrasi optimal setelah ibadah malam & aktivitas ringan."
                ),
                HydrationSlotPlan(
                    id = "before_sleep",
                    title = "Sebelum Tidur",
                    timeLabel = malamTime,
                    prayerWindow = PrayerWindow.MALAM,
                    targetMl = (targetMl * 0.14).roundToInt(),
                    guidance = "Menjaga hidrasi seluler selama istirahat malam."
                ),
                HydrationSlotPlan(
                    id = "sahur_start",
                    title = "Bangun Sahur",
                    timeLabel = sahurEarly,
                    prayerWindow = PrayerWindow.SAHUR,
                    targetMl = (targetMl * 0.18).roundToInt(),
                    guidance = "Minum perlahan 3 tegukan saat bangun untuk aktivasi metabolisme."
                ),
                HydrationSlotPlan(
                    id = "imsak_close",
                    title = "Penutup Jelang Imsak",
                    timeLabel = schedule.imsak.formattedTime,
                    prayerWindow = PrayerWindow.SAHUR,
                    targetMl = (targetMl * 0.16).roundToInt(),
                    guidance = "Cukupi cadangan cairan sebelum azan Subuh berkumandang."
                )
            )
        } else {
            val tidurTime = PrayerAndHijriEngine.formatMinutes(schedule.isya.minutesFromMidnight + 90)
            listOf(
                HydrationSlotPlan(
                    id = "subuh_morning",
                    title = "Bangun & Pasca Subuh",
                    timeLabel = schedule.subuh.formattedTime,
                    prayerWindow = PrayerWindow.SUBUH,
                    targetMl = (targetMl * 0.18).roundToInt(),
                    guidance = "Rehidrasi setelah tidur malam, duduk tenang dengan Basmalah."
                ),
                HydrationSlotPlan(
                    id = "dhuha_focus",
                    title = "Waktu Dhuha",
                    timeLabel = schedule.dhuha.formattedTime,
                    prayerWindow = PrayerWindow.DHUHA,
                    targetMl = (targetMl * 0.16).roundToInt(),
                    guidance = "Menjaga fokus kerja & metabolisme pagi tetap prima."
                ),
                HydrationSlotPlan(
                    id = "dzuhur_pause",
                    title = "Jeda Dzuhur",
                    timeLabel = schedule.dzuhur.formattedTime,
                    prayerWindow = PrayerWindow.DZUHUR,
                    targetMl = (targetMl * 0.18).roundToInt(),
                    guidance = "Segelas sebelum wudhu & segelas setelah makan siang."
                ),
                HydrationSlotPlan(
                    id = "ashar_recharge",
                    title = "Jeda Ashar",
                    timeLabel = schedule.ashar.formattedTime,
                    prayerWindow = PrayerWindow.ASHAR,
                    targetMl = (targetMl * 0.18).roundToInt(),
                    guidance = "Mencegah kelelahan sore dan mendukung persiapan olahraga."
                ),
                HydrationSlotPlan(
                    id = "maghrib_evening",
                    title = "Pasca Maghrib",
                    timeLabel = schedule.maghrib.formattedTime,
                    prayerWindow = PrayerWindow.MAGHRIB_IFTAR,
                    targetMl = (targetMl * 0.15).roundToInt(),
                    guidance = "Hidrasi ringan menjelang makan malam awal."
                ),
                HydrationSlotPlan(
                    id = "isya_rest",
                    title = "Isya & Sebelum Tidur",
                    timeLabel = tidurTime,
                    prayerWindow = PrayerWindow.ISYA,
                    targetMl = (targetMl * 0.15).roundToInt(),
                    guidance = "Penutup hidrasi malam tanpa mengganggu kualitas tidur."
                )
            )
        }
    }

    fun buildNutritionPlan(
        metrics: ComputedHealthMetrics,
        goal: FitnessGoal,
        fastingActive: Boolean,
        schedule: DailyPrayerSchedule
    ): List<MealPlanItem> {
        val totalCal = metrics.targetCalories
        val p = metrics.proteinGrams
        val c = metrics.carbsGrams
        val f = metrics.fatGrams

        return if (fastingActive) {
            listOf(
                MealPlanItem(
                    id = "meal_sahur",
                    title = "Sahur Penuh Berkah",
                    timingLabel = "${PrayerAndHijriEngine.formatMinutes(schedule.imsak.minutesFromMidnight - 40)} - ${schedule.imsak.formattedTime}",
                    calories = (totalCal * 0.38).roundToInt(),
                    proteinG = (p * 0.40).roundToInt(),
                    carbsG = (c * 0.38).roundToInt(),
                    fatG = (f * 0.40).roundToInt(),
                    menuDescription = when (goal) {
                        FitnessGoal.CUTTING -> "3 butir telur rebus, oatmeal gandum utuh, alpukat, & 2 kurma."
                        FitnessGoal.BULKING -> "Nasi merah/basmati, dada ayam panggang minyak zaitun, tumis bayam, & susu kurma."
                        FitnessGoal.MAINTENANCE -> "Omelet sayur minyak zaitun, roti gandum/beras merah, yogurt, & 3 kurma."
                    },
                    sunnahHighlight = "Mengakhirkan sahur menjaga glukosa stabil sepanjang puasa."
                ),
                MealPlanItem(
                    id = "meal_iftar_light",
                    title = "Takjil & Berbuka Sunnah",
                    timingLabel = schedule.maghrib.formattedTime,
                    calories = (totalCal * 0.22).roundToInt(),
                    proteinG = (p * 0.15).roundToInt(),
                    carbsG = (c * 0.30).roundToInt(),
                    fatG = (f * 0.15).roundToInt(),
                    menuDescription = "3 butir kurma Ajwa/Medjool, segelas air hangat madu, & buah potong segar.",
                    sunnahHighlight = "Berbuka segera saat azan Maghrib dengan kurma & air sebelum sholat."
                ),
                MealPlanItem(
                    id = "meal_dinner_post_maghrib",
                    title = "Makan Utama Pasca Maghrib",
                    timingLabel = PrayerAndHijriEngine.formatMinutes(schedule.maghrib.minutesFromMidnight + 30),
                    calories = (totalCal * 0.40).roundToInt(),
                    proteinG = (p * 0.45).roundToInt(),
                    carbsG = (c * 0.32).roundToInt(),
                    fatG = (f * 0.45).roundToInt(),
                    menuDescription = when (goal) {
                        FitnessGoal.CUTTING -> "Ikan kembung/salmon bakar, sup bening sayuran, tempe kukus, & lalapan."
                        FitnessGoal.BULKING -> "Daging/ayam panggang rempah, ubi/nasi hangat, tempe, & salad zaitun."
                        FitnessGoal.MAINTENANCE -> "Ikan atau ayam panggang, nasi merah secukupnya, sayuran hijau, & zaitun."
                    },
                    sunnahHighlight = "Berhenti makan sebelum kenyang (aturan 1/3 makanan, 1/3 air, 1/3 nafas)."
                )
            )
        } else {
            listOf(
                MealPlanItem(
                    id = "meal_breakfast",
                    title = "Sarapan Berenergi",
                    timingLabel = "Pasca Subuh (${PrayerAndHijriEngine.formatMinutes(schedule.terbit.minutesFromMidnight + 15)})",
                    calories = (totalCal * 0.28).roundToInt(),
                    proteinG = (p * 0.28).roundToInt(),
                    carbsG = (c * 0.30).roundToInt(),
                    fatG = (f * 0.28).roundToInt(),
                    menuDescription = "Telur rebus/dadar zaitun, roti gandum atau bubur gandum, madu murni & 2 kurma.",
                    sunnahHighlight = "Madu & kurma memberi energi bersih tanpa lonjakan gula berlebih."
                ),
                MealPlanItem(
                    id = "meal_lunch",
                    title = "Makan Siang Seimbang",
                    timingLabel = "Pasca Dzuhur (${PrayerAndHijriEngine.formatMinutes(schedule.dzuhur.minutesFromMidnight + 25)})",
                    calories = (totalCal * 0.37).roundToInt(),
                    proteinG = (p * 0.38).roundToInt(),
                    carbsG = (c * 0.38).roundToInt(),
                    fatG = (f * 0.35).roundToInt(),
                    menuDescription = when (goal) {
                        FitnessGoal.CUTTING -> "Dada ayam/ikan bakar, porsi sayur 50% piring, tahu tempe, nasi secukupnya."
                        FitnessGoal.BULKING -> "Ayam/daging tanpa lemak, nasi basmati, tempe bacem sehat, & tumis brokoli."
                        FitnessGoal.MAINTENANCE -> "Ikan laut/ayam, nasi hangat porsi moderat, sayur bening, & minyak zaitun."
                    },
                    sunnahHighlight = "Makan bersama dengan tenang, mengunyah perlahan & bersyukur."
                ),
                MealPlanItem(
                    id = "meal_snack",
                    title = "Selingan Sore",
                    timingLabel = "Jeda Ashar (${PrayerAndHijriEngine.formatMinutes(schedule.ashar.minutesFromMidnight + 15)})",
                    calories = (totalCal * 0.12).roundToInt(),
                    proteinG = (p * 0.12).roundToInt(),
                    carbsG = (c * 0.12).roundToInt(),
                    fatG = (f * 0.14).roundToInt(),
                    menuDescription = "Segenggam kacang almond/kenari, buah delima/apel, atau Greek yogurt.",
                    sunnahHighlight = "Buah-buahan alami kaya antioksidan & serat prebiotik."
                ),
                MealPlanItem(
                    id = "meal_dinner",
                    title = "Makan Malam Ringan",
                    timingLabel = "Pra Isya (${PrayerAndHijriEngine.formatMinutes(schedule.maghrib.minutesFromMidnight + 30)})",
                    calories = (totalCal * 0.23).roundToInt(),
                    proteinG = (p * 0.22).roundToInt(),
                    carbsG = (c * 0.20).roundToInt(),
                    fatG = (f * 0.23).roundToInt(),
                    menuDescription = "Sup ayam/ikan jahe hangat, sayuran kukus, & labu atau ubi rebus.",
                    sunnahHighlight = "Makan malam awal memudahkan tidur nyenyak pasca sholat Isya."
                )
            )
        }
    }

    fun buildWorkoutPlan(
        goal: FitnessGoal,
        fastingActive: Boolean,
        schedule: DailyPrayerSchedule
    ): List<WorkoutPlanItem> {
        return if (fastingActive) {
            val preIftar = PrayerAndHijriEngine.formatMinutes(schedule.maghrib.minutesFromMidnight - 35)
            val postIsya = PrayerAndHijriEngine.formatMinutes(schedule.isya.minutesFromMidnight + 25)
            listOf(
                WorkoutPlanItem(
                    id = "wo_fast_morning",
                    title = "Mobilitas & Jalan Pagi Ringan",
                    timingLabel = "Pasca Subuh (${schedule.terbit.formattedTime})",
                    durationMinutes = 20,
                    intensityLabel = "Rendah",
                    description = "Jalan santai 20 menit, peregangan bahu, pinggul, & pernapasan diafragma.",
                    prayerSynergy = "Udara pagi pasca Subuh menyegarkan paru tanpa menguras glikogen."
                ),
                WorkoutPlanItem(
                    id = "wo_fast_pre_iftar",
                    title = "Pembakaran Lemak Jelang Berbuka",
                    timingLabel = "$preIftar (35 mnt sebelum Maghrib)",
                    durationMinutes = 25,
                    intensityLabel = "Sedang-Ringan",
                    description = "Zone-2 brisk walk, core stability, & bodyweight mobility ringan.",
                    prayerSynergy = "Selesai tepat sebelum waktu berbuka sehingga dehidrasi langsung terganti."
                ),
                WorkoutPlanItem(
                    id = "wo_fast_post_isya",
                    title = "Latihan Kekuatan Terkontrol",
                    timingLabel = "Pasca Isya ($postIsya)",
                    durationMinutes = if (goal == FitnessGoal.BULKING) 35 else 25,
                    intensityLabel = "Sedang",
                    description = "Push-up, squat, lunges, plank, & resistance band setelah tubuh terhidrasi.",
                    prayerSynergy = "Energi optimal pasca berbuka untuk menjaga massa otot tetap kuat."
                )
            )
        } else {
            val morningTime = PrayerAndHijriEngine.formatMinutes(schedule.terbit.minutesFromMidnight + 10)
            val afternoonTime = PrayerAndHijriEngine.formatMinutes(schedule.ashar.minutesFromMidnight + 20)
            listOf(
                WorkoutPlanItem(
                    id = "wo_reg_morning",
                    title = "Kardio Pagi & Sinar Dhuha",
                    timingLabel = "$morningTime - ${schedule.dhuha.formattedTime}",
                    durationMinutes = 25,
                    intensityLabel = "Sedang",
                    description = "Jalan cepat atau jogging ringan, skipping, & paparan sinar matahari pagi.",
                    prayerSynergy = "Mendukung ritme sirkadian & sintesis Vitamin D alami."
                ),
                WorkoutPlanItem(
                    id = "wo_reg_ashar",
                    title = when (goal) {
                        FitnessGoal.CUTTING -> "HIIT & Metabolik Pembakar Lemak"
                        FitnessGoal.BULKING -> "Latihan Kekuatan & Hipertrofi"
                        FitnessGoal.MAINTENANCE -> "Kebugaran Fungsional & Core"
                    },
                    timingLabel = "Pasca Ashar ($afternoonTime)",
                    durationMinutes = 35,
                    intensityLabel = if (goal == FitnessGoal.CUTTING) "Tinggi" else "Sedang-Tinggi",
                    description = "Kombinasi squat, push-up, pull/row, plank, & interval kardio terukur.",
                    prayerSynergy = "Suhu inti tubuh & kekuatan otot berada di puncaknya sore hari."
                ),
                WorkoutPlanItem(
                    id = "wo_reg_evening",
                    title = "Peregangan & Relaksasi Tulang Belakang",
                    timingLabel = "Pasca Isya (${PrayerAndHijriEngine.formatMinutes(schedule.isya.minutesFromMidnight + 20)})",
                    durationMinutes = 15,
                    intensityLabel = "Pemulihan",
                    description = "Stretching punggung, paha belakang, & pernapasan tenang sebelum tidur.",
                    prayerSynergy = "Menyiapkan tubuh untuk tidur berkualitas & bangun Tahajud."
                )
            )
        }
    }

    val sunnahHabits = listOf(
        SunnahHabitItem("sunnah_water", "Minum duduk dengan 3 tegukan & Basmalah", "Setiap minum", "Mengoptimalkan penyerapan lambung & ketenangan saraf"),
        SunnahHabitItem("sunnah_siwak", "Menjaga kebersihan mulut (Siwak / Sikat)", "Setiap sebelum sholat", "Menjaga kesehatan oral & kesegaran ibadah"),
        SunnahHabitItem("sunnah_qailulah", "Qailulah (Tidur singkat 15-20 menit)", "Jelang / Pasca Dzuhur", "Memulihkan fokus kognitif & persiapan qiyamul lail"),
        SunnahHabitItem("sunnah_one_third", "Berhenti makan sebelum kenyang (1/3 lambung)", "Setiap makan utama", "Menjaga berat badan ideal & kesehatan pencernaan"),
        SunnahHabitItem("sunnah_walk", "Berjalan kaki menuju aktivitas / masjid", "Harian", "Menambah langkah harian & kesehatan kardiovaskular"),
        SunnahHabitItem("sunnah_sleep_early", "Tidur lebih awal pasca Isya", "Malam hari", "Menjaga hormon pemulihan & kebugaran Subuh")
    )

    val curatedGuides = listOf(
        CuratedGuideArticle(
            id = "guide_thibbun",
            category = "Thibbun Nabawi",
            title = "Pilar Nutrisi Nabawi & Keseimbangan Porsi",
            subtitle = "Sepertiga makanan, sepertiga air, sepertiga ruang nafas",
            summary = "Prinsip makan Rasulullah SAW mencegah lonjakan insulin berlebih, memperbaiki sensitivitas metabolisme, dan menjaga vitalitas tubuh.",
            keySteps = listOf(
                "Awali makan dengan doa, duduk tegak, dan kunyah makanan 20-30 kali.",
                "Sertakan pangan berkah: 3-7 butir kurma, madu murni, minyak zaitun extra virgin, dan habbatussauda.",
                "Hindari makan terburu-buru atau makan berat tepat sebelum tidur malam."
            ),
            referenceNote = "HR. Tirmidzi No. 2380 — Proporsi lambung terbaik"
        ),
        CuratedGuideArticle(
            id = "guide_hydration",
            category = "Hidrasi Islami",
            title = "Sinkronisasi Minum Air dengan Waktu Sholat",
            subtitle = "Menjadikan waktu wudhu & jeda sholat sebagai alarm hidrasi",
            summary = "Mengaitkan kebiasaan minum dengan lima waktu sholat mencegah dehidrasi ringan yang sering memicu sakit kepala dan kelelahan.",
            keySteps = listOf(
                "Hari biasa: minum 1 gelas setelah bangun/Subuh, Dhuha, Dzuhur, Ashar, Maghrib, dan sebelum tidur.",
                "Hari puasa (Senin-Kamis / Ayyamul Bidh): distribusikan 100% target air antara Maghrib hingga Imsak.",
                "Minum dalam keadaan duduk, bernafas di luar gelas sebanyak 3 kali tegukan."
            ),
            referenceNote = "HR. Muslim No. 2028 — Adab minum 3 kali nafas"
        ),
        CuratedGuideArticle(
            id = "guide_fasting",
            category = "Puasa & Metabolik",
            title = "Manfaat Puasa Senin-Kamis & Ayyamul Bidh",
            subtitle = "Detoksifikasi seluler (autofagi) selaras kalender Hijriah",
            summary = "Puasa intermiten sesuai Sunnah—Senin, Kamis, dan tanggal 13, 14, 15 Hijriah—terbukti meningkatkan sensitivitas insulin dan pembaruan sel.",
            keySteps = listOf(
                "Pastikan sahur mengandung protein lambat cerna (telur, ikan, oats) serta serat agar kenyang lebih lama.",
                "Saat berbuka, mulai dengan air & kurma lalu beri jeda sholat Maghrib sebelum makan utama.",
                "Lakukan olahraga intensitas ringan-sedang 30-45 menit menjelang berbuka atau setelah Isya."
            ),
            referenceNote = "HR. Tirmidzi & An-Nasa'i — Puasa 3 hari setiap bulan Hijriah"
        ),
        CuratedGuideArticle(
            id = "guide_circadian",
            category = "Sirkadian & Tidur",
            title = "Ritme Sirkadian Muslim: Subuh, Qailulah & Tidur Awal",
            subtitle = "Menyelaraskan hormon tubuh dengan pergerakan matahari",
            summary = "Bangun sebelum Subuh dan tidur segera setelah Isya selaras dengan puncak melatonin alami, sementara Qailulah singkat siang hari mengoptimalkan kewaspadaan.",
            keySteps = listOf(
                "Redupkan cahaya biru 45 menit setelah Isya agar tubuh cepat masuk fase tidur dalam.",
                "Lakukan Qailulah 15-20 menit di sekitar waktu Dzuhur (jangan lebih dari 30 menit).",
                "Dapatkan cahaya matahari pagi selama 10-15 menit setelah terbit/Dhuha."
            ),
            referenceNote = "Prinsip Qailulah & Larangan begadang tanpa keperluan pasca Isya"
        ),
        CuratedGuideArticle(
            id = "guide_fitness",
            category = "Olahraga Muslim",
            title = "Kebugaran Jasmani Sebagai Amanah Ibadah",
            subtitle = "Mukmin yang kuat lebih baik dan lebih dicintai Allah",
            summary = "Tubuh yang bugar memampukan kekhusyukan sholat berdiri lama, haji/umrah, dan produktivitas harian.",
            keySteps = listOf(
                "Kombinasikan jalan kaki cepat (150 menit/minggu) dengan latihan kekuatan 2-3 kali sepekan.",
                "Jaga postur tulang belakang dengan latihan core & mobilitas pinggul agar nyaman saat rukuk dan sujud.",
                "Selalu perhatikan pemulihan: hidrasi cukup, protein tercukupi, dan tidur berkualitas."
            ),
            referenceNote = "HR. Muslim No. 2664 — Keutamaan mukmin yang kuat"
        )
    )
}
