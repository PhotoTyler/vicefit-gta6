# ViceFit — Authentic GTA 6 Fitness App Replica (Android v2.0)

Built in Kotlin & Jetpack Compose to **look and act just like the GTA 6 in-game smartphone Fitness app**, powered by real gym photography, multi-joint biomechanical form animations, and authentic GTA 6 workout & recovery mechanics.

## What's New in v2.0
- **Real Studio Gym Photography (Offline WebP Assets):** Every single workout card, hero header, routine item, calendar log, and Gym & Kit banner uses crisp dark-mode gym photography stored directly inside `res/drawable-nodpi/` (zero external network dependency).
- **Live Human Form Demonstrations (`ExerciseFormAnimation`):** Smooth crossfading 4-frame photorealistic human studio sequences (52 HD WebP frames) showing an actual athlete performing every strength exercise (Bench Press, Squats, Deadlifts, Bicep Curls, Seated Chest Press, Lat Pulldown, Tricep Pushdowns, Leg Press, Shoulder Press, Pull-Ups, Push-Ups) plus Treadmill & Heavy Punching Bag — paired with sculpted anatomical human athletes for the remaining cardio machines, an interactive 4-step phase scrubber (tap any step to freeze & inspect posture), `0.5x / 1.0x / 1.5x` speed, and Play/Pause controls.
- **Authentic GTA 6 Fitness UI & HUD Animations:**
  - **Animated Radial Stat Rings** with smooth sweep physics, soft neon outer halo, and glowing arc tips for `Strength Workout`, `Cardio Workout`, and `Focus` (`Level 1/4 → 4/4`).
  - **Animated Workout Window Bars** with sweeping light sheen, white 75% threshold marker, and live recovery countdown (`Workout complete • Rest Xh Ym`).
  - **GTA 6 HUD Toast Notifications** (`+12% Strength Workout`, `Protein reduced your recovery time`, `Workout window open!`, `Stamina buffed • Focus buffed`) and a full-screen **`Workout Complete` / `Level Up`** celebration overlay with animated calorie count-up.
- **Live Interactive Set & Stamina Mode:** Tap through each set with a live GTA 6 teal **Stamina Bar**, automatic 45s rest countdown timer that refills stamina, partial-set warning if you bail early, or switch to **Quick Instant Log** anytime.
- **Authentic GTA 6 Body & Nutrition Matrix:** Computes your live Body Shape (`Lean`, `Athletic`, `Ripped`, `Shredded`, `Strong`, `Average`, `Heavy`, `Overweight`, `Bodybuilder`), `Muscle` & `Body Fat` tiers, and `Calorie Balance` (`Maintain / Lose / Gain Weight`) with 1-tap logging for Protein Shakes (`-50% Recovery Time`), Espresso (`Stamina & Focus Buff`), Hydration, and Meals.
- **Guided Focus Meditation:** Tapping the **Focus** card launches an animated 4-4-4-4 Box Breathing session over a twilight Vice backdrop to earn Focus XP and buffs.
- **Zero Pre-Selected Gym:** Starts blank until you choose a UK gym preset (`PureGym`, `The Gym Group`, `JD Gyms`, `Nuffield Health`, etc.), a Vice gym preset (`Dynamix Fitness`, `Muscle Sands`), or enter your own gym in **Gym & Kit**.

## Build APK
```bash
gradle assembleDebug --no-daemon
```
GitHub Actions automatically builds and uploads `ViceFit-GTA6-debug-apk` on every push to `main`.
