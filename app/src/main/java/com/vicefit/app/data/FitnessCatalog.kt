package com.vicefit.app.data

import com.vicefit.app.model.ExerciseItem
import com.vicefit.app.model.RoutineDay
import com.vicefit.app.model.UserProfile
import com.vicefit.app.model.WorkoutCategory
import kotlin.math.pow
import kotlin.math.roundToInt

object FitnessCatalog {

    val allEquipment: List<String> = listOf(
        "Treadmill",
        "Stationary Bike",
        "Rowing Machine",
        "Stair Climber",
        "Cross Trainer / Elliptical",
        "Dumbbells",
        "Barbell & Rack",
        "Cable Machine",
        "Chest Press Machine",
        "Lat Pulldown Machine",
        "Leg Press Machine",
        "Leg Extension / Curl",
        "Pull-Up Bar & Dip Station",
        "Kettlebells",
        "Bodyweight / Mat"
    )

    val gymPresets: Map<String, Set<String>> = linkedMapOf(
        "PureGym" to setOf(
            "Treadmill", "Stationary Bike", "Rowing Machine", "Stair Climber",
            "Cross Trainer / Elliptical", "Dumbbells", "Barbell & Rack",
            "Cable Machine", "Chest Press Machine", "Lat Pulldown Machine",
            "Leg Press Machine", "Leg Extension / Curl", "Pull-Up Bar & Dip Station",
            "Kettlebells", "Bodyweight / Mat"
        ),
        "The Gym Group" to setOf(
            "Treadmill", "Stationary Bike", "Rowing Machine", "Cross Trainer / Elliptical",
            "Dumbbells", "Barbell & Rack", "Cable Machine", "Chest Press Machine",
            "Lat Pulldown Machine", "Leg Press Machine", "Pull-Up Bar & Dip Station",
            "Kettlebells", "Bodyweight / Mat"
        ),
        "JD Gyms" to setOf(
            "Treadmill", "Stair Climber", "Rowing Machine", "Stationary Bike",
            "Dumbbells", "Barbell & Rack", "Cable Machine", "Chest Press Machine",
            "Lat Pulldown Machine", "Leg Press Machine", "Leg Extension / Curl",
            "Pull-Up Bar & Dip Station", "Kettlebells", "Bodyweight / Mat"
        ),
        "Nuffield Health" to setOf(
            "Treadmill", "Stationary Bike", "Rowing Machine", "Cross Trainer / Elliptical",
            "Dumbbells", "Cable Machine", "Chest Press Machine", "Lat Pulldown Machine",
            "Leg Press Machine", "Kettlebells", "Bodyweight / Mat"
        ),
        "Bodybuilding / Independent Gym" to setOf(
            "Treadmill", "Stair Climber", "Dumbbells", "Barbell & Rack",
            "Cable Machine", "Chest Press Machine", "Lat Pulldown Machine",
            "Leg Press Machine", "Leg Extension / Curl", "Pull-Up Bar & Dip Station",
            "Bodyweight / Mat"
        ),
        "Home / Hotel Gym" to setOf(
            "Treadmill", "Dumbbells", "Kettlebells", "Bodyweight / Mat"
        )
    )

