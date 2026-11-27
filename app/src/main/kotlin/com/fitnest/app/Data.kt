package com.fitnest.app

import java.time.LocalDate
import kotlin.math.roundToInt

data class Ex(
    val id: String,
    val name: String,
    val emoji: String,
    val cat: String,
    val focus: String,
    val met: Double,
    val steps: List<String>
)

data class Routine(val name: String, val emoji: String, val blurb: String, val ids: List<String>)

data class Level(val name: String, val work: Int, val rest: Int)

data class Profile(
    val name: String,
    val age: Int,
    val male: Boolean,
    val heightCm: Int,
    val weightKg: Double,
    val goal: Int,      // 0 = lose, 1 = stay fit, 2 = gain
    val activity: Int,  // 0..3
    val veg: Boolean
)

data class Session(val date: String, val name: String, val minutes: Int, val kcal: Int)

data class WeightEntry(val date: String, val kg: Double)

data class Plan(
    val tdee: Int,
    val target: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val bmi: Double,
    val category: String,
    val glasses: Int,
    val minKg: Int,
    val maxKg: Int,
    val note: String
)

fun today(): String = LocalDate.now().toString()

fun kgText(d: Double): String =
    if (d % 1.0 == 0.0) d.toInt().toString() else String.format(java.util.Locale.US, "%.1f", d)

object Data {

    val levels = listOf(
        Level("Beginner", 25, 20),
        Level("Intermediate", 35, 15),
        Level("Advanced", 45, 10)
    )

    val goals = listOf("Lose weight", "Stay fit", "Build muscle")
    val activities = listOf("Mostly sitting", "Light movement", "Active", "Very active")
    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val categories = listOf("All", "Cardio", "Legs", "Arms", "Abs", "Stretch")

    val exercises = listOf(
        Ex("jj", "Jumping jacks", "🤸", "Cardio", "Full body", 8.0,
            listOf("Stand tall with feet together", "Jump feet wide while raising arms overhead", "Jump back and repeat at a steady pace")),
        Ex("hk", "High knees", "🏃", "Cardio", "Legs", 9.0,
            listOf("Stand tall and run in place", "Drive knees up to hip height", "Pump your arms and stay on your toes")),
        Ex("bp", "Burpees", "🔥", "Cardio", "Full body", 10.0,
            listOf("Squat and place hands on the floor", "Jump feet back into a plank", "Jump feet in, then leap up with arms overhead")),
        Ex("mc", "Mountain climbers", "🧗", "Cardio", "Abs", 9.0,
            listOf("Start in a high plank", "Drive one knee toward your chest", "Switch legs quickly, keep hips low")),
        Ex("sk", "Skaters", "⛸️", "Cardio", "Legs", 8.0,
            listOf("Leap sideways onto one leg", "Swing the other leg behind you", "Leap back to the other side")),
        Ex("sb", "Shadow boxing", "🥊", "Cardio", "Arms", 7.0,
            listOf("Stand with soft knees and fists up", "Throw fast jabs and crosses", "Keep moving your feet and breathing")),
        Ex("sq", "Squats", "🦵", "Legs", "Legs", 5.0,
            listOf("Feet shoulder-width apart", "Sit hips back and down, chest up", "Push through your heels to stand")),
        Ex("lg", "Lunges", "🚶", "Legs", "Legs", 5.0,
            listOf("Step forward with one leg", "Lower until both knees reach 90 degrees", "Push back to start and switch legs")),
        Ex("gb", "Glute bridge", "🍑", "Legs", "Glutes", 3.5,
            listOf("Lie on your back with knees bent", "Press through your heels and lift your hips", "Squeeze at the top, lower slowly")),
        Ex("ws", "Wall sit", "🧱", "Legs", "Legs", 4.0,
            listOf("Lean your back against a wall", "Slide down until knees reach 90 degrees", "Hold still and keep breathing")),
        Ex("cr", "Calf raises", "🦶", "Legs", "Calves", 3.0,
            listOf("Stand tall with feet hip-width apart", "Rise onto your toes", "Lower slowly and repeat")),
        Ex("pu", "Push-ups", "💪", "Arms", "Chest and arms", 8.0,
            listOf("Hands under shoulders, body in a straight line", "Lower your chest toward the floor", "Press back up without sagging")),
        Ex("kp", "Knee push-ups", "🙌", "Arms", "Chest and arms", 5.0,
            listOf("Kneel with hands under shoulders", "Keep a straight line from knees to head", "Lower your chest and press up")),
        Ex("dp", "Diamond push-ups", "💎", "Arms", "Triceps", 8.0,
            listOf("Make a diamond shape with your hands", "Lower your chest toward your hands", "Press up with elbows close to your body")),
        Ex("bc", "Bear crawl", "🐻", "Arms", "Full body", 7.0,
            listOf("Hands and feet down, knees hovering", "Move opposite hand and foot forward together", "Keep your back flat and hips low")),
        Ex("pl", "Plank", "🧘", "Abs", "Core", 4.0,
            listOf("Forearms down, elbows under shoulders", "Keep head, hips and heels in one line", "Brace your belly and hold")),
        Ex("cu", "Crunches", "🌀", "Abs", "Core", 4.0,
            listOf("Lie back with knees bent, hands by your ears", "Lift your shoulders off the floor", "Lower slowly without pulling your neck")),
        Ex("bi", "Bicycle crunches", "🚴", "Abs", "Core", 5.0,
            listOf("Lie back with hands by your ears", "Bring one elbow toward the opposite knee", "Alternate sides in a pedaling motion")),
        Ex("lr", "Leg raises", "🦿", "Abs", "Lower abs", 4.0,
            listOf("Lie flat with legs straight", "Lift legs up to 90 degrees", "Lower slowly without touching the floor")),
        Ex("rt", "Russian twists", "🌪️", "Abs", "Obliques", 4.0,
            listOf("Sit, lean back slightly and lift your feet", "Clasp your hands together", "Twist from side to side")),
        Ex("su", "Superman", "🦸", "Stretch", "Lower back", 3.0,
            listOf("Lie face down with arms stretched forward", "Lift arms, chest and legs together", "Hold for a second, then lower slowly")),
        Ex("cc", "Cat-cow stretch", "🐈", "Stretch", "Spine", 2.3,
            listOf("Start on hands and knees", "Arch your back up and tuck your chin", "Dip your belly down and look up")),
        Ex("cp", "Child's pose", "🛌", "Stretch", "Back and hips", 2.0,
            listOf("Kneel and sit back on your heels", "Reach your arms far forward", "Breathe deeply into your back")),
        Ex("co", "Cobra stretch", "🐍", "Stretch", "Abs and chest", 2.3,
            listOf("Lie face down with hands by your chest", "Press up gently, keeping hips on the floor", "Open your chest and breathe"))
    )

