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
                "Step onto the side rails first, attach safety clip, and begin at a brisk walk (3–4 km/h).",
                "Look straight ahead—not down at the console—keeping shoulders relaxed and chest tall.",
                "Land lightly midfoot underneath your center of gravity with quick, controlled steps.",
                "Keep elbows bent at 90 degrees, swinging arms straight forward and back."
            ),
            proTip = "Set a 1.0% incline to match outdoor running mechanics and reduce knee joint stress."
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
                "Set saddle height level with your hip bone when standing beside the frame.",
                "At the bottom of the pedal stroke, your knee should keep a slight 25° bend.",
                "Brace your core, rest hands lightly on the bars, and pedal smoothly through the full circle."
            ),
            proTip = "Dial up resistance before spinning faster so you stay planted in the saddle."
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
                "Tighten foot straps across the ball of each foot.",
                "Drive order: Push hard with legs (60%), lean torso back slightly (20%), pull handle to lower ribs (20%).",
                "Return order: Extend arms forward first, hinge torso forward, then slide knees in."
            ),
            proTip = "Keep damper around 4–5 for clean stroke power rather than setting it to 10."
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
                "Place your whole foot flat on each step rather than balancing on tiptoes.",
                "Keep upright posture; touch side rails lightly for balance instead of leaning on them.",
                "Push through your heels on every step to maximize glute recruitment."
            ),
            proTip = "Alternate 2 mins steady climb with 1 min fast climb to fill your Cardio meter fast."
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
                "Keep heels flat on the footplates throughout the stride.",
                "Actively push and pull the moving handles to work upper and lower body together.",
                "Maintain an upright spine and steady breathing cadence."
            ),
            proTip = "Reverse pedal direction for 2-minute blocks to fire up hamstrings."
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
                "Stand tall with feet shoulder-width apart and palms facing forward.",
                "Lock elbows tight against your ribs—only your forearms should hinge upward.",
                "Curl dumbbells to shoulder height, squeeze biceps hard for 1 second at the top.",
                "Lower slowly over 2–3 seconds to full extension without swinging your back."
            ),
            proTip = "If your torso rocks backward to lift the weight, drop down 2 kg for stricter form."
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
                "Lie flat on the bench with eyes directly beneath the bar and feet planted solidly.",
                "Retract shoulder blades together and down into the pad for a stable upper-back arch.",
                "Lower bar under control to mid-chest with elbows tucked at roughly 45°.",
                "Drive the bar straight up until elbows reach full lockout."
            ),
            proTip = "Keep wrists stacked directly over forearms instead of letting them bend back."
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
                "Adjust seat height so handles line up with mid-chest.",
                "Keep head and upper back firmly pressed against the pad.",
                "Press handles forward smoothly and control the return without letting weights slam."
            ),
            proTip = "Hold peak contraction for 1 full second on every rep."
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
                "Secure thighs tightly under the knee pad and grip slightly wider than shoulder-width.",
                "Lift chest and lean back roughly 10–15 degrees.",
                "Pull elbows down toward your pockets until the bar reaches your upper collarbone.",
                "Extend arms back up under control for a full lat stretch."
            ),
            proTip = "Focus on driving elbows down rather than pulling with your hands."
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
                "Pin elbows tight against your sides and brace your core.",
                "Press the rope or bar down until arms are completely straight.",
                "Flare the rope ends apart at the bottom for maximum tricep squeeze."
            ),
            proTip = "Keep upper arms frozen—zero shoulder swinging."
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
                "Set feet shoulder-width apart in the center of the footplate.",
                "Unlatch safety catches and lower sled until knees hit a 90° bend.",
                "Keep hips and lower back glued to the pad—never let your tailbone curl up.",
                "Drive through mid-foot and heel without violently snapping knees at lockout."
            ),
            proTip = "Higher foot placement shifts emphasis to glutes/hamstrings; lower targets quads."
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
                "Rest barbell across upper traps (never on the neck) and brace your core tight.",
                "Stand shoulder-width apart with toes turned out 15–30°.",
                "Break at hips and knees together, keeping chest proud and knees tracking over toes.",
                "Descend to at least parallel, then drive forcefully back up."
            ),
            proTip = "Inhale deep into your diaphragm before descending and exhale through the top."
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
                "Sit upright with back supported, holding dumbbells at ear height.",
                "Angle elbows slightly forward (~30°) to protect shoulder joints.",
                "Press overhead until arms lock out smoothly without clanking weights."
            ),
            proTip = "Keep ribs tucked down so your lower back stays neutral."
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
                "Place hands just outside shoulder-width in a rigid straight-line plank.",
                "Lower chest close to the floor with elbows tucked at ~45°.",
                "Push floor away while keeping glutes and abs braced."
            ),
            proTip = "Keep neck neutral by looking a few inches ahead of your hands."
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