    val exercises: List<ExerciseItem> = listOf(
        ExerciseItem(
            id = "treadmill",
            name = "Treadmill",
            category = WorkoutCategory.CARDIO,
            muscleGroup = "Stamina & Cardiovascular",
            requiredEquipment = "Treadmill",
            baseMet = 8.5,
            meterGain = 0.45f,
            howToSteps = listOf(
                "Step onto the side rails first, clip the safety stop, and start at 3–4 km/h.",
                "Keep eyes forward, chest lifted, and shoulders relaxed.",
                "Land lightly midfoot under your hips with short, rhythmic strides.",
                "Swing arms bent at 90 degrees straight front-to-back."
            ),
            proTip = "Add a 1.0% incline to match outdoor wind drag and reduce knee strain."
        ),
        ExerciseItem(
            id = "bike",
            name = "Stationary Bike",
            category = WorkoutCategory.CARDIO,
            muscleGroup = "Quads / Calves / Stamina",
            requiredEquipment = "Stationary Bike",
            baseMet = 7.2,
            meterGain = 0.40f,
            howToSteps = listOf(
                "Adjust seat height to hip-bone level before mounting.",
                "Keep a slight 25° knee bend at the bottom of the stroke.",
                "Brace your core and pedal smoothly through full circles."
            ),
            proTip = "Raise resistance before increasing cadence so you stay planted."
        ),
        ExerciseItem(
            id = "rower",
            name = "Rowing Machine",
            category = WorkoutCategory.CARDIO,
            muscleGroup = "Full Body / Back / Stamina",
            requiredEquipment = "Rowing Machine",
            baseMet = 8.0,
            meterGain = 0.45f,
            howToSteps = listOf(
                "Strap feet securely across the widest part of each foot.",
                "Drive: legs push first (60%), lean back slightly (20%), pull bar to lower ribs (20%).",
                "Return: arms extend, hinge forward, then bend knees."
            ),
            proTip = "Keep damper around 4–5 for smooth resistance."
        ),
        ExerciseItem(
            id = "stair_climber",
            name = "Stair Climber",
            category = WorkoutCategory.CARDIO,
            muscleGroup = "Glutes / Quads / Endurance",
            requiredEquipment = "Stair Climber",
            baseMet = 9.0,
            meterGain = 0.50f,
            howToSteps = listOf(
                "Plant your whole foot flat on each step.",
                "Stay upright and use handrails only for light balance.",
                "Drive through heels to recruit glutes and quads."
            ),
            proTip = "Mix 2 min steady climbs with 1 min faster tempo."
        ),
        ExerciseItem(
            id = "elliptical",
            name = "Cross Trainer",
            category = WorkoutCategory.CARDIO,
            muscleGroup = "Low-Impact Cardio",
            requiredEquipment = "Cross Trainer / Elliptical",
            baseMet = 6.5,
            meterGain = 0.35f,
            howToSteps = listOf(
                "Keep heels flat on the footplates.",
                "Push and pull the moving handles evenly with your stride.",
                "Maintain tall posture and steady breathing."
            ),
            proTip = "Reverse pedal blocks target hamstrings and calves."
        ),
        ExerciseItem(
            id = "bicep_curls",
            name = "Bicep Curls",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Biceps & Forearms",
            requiredEquipment = "Dumbbells",
            baseMet = 4.5,
            meterGain = 0.35f,
            howToSteps = listOf(
                "Stand tall with palms facing forward and elbows pinned to ribs.",
                "Curl dumbbells toward shoulders without moving your upper arms.",
                "Squeeze biceps at the top and lower slowly over 2–3 seconds."
            ),
            proTip = "Drop 2 kg if your torso swings to get the weight up."
        ),
        ExerciseItem(
            id = "bench_press",
            name = "Bench Press",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Chest / Front Delts / Triceps",
            requiredEquipment = "Barbell & Rack",
            baseMet = 5.5,
            meterGain = 0.45f,
            howToSteps = listOf(
                "Plant feet flat, retract shoulder blades, and grip slightly wider than shoulders.",
                "Lower bar under control to mid-chest with elbows around 45°.",
                "Press back up to lockout with stacked wrists."
            ),
            proTip = "Tucking elbows slightly protects shoulder capsules."
        ),
        ExerciseItem(
            id = "chest_press_machine",
            name = "Seated Chest Press",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Chest & Triceps",
            requiredEquipment = "Chest Press Machine",
            baseMet = 4.8,
            meterGain = 0.38f,
            howToSteps = listOf(
                "Align handles with mid-chest and keep head/back against the pad.",
                "Press forward smoothly without locking out harshly.",
                "Return under control before the stack clanks."
            ),
            proTip = "Pause 1 second at peak contraction."
        ),
        ExerciseItem(
            id = "lat_pulldown",
            name = "Lat Pulldown",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Lats / Upper Back / Biceps",
            requiredEquipment = "Lat Pulldown Machine",
            baseMet = 5.0,
            meterGain = 0.40f,
            howToSteps = listOf(
                "Lock thighs under knee pads and lean back 10–15°.",
                "Pull elbows down toward pockets to upper collarbone.",
                "Extend arms back up for a controlled stretch."
            ),
            proTip = "Think of hands as hooks and drive with elbows."
        ),
        ExerciseItem(
            id = "cable_tricep_pushdown",
            name = "Tricep Pushdowns",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Triceps",
            requiredEquipment = "Cable Machine",
            baseMet = 4.2,
            meterGain = 0.32f,
            howToSteps = listOf(
                "Pin elbows tight against sides and brace core.",
                "Extend forearms down until straight, flaring rope ends.",
                "Return slowly without letting elbows drift forward."
            ),
            proTip = "Keep upper arms frozen throughout the set."
        ),
        ExerciseItem(
            id = "leg_press",
            name = "Leg Press",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Quads / Glutes / Hamstrings",
            requiredEquipment = "Leg Press Machine",
            baseMet = 6.0,
            meterGain = 0.45f,
            howToSteps = listOf(
                "Place feet mid-plate at shoulder width and keep lower back glued to pad.",
                "Lower sled until knees reach ~90° without tailbone lift.",
                "Press through mid-foot and heel."
            ),
            proTip = "Higher foot placement hits glutes/hamstrings more."
        ),
        ExerciseItem(
            id = "squats",
            name = "Barbell Squats",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Quads / Glutes / Core",
            requiredEquipment = "Barbell & Rack",
            baseMet = 6.5,
            meterGain = 0.50f,
            howToSteps = listOf(
                "Rest bar across upper traps, brace core, and set toes slightly out.",
                "Sit hips and knees back together with knees tracking toes.",
                "Descend to at least parallel, then drive up."
            ),
            proTip = "Breathe deep before each rep to keep torso rigid."
        ),
        ExerciseItem(
            id = "shoulder_press",
            name = "Shoulder Press",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Deltoids & Triceps",
            requiredEquipment = "Dumbbells",
            baseMet = 5.0,
            meterGain = 0.38f,
            howToSteps = listOf(
                "Hold dumbbells at ear level with elbows slightly forward.",
                "Press overhead smoothly without arching lower back.",
                "Lower back to ear level under control."
            ),
            proTip = "Keep ribs tucked down during the press."
        ),
        ExerciseItem(
            id = "pushups",
            name = "Push-Ups",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Chest / Shoulders / Core",
            requiredEquipment = "Bodyweight / Mat",
            baseMet = 4.5,
            meterGain = 0.32f,
            howToSteps = listOf(
                "Keep a straight plank from head to heels with hands outside shoulders.",
                "Lower chest close to floor with elbows at ~45°.",
                "Push up while keeping glutes and abs braced."
            ),
            proTip = "Look slightly ahead of your hands for neutral neck alignment."
        )
    )