    val byId: Map<String, Ex> = exercises.associateBy { it.id }

    val routines = listOf(
        Routine("Quick 7-Min Starter", "⚡", "Easy full-body warm start", listOf("jj", "sq", "kp", "cu", "pl", "lg", "cp")),
        Routine("Fat-Burn HIIT", "🔥", "High intensity calorie burner", listOf("jj", "hk", "bp", "mc", "sk", "sq", "bp", "mc")),
        Routine("Abs Blast", "🎯", "Core strength and stability", listOf("cu", "bi", "lr", "rt", "mc", "pl", "co")),
        Routine("Legs & Glutes", "🍑", "Lower body strength", listOf("sq", "lg", "gb", "ws", "sk", "cr", "cp")),
        Routine("Upper Body", "💪", "Chest, arms and back", listOf("pu", "dp", "sb", "bc", "pl", "su", "cc")),
        Routine("Stretch & Relax", "🧘", "Loosen up and recover", listOf("cc", "cp", "co", "su", "cc", "cp")),
        Routine("Full-Body Strength", "🦾", "Head-to-toe bodyweight session", listOf("sq", "pu", "lg", "pl", "gb", "dp", "bc", "su")),
        Routine("Cardio Blast", "🏃", "Get your heart pumping", listOf("jj", "hk", "sk", "bp", "sb", "mc", "jj", "hk"))
    )

    // Monday to Sunday: index into routines
    val weekly = listOf(6, 1, 3, 5, 4, 2, 0)

    val tips = listOf(
        "Warm up for two minutes before you start.",
        "Sleep 7 to 8 hours. Muscles grow while you rest.",
        "Form beats speed. Slow down if something hurts.",
        "Even a 7-minute session counts toward your streak.",
        "Protein with every meal keeps you full for longer.",
        "Drink a glass of water before each meal.",
        "Consistency beats intensity. Show up, even on tired days.",
        "Stretch after workouts to reduce soreness."
    )

    fun minutes(r: Routine, l: Level): Int =
        (r.ids.size * (l.work + l.rest) / 60.0).roundToInt().coerceAtLeast(1)

