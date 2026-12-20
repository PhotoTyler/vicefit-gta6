package com.vicefit.app.data

import com.vicefit.app.R
import com.vicefit.app.model.*
import kotlin.math.pow
import kotlin.math.roundToInt

object FitnessCatalog {

    val allEquipment: List<String> = listOf(
        "Treadmill",
        "Stationary Bike",
        "Rowing Machine",
        "Stair Climber",
        "Cross Trainer / Elliptical",
        "Punching Bag",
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
            "Treadmill", "Stair Climber", "Rowing Machine", "Stationary Bike", "Punching Bag",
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
            "Treadmill", "Stair Climber", "Punching Bag", "Dumbbells", "Barbell & Rack",
            "Cable Machine", "Chest Press Machine", "Lat Pulldown Machine",
            "Leg Press Machine", "Leg Extension / Curl", "Pull-Up Bar & Dip Station",
            "Bodyweight / Mat"
        ),
        "Home / Hotel Gym" to setOf(
            "Treadmill", "Punching Bag", "Dumbbells", "Barbell & Rack", "Kettlebells", "Bodyweight / Mat"
        ),
        "Dynamix Fitness (Vice)" to allEquipment.toSet(),
        "Muscle Sands (Ocean Beach)" to setOf(
            "Punching Bag", "Dumbbells", "Barbell & Rack", "Pull-Up Bar & Dip Station",
            "Kettlebells", "Bodyweight / Mat"
        )
    )

    val exercises: List<ExerciseItem> = listOf(
        // ==================== CARDIO ====================
        ExerciseItem(
            id = "treadmill",
            name = "Treadmill",
            category = WorkoutCategory.CARDIO,
            muscleGroup = "Stamina & Cardiovascular",
            primaryMuscles = listOf("Quads", "Calves", "Heart"),
            requiredEquipment = "Treadmill",
            photoRes = R.drawable.photo_treadmill,
            formFrames = listOf(
                R.drawable.anim_treadmill_1,
                R.drawable.anim_treadmill_2,
                R.drawable.anim_treadmill_3,
                R.drawable.anim_treadmill_4
            ),
            phaseLabels = listOf("R STRIKE", "MID-FLIGHT", "L STRIKE", "TOE-OFF"),
            baseMet = 8.5,
            meterGain = 0.42f,
            defaultSets = 1,
            defaultReps = 20,
            tempoCue = "Midfoot Cadence • 1% Incline",
            howToSteps = listOf(
                "Step onto the side rails first, clip the safety stop, and build smoothly from 4 km/h.",
                "Keep eyes forward, ribs stacked over hips, and shoulders relaxed away from ears.",
                "Land lightly midfoot under your center of mass with short, quiet strides.",
                "Drive arms bent at 90° straight front-to-back to lock in breathing rhythm."
            ),
            proTip = "Set a 1.0% incline to match outdoor wind drag and take load off your knees."
        ),
        ExerciseItem(
            id = "bike",
            name = "Stationary Bike",
            category = WorkoutCategory.CARDIO,
            muscleGroup = "Quads / Calves / Stamina",
            primaryMuscles = listOf("Quads", "Glutes", "Calves"),
            requiredEquipment = "Stationary Bike",
            photoRes = R.drawable.photo_bike,
            phaseLabels = listOf("TOP DEAD", "POWER PUSH", "BOTTOM", "PULL BACK"),
            baseMet = 7.2,
            meterGain = 0.38f,
            defaultSets = 1,
            defaultReps = 25,
            tempoCue = "80–95 RPM Smooth Circles",
            howToSteps = listOf(
                "Set saddle height to hip-bone level before clipping in or tightening straps.",
                "Maintain a slight 25° bend in your knee at the very bottom of the pedal stroke.",
                "Brace your core, keep shoulders light on the bars, and pull through full circles."
            ),
            proTip = "Add resistance before chasing higher RPM so your hips never bounce on the saddle."
        ),
        ExerciseItem(
            id = "rower",
            name = "Rowing Machine",
            category = WorkoutCategory.CARDIO,
            muscleGroup = "Full Body / Back / Stamina",
            primaryMuscles = listOf("Legs", "Lats", "Core"),
            requiredEquipment = "Rowing Machine",
            photoRes = R.drawable.photo_rower,
            phaseLabels = listOf("CATCH", "LEG DRIVE", "FINISH PULL", "RECOVERY"),
            baseMet = 8.0,
            meterGain = 0.44f,
            defaultSets = 1,
            defaultReps = 15,
            tempoCue = "1:2 Drive-to-Recovery Ratio",
            howToSteps = listOf(
                "Strap feet securely across the widest part of each shoe with damper at 4–5.",
                "Drive sequence: push explosively with legs (60%), hinge back slightly (20%), pull bar to lower ribs (20%).",
                "Recovery sequence: extend arms first, hinge forward from hips, then glide knees forward."
            ),
            proTip = "Stay crisp at 24–28 strokes/min — powerful leg drives beat frantic pulling."
        ),
        ExerciseItem(
            id = "stair_climber",
            name = "Stair Climber",
            category = WorkoutCategory.CARDIO,
            muscleGroup = "Glutes / Quads / Endurance",
            primaryMuscles = listOf("Glutes", "Quads", "Calves"),
            requiredEquipment = "Stair Climber",
            photoRes = R.drawable.photo_stair_climber,
            phaseLabels = listOf("R STEP", "R DRIVE", "L STEP", "L DRIVE"),
            baseMet = 9.0,
            meterGain = 0.48f,
            defaultSets = 1,
            defaultReps = 15,
            tempoCue = "Upright Drive • Full Foot",
            howToSteps = listOf(
                "Plant your whole foot flat on each step rather than tiptoeing on the edge.",
                "Stand tall with chest open — rest fingertips lightly on rails only for balance.",
                "Push through your heels to fire glutes and keep a steady breathing cadence."
            ),
            proTip = "Alternate 2 minutes steady pace with 1 minute speed-step intervals for peak calorie burn."
        ),
        ExerciseItem(
            id = "elliptical",
            name = "Cross Trainer",
            category = WorkoutCategory.CARDIO,
            muscleGroup = "Low-Impact Full-Body Cardio",
            primaryMuscles = listOf("Glutes", "Quads", "Arms"),
            requiredEquipment = "Cross Trainer / Elliptical",
            photoRes = R.drawable.photo_elliptical,
            phaseLabels = listOf("R STRIDE", "GLIDE", "L STRIDE", "PULL"),
            baseMet = 6.5,
            meterGain = 0.35f,
            defaultSets = 1,
            defaultReps = 20,
            tempoCue = "Balanced Push & Pull",
            howToSteps = listOf(
                "Keep heels grounded on the pedals throughout the stride.",
                "Actively push and pull the moving handles evenly with your leg drive.",
                "Hold tall posture with core gently braced and steady nasal-to-mouth breathing."
            ),
            proTip = "Spend 3 minutes pedaling in reverse mid-session to light up hamstrings and glutes."
        ),
        ExerciseItem(
            id = "punching_bag",
            name = "Heavy Punching Bag",
            category = WorkoutCategory.CARDIO,
            muscleGroup = "Explosive Stamina / Shoulders / Core",
            primaryMuscles = listOf("Shoulders", "Core", "Cardio"),
            requiredEquipment = "Punching Bag",
            photoRes = R.drawable.photo_punching_bag,
            formFrames = listOf(
                R.drawable.anim_punching_bag_1,
                R.drawable.anim_punching_bag_2,
                R.drawable.anim_punching_bag_3,
                R.drawable.anim_punching_bag_4
            ),
            phaseLabels = listOf("HIGH GUARD", "SNAP JAB", "POWER CROSS", "RESET"),
            baseMet = 9.4,
            meterGain = 0.50f,
            defaultSets = 3,
            defaultReps = 3,
            tempoCue = "3-Min Rounds • Snap & Pivot",
            howToSteps = listOf(
                "Wrap wrists tight, drop into an athletic boxing stance, and keep your guard high.",
                "Pivot your rear hip and foot into every cross and hook — snap punches back fast.",
                "Exhale sharply on every strike and circle the bag between 2–4 punch combinations."
            ),
            proTip = "GTA 6's fastest stamina builder: pour a coffee first for extra endurance on heavy rounds."
        ),

        // ==================== STRENGTH ====================
        ExerciseItem(
            id = "bench_press",
            name = "Bench Press",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Chest / Front Delts / Triceps",
            primaryMuscles = listOf("Pecs", "Front Delts", "Triceps"),
            requiredEquipment = "Barbell & Rack",
            photoRes = R.drawable.photo_bench_press,
            formFrames = listOf(
                R.drawable.anim_bench_press_1,
                R.drawable.anim_bench_press_2,
                R.drawable.anim_bench_press_3,
                R.drawable.anim_bench_press_4
            ),
            phaseLabels = listOf("LOCKOUT", "LOWER", "CHEST TOUCH", "PRESS UP"),
            baseMet = 5.5,
            meterGain = 0.38f,
            defaultSets = 3,
            defaultReps = 8,
            defaultWeightKg = 60.0,
            tempoCue = "3-1-1 Explosive Press",
            howToSteps = listOf(
                "Plant feet flat, retract shoulder blades into the bench, and grip just outside shoulder width.",
                "Unrack with straight wrists and lower the bar cleanly to mid-chest with elbows at ~45°.",
                "Drive feet into the floor and press smoothly back up along a slight arc to lockout."
            ),
            proTip = "Keep shoulder blades pinned down and back — protecting your shoulders adds instant strength."
        ),
        ExerciseItem(
            id = "squats",
            name = "Barbell Squats",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Quads / Glutes / Core",
            primaryMuscles = listOf("Quads", "Glutes", "Core"),
            requiredEquipment = "Barbell & Rack",
            photoRes = R.drawable.photo_squats,
            formFrames = listOf(
                R.drawable.anim_squats_1,
                R.drawable.anim_squats_2,
                R.drawable.anim_squats_3,
                R.drawable.anim_squats_4
            ),
            phaseLabels = listOf("BRACE TOP", "DESCENT", "PARALLEL", "DRIVE UP"),
            baseMet = 6.5,
            meterGain = 0.44f,
            defaultSets = 3,
            defaultReps = 6,
            defaultWeightKg = 80.0,
            tempoCue = "3-0-1 Power Drive",
            howToSteps = listOf(
                "Rest the barbell across upper traps, take a deep 360° belly breath, and angle toes slightly out.",
                "Break at hips and knees together while tracking knees smoothly over your middle toes.",
                "Descend to parallel or deeper while staying braced, then drive aggressively through mid-foot."
            ),
            proTip = "Reset your breath and core brace at the top of every single rep for rock-solid form."
        ),
        ExerciseItem(
            id = "deadlifts",
            name = "Barbell Deadlifts",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Posterior Chain / Back / Glutes",
            primaryMuscles = listOf("Hamstrings", "Glutes", "Lower Back"),
            requiredEquipment = "Barbell & Rack",
            photoRes = R.drawable.photo_deadlifts,
            formFrames = listOf(
                R.drawable.anim_deadlifts_1,
                R.drawable.anim_deadlifts_2,
                R.drawable.anim_deadlifts_3,
                R.drawable.anim_deadlifts_4
            ),
            phaseLabels = listOf("SETUP", "LEG DRIVE", "LOCKOUT", "HINGE DOWN"),
            baseMet = 6.8,
            meterGain = 0.46f,
            defaultSets = 3,
            defaultReps = 5,
            defaultWeightKg = 100.0,
            tempoCue = "Pull Slack • Lock Hips",
            howToSteps = listOf(
                "Stand with mid-foot directly under the bar, hinge hips back, and grip just outside your shins.",
                "Pack your lats tight ('squeeze oranges in armpits') and pull the slack out of the bar.",
                "Push the floor away with your legs, keep the bar scraping close, and lock hips tall at top."
            ),
            proTip = "Think 'leg press the floor away' off the ground — never yank with a rounded lower back."
        ),
        ExerciseItem(
            id = "bicep_curls",
            name = "Bicep Curls",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Biceps & Forearms",
            primaryMuscles = listOf("Biceps", "Brachialis", "Forearms"),
            requiredEquipment = "Dumbbells",
            photoRes = R.drawable.photo_bicep_curls,
            formFrames = listOf(
                R.drawable.anim_bicep_curls_1,
                R.drawable.anim_bicep_curls_2,
                R.drawable.anim_bicep_curls_3,
                R.drawable.anim_bicep_curls_4
            ),
            phaseLabels = listOf("EXTENDED", "MID CURL", "PEAK FLEX", "LOWER"),
            baseMet = 4.5,
            meterGain = 0.34f,
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 14.0,
            tempoCue = "2-1-3 Slow Eccentric",
            howToSteps = listOf(
                "Stand tall with palms supinated (facing forward) and elbows anchored beside your ribs.",
                "Curl dumbbells smoothly toward your front delts without letting elbows drift back.",
                "Squeeze hard for 1 full second at peak contraction, then lower slowly over 3 seconds."
            ),
            proTip = "Drop 2 kg if your torso swings — pure tension builds thicker arms twice as fast."
        ),
        ExerciseItem(
            id = "chest_press_machine",
            name = "Seated Chest Press",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Chest & Triceps",
            primaryMuscles = listOf("Mid Pecs", "Triceps", "Front Delts"),
            requiredEquipment = "Chest Press Machine",
            photoRes = R.drawable.photo_chest_press,
            formFrames = listOf(
                R.drawable.anim_chest_press_1,
                R.drawable.anim_chest_press_2,
                R.drawable.anim_chest_press_3,
                R.drawable.anim_chest_press_4
            ),
            phaseLabels = listOf("START", "PRESS OUT", "PEAK LOCK", "RETURN"),
            baseMet = 4.8,
            meterGain = 0.36f,
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 45.0,
            tempoCue = "2-1-2 Constant Tension",
            howToSteps = listOf(
                "Adjust seat height so handles align right with mid-chest and keep head/back glued to the pad.",
                "Press handles forward along a smooth arc without slamming elbows into hyperextension.",
                "Control the eccentric all the way back until just before the weight stack touches."
            ),
            proTip = "Pause 1 second at peak contraction and think about driving your biceps toward each other."
        ),
        ExerciseItem(
            id = "lat_pulldown",
            name = "Lat Pulldown",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Lats / Upper Back / Biceps",
            primaryMuscles = listOf("Lats", "Rhomboids", "Biceps"),
            requiredEquipment = "Lat Pulldown Machine",
            photoRes = R.drawable.photo_lat_pulldown,
            formFrames = listOf(
                R.drawable.anim_lat_pulldown_1,
                R.drawable.anim_lat_pulldown_2,
                R.drawable.anim_lat_pulldown_3,
                R.drawable.anim_lat_pulldown_4
            ),
            phaseLabels = listOf("FULL STRETCH", "PULL DOWN", "SQUEEZE", "RETURN"),
            baseMet = 5.0,
            meterGain = 0.38f,
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 55.0,
            tempoCue = "2-1-2 Drive Elbows Down",
            howToSteps = listOf(
                "Lock thighs firmly under the knee pads, grip just outside shoulder width, and lean back 12°.",
                "Depress your shoulders first, then drive elbows straight down toward your pockets.",
                "Touch bar to upper collarbone, pause briefly, and extend back up for a full lat stretch."
            ),
            proTip = "Treat your hands like hooks — pull through your elbows so your lats do the heavy work."
        ),
        ExerciseItem(
            id = "cable_tricep_pushdown",
            name = "Tricep Pushdowns",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Triceps (All 3 Heads)",
            primaryMuscles = listOf("Triceps"),
            requiredEquipment = "Cable Machine",
            photoRes = R.drawable.photo_cable_tricep,
            formFrames = listOf(
                R.drawable.anim_cable_tricep_1,
                R.drawable.anim_cable_tricep_2,
                R.drawable.anim_cable_tricep_3,
                R.drawable.anim_cable_tricep_4
            ),
            phaseLabels = listOf("90° SETUP", "EXTEND", "FLARE LOCK", "RETURN"),
            baseMet = 4.2,
            meterGain = 0.34f,
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 25.0,
            tempoCue = "1-1-2 Flare Rope at Bottom",
            howToSteps = listOf(
                "Stand close to the pulley with a slight hip hinge and elbows pinned tightly to your ribs.",
                "Extend forearms downward until locked, flaring the rope ends apart at the bottom.",
                "Return smoothly to just past 90° without letting upper arms swing forward."
            ),
            proTip = "Keep your upper arms completely frozen in space from rep 1 to rep 12."
        ),
        ExerciseItem(
            id = "leg_press",
            name = "Leg Press",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Quads / Glutes / Hamstrings",
            primaryMuscles = listOf("Quads", "Glutes", "Hamstrings"),
            requiredEquipment = "Leg Press Machine",
            photoRes = R.drawable.photo_leg_press,
            formFrames = listOf(
                R.drawable.anim_leg_press_1,
                R.drawable.anim_leg_press_2,
                R.drawable.anim_leg_press_3,
                R.drawable.anim_leg_press_4
            ),
            phaseLabels = listOf("EXTENDED", "LOWERING", "90° DEPTH", "PRESS UP"),
            baseMet = 6.0,
            meterGain = 0.42f,
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 140.0,
            tempoCue = "3-1-1 Full Controlled Depth",
            howToSteps = listOf(
                "Place feet shoulder-width on the sled and keep lower back & glutes pressed flat into the pad.",
                "Unlock safety handles and lower sled until knees reach 90°+ without your tailbone curling up.",
                "Press explosively through heels and mid-foot without locking knees out completely."
            ),
            proTip = "Higher foot placement emphasizes glutes & hamstrings; lower placement targets outer quads."
        ),
        ExerciseItem(
            id = "shoulder_press",
            name = "Shoulder Press",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Deltoids & Triceps",
            primaryMuscles = listOf("Front Delts", "Side Delts", "Triceps"),
            requiredEquipment = "Dumbbells",
            photoRes = R.drawable.photo_shoulder_press,
            formFrames = listOf(
                R.drawable.anim_shoulder_press_1,
                R.drawable.anim_shoulder_press_2,
                R.drawable.anim_shoulder_press_3,
                R.drawable.anim_shoulder_press_4
            ),
            phaseLabels = listOf("EAR LEVEL", "PRESS UP", "OVERHEAD", "LOWER"),
            baseMet = 5.0,
            meterGain = 0.36f,
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 18.0,
            tempoCue = "2-0-2 Strict Overhead",
            howToSteps = listOf(
                "Set bench slightly inclined (80°), hold dumbbells at ear level with elbows angled 30° forward.",
                "Brace abs so ribs stay down and press smoothly overhead until biceps frame your ears.",
                "Lower back down to ear level under full control without shrugging shoulders."
            ),
            proTip = "Angle elbows slightly forward in the scapular plane for smoother, pain-free overhead presses."
        ),
        ExerciseItem(
            id = "pullups_dips",
            name = "Pull-Ups & Dips",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Upper Body Power / Back / Chest",
            primaryMuscles = listOf("Lats", "Chest", "Triceps"),
            requiredEquipment = "Pull-Up Bar & Dip Station",
            photoRes = R.drawable.photo_pullups_dips,
            formFrames = listOf(
                R.drawable.anim_pullups_dips_1,
                R.drawable.anim_pullups_dips_2,
                R.drawable.anim_pullups_dips_3,
                R.drawable.anim_pullups_dips_4
            ),
            phaseLabels = listOf("DEAD HANG", "PULL UP", "CHIN OVER", "LOWER"),
            baseMet = 6.2,
            meterGain = 0.42f,
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 0.0,
            tempoCue = "Full Dead Hang / Deep Dip",
            howToSteps = listOf(
                "Start each pull-up from a controlled active hang with lats engaged and core hollow.",
                "Pull chest toward the bar until chin clears cleanly, then lower with full 2-second control.",
                "On dips, lean torso forward ~15° and lower until shoulders dip just below elbow level."
            ),
            proTip = "Master slow, strict bodyweight reps before strapping on extra weight."
        ),
        ExerciseItem(
            id = "pushups",
            name = "Push-Ups",
            category = WorkoutCategory.MUSCLE,
            muscleGroup = "Chest / Shoulders / Core",
            primaryMuscles = listOf("Pecs", "Triceps", "Core"),
            requiredEquipment = "Bodyweight / Mat",
            photoRes = R.drawable.photo_pushups,
            formFrames = listOf(
                R.drawable.anim_pushups_1,
                R.drawable.anim_pushups_2,
                R.drawable.anim_pushups_3,
                R.drawable.anim_pushups_4
            ),
            phaseLabels = listOf("HIGH PLANK", "LOWERING", "CHEST LOW", "PRESS UP"),
            baseMet = 4.5,
            meterGain = 0.34f,
            defaultSets = 3,
            defaultReps = 15,
            defaultWeightKg = 0.0,
            tempoCue = "2-1-1 Rigid Plank Line",
            howToSteps = listOf(
                "Set hands slightly wider than shoulders and lock in a rigid straight line from heels to crown.",
                "Lower chest close to the mat with elbows tucked ~45° from your torso.",
                "Drive smoothly back to full protraction while squeezing glutes and abs."
            ),
            proTip = "Keep your gaze 15 cm ahead of your fingertips for neutral cervical alignment."
        )
    )

    val quickFuelItems: List<NutritionItem> = listOf(
        NutritionItem(
            id = "protein_shake",
            name = "Vice Protein Shake",
            subtitle = "32g protein • Fast recovery",
            calories = 190,
            proteinGrams = 32,
            buffType = BuffType.PROTEIN,
            effectLabel = "-50% Recovery Time • Health Buff"
        ),
        NutritionItem(
            id = "protein_bar",
            name = "Fuel Tank Protein Bar",
            subtitle = "24g protein • Gym counter",
            calories = 240,
            proteinGrams = 24,
            buffType = BuffType.PROTEIN,
            effectLabel = "-50% Recovery Time • Stamina Buff"
        ),
        NutritionItem(
            id = "espresso",
            name = "Leonida Espresso",
            subtitle = "Pre-workout caffeine boost",
            calories = 15,
            proteinGrams = 0,
            buffType = BuffType.COFFEE,
            effectLabel = "Stamina Buffed • Focus Buffed"
        ),
        NutritionItem(
            id = "electrolyte_water",
            name = "Electrolyte Water",
            subtitle = "Zero-cal gym fountain refill",
            calories = 0,
            proteinGrams = 0,
            buffType = BuffType.WATER,
            effectLabel = "Stamina & Focus Refreshed"
        ),
        NutritionItem(
            id = "clean_meal",
            name = "Grilled Chicken & Rice Bowl",
            subtitle = "48g protein • Lean fuel",
            calories = 580,
            proteinGrams = 48,
            buffType = BuffType.MEAL,
            effectLabel = "Balanced Macro Fuel"
        ),
        NutritionItem(
            id = "bulk_meal",
            name = "Taco Classico Meal",
            subtitle = "34g protein • High energy",
            calories = 890,
            proteinGrams = 34,
            buffType = BuffType.MEAL,
            effectLabel = "Calorie Surplus Boost"
        )
    )

    fun estimateCalories(
        exercise: ExerciseItem,
        profile: UserProfile,
        durationMinutes: Int,
        pace: CardioPace?,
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
            val effectiveMinutes = (sets * (reps * 0.09 + 1.4)).coerceAtLeast(durationMinutes.toDouble().coerceAtMost(45.0))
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

    fun computeBodyShape(
        profile: UserProfile,
        todayBurned: Int,
        todayIntake: Int
    ): BodyShapeInfo {
        val bmi = calculateBmi(profile)
        val muscleTier = when {
            profile.strengthLevel >= 4 && profile.strengthMeter >= 0.95f -> 4
            profile.strengthLevel >= 4 -> 3
            profile.strengthLevel == 3 -> 2
            profile.strengthLevel == 2 -> 1
            else -> 0
        }
        val adjustedBmi = bmi - (muscleTier * 0.9)
        val fatTier = when {
            adjustedBmi < 22.5 -> 0
            adjustedBmi < 26.0 -> 1
            adjustedBmi < 29.5 -> 2
            else -> 3
        }

        val muscleRating = when (muscleTier) {
            0 -> "Low"
            1 -> "Medium"
            2 -> "High"
            3 -> "Max"
            else -> "Max Enhanced"
        }
        val bodyFatRating = when (fatTier) {
            0 -> "Low"
            1 -> "Medium"
            2 -> "High"
            else -> "Max"
        }

        val shapeName = when {
            muscleTier >= 4 && fatTier == 0 -> "Bodybuilder"
            muscleTier >= 3 && fatTier == 0 -> "Shredded"
            muscleTier >= 3 && fatTier == 1 -> "Strong"
            muscleTier >= 3 && fatTier == 2 -> "Heavy Strong"
            muscleTier >= 3 && fatTier >= 3 -> "Overweight Strong"
            muscleTier == 2 && fatTier <= 1 -> "Ripped"
            muscleTier == 2 && fatTier >= 2 -> "Heavy Strong"
            muscleTier == 1 && fatTier <= 1 -> "Athletic"
            muscleTier == 1 && fatTier >= 2 -> "Overweight Athletic"
            fatTier == 0 -> "Lean"
            fatTier == 1 -> "Average"
            fatTier == 2 -> "Heavy"
            else -> "Overweight"
        }

        val net = todayIntake - todayBurned
        val target = profile.dailyCalorieTarget.coerceIn(1200, 4500)
        val (calTitle, calSub) = when {
            todayIntake == 0 && todayBurned == 0 -> "Calorie Balance" to "You will maintain weight"
            net < target - 250 -> "Calorie Deficit" to "You will lose weight"
            net > target + 250 -> "Calorie Surplus" to "You will gain weight"
            else -> "Calorie Balance" to "You will maintain weight"
        }

        return BodyShapeInfo(
            shapeName = shapeName,
            muscleRating = muscleRating,
            bodyFatRating = bodyFatRating,
            calorieBalanceTitle = calTitle,
            calorieBalanceSubtitle = calSub,
            netCalories = net
        )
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
                .take(3)
                .map { it.id }
                .ifEmpty { exercises.filter { it.category == fallbackCategory }.take(2).map { it.id } }
        }

        return listOf(
            RoutineDay(
                1, "Monday", "Upper Strength & Chest", false, "STRENGTH",
                pickAvailable(listOf("bench_press", "chest_press_machine", "shoulder_press", "cable_tricep_pushdown", "pushups"), WorkoutCategory.MUSCLE)
            ),
            RoutineDay(
                2, "Tuesday", "Leonida Cardio Burn", false, "CARDIO",
                pickAvailable(listOf("treadmill", "punching_bag", "stair_climber", "bike"), WorkoutCategory.CARDIO)
            ),
            RoutineDay(
                3, "Wednesday", "Recovery & Focus Window", true, "REST", emptyList()
            ),
            RoutineDay(
                4, "Thursday", "Back, Pull & Arms", false, "STRENGTH",
                pickAvailable(listOf("deadlifts", "lat_pulldown", "pullups_dips", "bicep_curls"), WorkoutCategory.MUSCLE)
            ),
            RoutineDay(
                5, "Friday", "Legs & Power Output", false, "STRENGTH",
                pickAvailable(listOf("squats", "leg_press", "stair_climber"), WorkoutCategory.MUSCLE)
            ),
            RoutineDay(
                6, "Saturday", "Hybrid Conditioning", false, "HYBRID",
                pickAvailable(listOf("rower", "punching_bag", "treadmill", "pushups"), WorkoutCategory.CARDIO)
            ),
            RoutineDay(
                7, "Sunday", "Full Rest & Recharge", true, "REST", emptyList()
            )
        )
    }
}