    fun estimateCalories(
        exercise: ExerciseItem,
        profile: UserProfile,
        durationMinutes: Int,
        pace: com.vicefit.app.model.CardioPace?,
        weightKg: Double,
        reps: Int,
        sets: Int
    ): Int {
        val bodyWeight = profile.weightKg.coerceAtLeast(35.0)
        val ageFactor = (1.0 - ((profile.age - 25).coerceIn(-10, 50) * 0.0025)).coerceIn(0.82, 1.05)

        return if (exercise.category == WorkoutCategory.CARDIO) {
            val mult = pace?.metMultiplier ?: 1.0
            val effectiveMet = exercise.baseMet * mult
            val hours = durationMinutes.coerceAtLeast(1) / 60.0
            (effectiveMet * bodyWeight * hours * ageFactor).roundToInt()
        } else {
            val effectiveMinutes = (sets * (reps * 0.08 + 1.2)).coerceAtLeast(durationMinutes.toDouble())
            val loadBoost = 1.0 + ((weightKg / bodyWeight).coerceIn(0.0, 2.0) * 0.35)
            val effectiveMet = exercise.baseMet * loadBoost
            (effectiveMet * bodyWeight * (effectiveMinutes / 60.0) * ageFactor).roundToInt()
        }
    }

    fun estimatePostWorkoutWeight(
        profile: UserProfile,
        caloriesBurned: Int,
        durationMinutes: Int,
        isCardio: Boolean
    ): Double {
        val tissueLossKg = caloriesBurned / 7700.0
        val sweatLossKg = (durationMinutes / 60.0) * (if (isCardio) 0.45 else 0.22)
        val updated = (profile.weightKg - tissueLossKg - sweatLossKg).coerceAtLeast(30.0)
        return (updated * 100.0).roundToInt() / 100.0
    }

    fun calculateBmi(profile: UserProfile): Double {
        val hMeters = (profile.heightCm.coerceIn(120, 230)) / 100.0
        val bmi = profile.weightKg / hMeters.pow(2)
        return (bmi * 10.0).roundToInt() / 10.0
    }

    fun buildRoutine(availableEquipment: Set<String>): List<RoutineDay> {
        fun pickAvailable(preferredIds: List<String>, fallbackCategory: WorkoutCategory): List<String> {
            val matched = preferredIds.filter { id ->
                val ex = exercises.find { it.id == id }
                ex != null && (availableEquipment.isEmpty() || availableEquipment.contains(ex.requiredEquipment))
            }
            if (matched.isNotEmpty()) return matched
            return exercises
                .filter { it.category == fallbackCategory && (availableEquipment.isEmpty() || availableEquipment.contains(it.requiredEquipment)) }
                .take(2)
                .map { it.id }
                .ifEmpty { exercises.filter { it.category == fallbackCategory }.take(2).map { it.id } }
        }

        return listOf(
            RoutineDay(1, "Monday", "Upper Strength & Arms", false, "STRENGTH",
                pickAvailable(listOf("bench_press", "chest_press_machine", "shoulder_press", "bicep_curls", "pushups"), WorkoutCategory.MUSCLE)),
            RoutineDay(2, "Tuesday", "Leonida Cardio Burn", false, "CARDIO",
                pickAvailable(listOf("treadmill", "stair_climber", "bike"), WorkoutCategory.CARDIO)),
            RoutineDay(3, "Wednesday", "Recovery & Rest Window", true, "REST", emptyList()),
            RoutineDay(4, "Thursday", "Back, Pull & Biceps", false, "STRENGTH",
                pickAvailable(listOf("lat_pulldown", "bicep_curls", "rower"), WorkoutCategory.MUSCLE)),
            RoutineDay(5, "Friday", "Legs & Power Output", false, "STRENGTH",
                pickAvailable(listOf("squats", "leg_press", "elliptical"), WorkoutCategory.MUSCLE)),
            RoutineDay(6, "Saturday", "Hybrid Conditioning", false, "HYBRID",
                pickAvailable(listOf("rower", "treadmill", "cable_tricep_pushdown", "pushups"), WorkoutCategory.CARDIO)),
            RoutineDay(7, "Sunday", "Full Rest & Recharge", true, "REST", emptyList())
        )
    }
}