    fun plan(p: Profile): Plan {
        val bmr = 10.0 * p.weightKg + 6.25 * p.heightCm - 5.0 * p.age + (if (p.male) 5.0 else -161.0)
        val tdee = bmr * listOf(1.2, 1.375, 1.55, 1.725)[p.activity.coerceIn(0, 3)]
        val h = p.heightCm / 100.0
        val bmi = p.weightKg / (h * h)
        var note = ""
        var t = when (p.goal) {
            0 -> tdee * 0.8
            2 -> tdee * 1.12
            else -> tdee
        }
        if (p.goal == 0 && (p.age < 18 || bmi < 18.5)) {
            t = tdee
            note = if (p.age < 18) {
                "Under 18: your body is still growing, so we don't set a calorie deficit. Focus on eating well and moving more."
            } else {
                "Your BMI is already low, so we set a maintenance target instead of a deficit."
            }
        }
        if (p.goal == 0 && note.isEmpty()) {
            val floor = if (p.male) 1500.0 else 1200.0
            t = maxOf(t, minOf(floor, tdee))
        }
        val target = (t / 10.0).roundToInt() * 10
        val protein = (p.weightKg * (if (p.goal == 1) 1.4 else 1.6)).roundToInt()
        val fat = (target * 0.25 / 9.0).roundToInt()
        val carbs = ((target - protein * 4.0 - fat * 9.0) / 4.0).roundToInt().coerceAtLeast(0)
        val category = when {
            bmi < 18.5 -> "Underweight"
            bmi < 25.0 -> "Healthy range"
            else -> "Above healthy range"
        }
        return Plan(
            tdee = tdee.roundToInt(),
            target = target,
            protein = protein,
            carbs = carbs,
            fat = fat,
            bmi = bmi,
            category = category,
            glasses = (p.weightKg * 35.0 / 250.0).roundToInt().coerceIn(6, 14),
            minKg = (18.5 * h * h).roundToInt(),
            maxKg = (24.9 * h * h).roundToInt(),
            note = note
        )
    }

    private val vegBreakfast = listOf(
        "Oats with banana and peanut butter", "Veg poha with curd", "Besan chilla with mint chutney",
        "Idli with sambar", "Paneer bhurji with a roti", "Vegetable upma and a fruit", "Greek yogurt, oats and berries"
    )
    private val nvBreakfast = listOf(
        "3-egg omelette with toast", "Egg bhurji with a roti", "Boiled eggs, oats and a fruit",
        "Chicken sandwich on whole wheat", "Scrambled eggs on toast with veggies", "Egg dosa with chutney", "Protein oats with 2 boiled eggs"
    )
    private val vegLunch = listOf(
        "Dal, rice and mixed veg", "Paneer wrap with salad", "Rajma bowl with cucumber salad",
        "Chole with 2 rotis and curd", "Veg pulao with raita", "Tofu stir-fry with brown rice", "Sambar rice with beans poriyal"
    )
    private val nvLunch = listOf(
        "Grilled chicken, rice and veg", "Fish curry, roti and salad", "Chicken salad bowl",
        "Egg curry with rice and veg", "Chicken wrap with salad", "Tuna and chickpea salad bowl", "Small chicken biryani with raita"
    )
    private val vegSnack = listOf(
        "A fruit and a handful of nuts", "Roasted chana", "Curd with seeds",
        "Sprouts chaat", "Peanut butter on whole-wheat toast", "Buttermilk and a banana", "Makhana (fox nuts)"
    )
    private val nvSnack = listOf(
        "A boiled egg and a fruit", "Roasted chana", "Curd with seeds",
        "A few chicken tikka bites", "Peanut butter on whole-wheat toast", "Buttermilk and a banana", "Boiled eggs with cucumber"
    )
    private val vegDinner = listOf(
        "Khichdi with curd", "Paneer stir-fry with a roti", "Veg soup and sprouts salad",
        "Dal with sauteed veg and a roti", "Tofu curry with a small portion of rice", "One stuffed paratha with curd", "Whole-wheat veg pasta"
    )
    private val nvDinner = listOf(
        "Chicken stir-fry with veg", "Egg curry with 2 rotis", "Grilled fish with sauteed veg",
        "Chicken soup with salad", "Chicken curry with 1 roti", "Fish tikka with salad", "Veg omelette with a roti"
    )

    /** slot: 0 breakfast, 1 lunch, 2 snack, 3 dinner. day: 0..6 */
    fun meal(veg: Boolean, slot: Int, day: Int): String {
        val d = ((day % 7) + 7) % 7
        val list = when (slot) {
            0 -> if (veg) vegBreakfast else nvBreakfast
            1 -> if (veg) vegLunch else nvLunch
            2 -> if (veg) vegSnack else nvSnack
            else -> if (veg) vegDinner else nvDinner
        }
        return list[d]
    }
}
