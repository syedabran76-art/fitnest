package com.fitnest.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt

// ======================= App root =======================

@Composable
fun FitNestApp(store: Store, askNotif: () -> Unit) {
    val dark = when (store.theme) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    FitNestTheme(dark) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (store.profile == null) Onboarding(store) else MainShell(store, askNotif)
        }
    }
}

@Composable
fun Onboarding(store: Store) {
    Screen("Welcome to FitNest 👋", "Tell us about you and we'll build your plan") {
        ProfileForm(null, "Start my plan") { store.saveProfile(it) }
        Muted("Your data stays on your phone. FitNest gives general fitness guidance, not medical advice.")
    }
}

@Composable
fun ProfileForm(initial: Profile?, button: String, onSave: (Profile) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var age by remember { mutableStateOf((initial?.age ?: 25).toString()) }
    var height by remember { mutableStateOf((initial?.heightCm ?: 170).toString()) }
    var weight by remember { mutableStateOf(kgText(initial?.weightKg ?: 70.0)) }
    var male by remember { mutableStateOf(initial?.male ?: true) }
    var goal by remember { mutableIntStateOf(initial?.goal ?: 0) }
    var act by remember { mutableIntStateOf(initial?.activity ?: 1) }
    var veg by remember { mutableStateOf(initial?.veg ?: false) }
    var error by remember { mutableStateOf("") }
    val numKb = KeyboardOptions(keyboardType = KeyboardType.Number)
    val decKb = KeyboardOptions(keyboardType = KeyboardType.Decimal)

    Panel {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(24) },
            label = { Text("Your name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = age,
                onValueChange = { age = it.filter { c -> c.isDigit() }.take(3) },
                label = { Text("Age") },
                singleLine = true,
                keyboardOptions = numKb,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = height,
                onValueChange = { height = it.filter { c -> c.isDigit() }.take(3) },
                label = { Text("Height") },
                suffix = { Text("cm") },
                singleLine = true,
                keyboardOptions = numKb,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(5) },
                label = { Text("Weight") },
                suffix = { Text("kg") },
                singleLine = true,
                keyboardOptions = decKb,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))
        Muted("Gender")
        PillRow {
            Pill("Male", male) { male = true }
            Pill("Female", !male) { male = false }
        }
        Muted("Goal")
        PillRow {
            Data.goals.forEachIndexed { i, g -> Pill(g, goal == i) { goal = i } }
        }
        Muted("Activity outside workouts")
        PillRow {
            Data.activities.forEachIndexed { i, a -> Pill(a, act == i) { act = i } }
        }
        Muted("Food preference")
        PillRow {
            Pill("Non-veg", !veg) { veg = false }
            Pill("Vegetarian", veg) { veg = true }
        }
        if ((age.toIntOrNull() ?: 99) < 18) {
            Spacer(Modifier.height(8.dp))
            Muted("Under 18: we won't set a calorie deficit. Please check diet changes with a parent or doctor.")
        }
        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                val a = age.toIntOrNull()
                val h = height.toIntOrNull()
                val w = weight.replace(',', '.').toDoubleOrNull()
                val msg = when {
                    a == null || a < 14 || a > 90 -> "Enter an age between 14 and 90."
                    h == null || h < 120 || h > 230 -> "Enter your height in cm (120 to 230)."
                    w == null || w < 30.0 || w > 250.0 -> "Enter your weight in kg (30 to 250)."
                    else -> null
                }
                if (msg != null) {
                    error = msg
                } else if (a != null && h != null && w != null) {
                    error = ""
                    onSave(Profile(name.trim().ifEmpty { "Champ" }, a, male, h, w, goal, act, veg))
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(button, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ======================= Shell =======================

@Composable
fun MainShell(store: Store, askNotif: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    var routine by remember { mutableStateOf<Routine?>(null) }
    var summary by remember { mutableStateOf<Session?>(null) }
    val activity = LocalContext.current.findActivity()
    val tabs = listOf("🏠" to "Home", "🏋️" to "Workouts", "🥗" to "Diet", "📈" to "Progress", "⚙️" to "Me")

    val playing = routine
    if (playing != null) {
        PlayerScreen(store, playing) { s ->
            if (s != null) {
                store.addSession(s)
                summary = s
                if (activity != null) AdManager.showIfReady(activity)
            }
            routine = null
        }
    } else {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                Column {
                    BannerAd()
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        tabs.forEachIndexed { i, t ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = { tab = i },
                                icon = { Text(t.first, fontSize = 22.sp) },
                                label = { Text(t.second, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        ) { pad ->
            Box(Modifier.padding(pad)) {
                when (tab) {
                    0 -> HomeScreen(store, { routine = it }, { tab = 1 })
                    1 -> WorkoutScreen(store) { routine = it }
                    2 -> DietScreen(store)
                    3 -> ProgressScreen(store)
                    else -> SettingsScreen(store, askNotif)
                }
            }
        }
    }

    val done = summary
    if (done != null) {
        AlertDialog(
            onDismissRequest = { summary = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Workout complete 🎉") },
            text = {
                Text("${done.name}\n${done.minutes} min · ${done.kcal} kcal burned\n🔥 ${store.streak()}-day streak")
            },
            confirmButton = { TextButton(onClick = { summary = null }) { Text("Done") } }
        )
    }
}

// ======================= Home =======================

@Composable
fun HomeScreen(store: Store, onStart: (Routine) -> Unit, onBrowse: () -> Unit) {
    val p = store.profile ?: return
    val plan = remember(p) { Data.plan(p) }
    val now = LocalDate.now()
    val hour = LocalTime.now().hour
    val greet = when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
    val todays = Data.routines[Data.weekly[now.dayOfWeek.value - 1]]
    val level = Data.levels[store.level]
    val glasses = store.water[today()] ?: 0
    val streak = store.streak()
    val monday = now.minusDays((now.dayOfWeek.value - 1).toLong())
    val primary = MaterialTheme.colorScheme.primary
    val variant = MaterialTheme.colorScheme.surfaceVariant

    Screen(
        "$greet, ${p.name}",
        if (streak > 0) "🔥 $streak-day streak" else "Do one workout today to start a streak"
    ) {
        Panel {
            Muted("Today's workout")
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FigureBox(todays.ids.first(), Modifier.size(width = 92.dp, height = 72.dp))
                Column {
                    Text(todays.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Muted("${todays.ids.size} moves · about ${Data.minutes(todays, level)} min")
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { onStart(todays) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Start workout", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = onBrowse, modifier = Modifier.fillMaxWidth()) { Text("Browse all workouts") }
        }

        Panel {
            Text("This week", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                for (i in 0..6) {
                    val date = monday.plusDays(i.toLong())
                    val done = store.history.any { it.date == date.toString() }
                    val isToday = date == now
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (done) Teal else variant)
                                .border(if (isToday) 2.dp else 0.dp, if (isToday) primary else Color.Transparent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (done) "✓" else "", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Muted(Data.dayNames[i])
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat("This week", "${store.history.count { it.date >= monday.toString() }}", "workouts", Modifier.weight(1f))
            Stat("Burned", "${store.totalKcal()}", "kcal in total", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat("Eat daily", "${plan.target}", "kcal target", Modifier.weight(1f))
            Stat("BMI", String.format(java.util.Locale.US, "%.1f", plan.bmi), plan.category, Modifier.weight(1f))
        }

        Panel {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("💧 Water", fontWeight = FontWeight.Bold)
                Muted("$glasses / ${plan.glasses} glasses")
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (0 until plan.glasses).chunked(6).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { i ->
                            val shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 12.dp, bottomEnd = 12.dp)
                            Box(
                                Modifier
                                    .size(width = 38.dp, height = 46.dp)
                                    .clip(shape)
                                    .border(2.dp, Teal, shape)
                                    .clickable { store.setWater(today(), if (glasses == i + 1) i else i + 1) },
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                if (i < glasses) {
                                    Box(Modifier.fillMaxWidth().fillMaxHeight(0.75f).background(Teal))
                                }
                            }
                        }
                    }
                }
            }
            Muted("Tap a glass each time you drink one.", Modifier.padding(top = 8.dp))
        }

        Panel {
            Text("💡 Tip of the day", fontWeight = FontWeight.Bold)
            Muted(Data.tips[now.dayOfYear % Data.tips.size], Modifier.padding(top = 4.dp))
        }
    }
}

// ======================= Workouts =======================

@Composable
fun WorkoutScreen(store: Store, onStart: (Routine) -> Unit) {
    val level = Data.levels[store.level]
    val weight = store.profile?.weightKg ?: 70.0
    var cat by remember { mutableStateOf("All") }
    var open by remember { mutableStateOf<String?>(null) }
    var building by remember { mutableStateOf(false) }
    val picked = remember { mutableStateListOf<String>() }

    Screen("Workouts", "No equipment needed. Just you.") {
        Panel {
            Text("Difficulty", fontWeight = FontWeight.Bold)
            PillRow {
                Data.levels.forEachIndexed { i, l -> Pill(l.name, store.level == i) { store.updateLevel(i) } }
            }
            Muted("${level.work}s work · ${level.rest}s rest")
        }

        SectionTitle("Routines")
        Data.routines.forEach { r ->
            Panel {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    EmojiBox(r.emoji)
                    Column(Modifier.weight(1f)) {
                        Text(r.name, fontWeight = FontWeight.Bold)
                        Muted("${r.ids.size} moves · about ${Data.minutes(r, level)} min")
                        Muted(r.ids.mapNotNull { Data.byId[it]?.emoji }.joinToString(" "))
                    }
                    Button(onClick = { onStart(r) }, shape = RoundedCornerShape(14.dp)) { Text("Start") }
                }
            }
        }

        SectionTitle("Build your own")
        Panel {
            Muted("Pick moves from the library below and we'll turn them into a workout.")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Pill(if (building) "Cancel" else "Start building", building) {
                    building = !building
                    if (!building) picked.clear()
                }
                if (building && picked.isNotEmpty()) {
                    Button(
                        onClick = { onStart(Routine("Custom workout", "🛠️", "Your own mix", picked.toList())) },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Start (${picked.size} moves)")
                    }
                }
            }
        }

        InlineAd()
        SectionTitle("Exercise library")
        PillRow {
            Data.categories.forEach { c -> Pill(c, cat == c) { cat = c } }
        }
        Data.exercises.filter { cat == "All" || it.cat == cat }.forEach { e ->
            val isPicked = picked.contains(e.id)
            val isOpen = open == e.id
            Panel(
                Modifier.clip(RoundedCornerShape(20.dp)).clickable {
                    if (building) {
                        if (isPicked) picked.remove(e.id) else picked.add(e.id)
                    } else {
                        open = if (isOpen) null else e.id
                    }
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FigureBox(e.id, Modifier.size(width = 92.dp, height = 72.dp))
                    Column(Modifier.weight(1f)) {
                        Text(e.name, fontWeight = FontWeight.Bold)
                        Muted("${e.cat} · ${e.focus}")
                    }
                    if (building) Text(if (isPicked) "✅" else "⬜", fontSize = 24.sp)
                }
                if (isOpen && !building) {
                    Spacer(Modifier.height(12.dp))
                    FigureBox(e.id, Modifier.fillMaxWidth().height(200.dp))
                    Spacer(Modifier.height(12.dp))
                    e.steps.forEachIndexed { i, s ->
                        Text("${i + 1}. $s", fontSize = 15.sp, modifier = Modifier.padding(vertical = 2.dp))
                    }
                    Muted(
                        "Burns about ${(e.met * weight / 60.0).roundToInt()} kcal per minute for you",
                        Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

// ======================= Diet =======================

@Composable
fun DietScreen(store: Store) {
    val p = store.profile ?: return
    val plan = remember(p) { Data.plan(p) }
    val day = LocalDate.now().dayOfWeek.value - 1
    val t = today()
    val slots = listOf(
        Triple("🌅", "Breakfast", 0.25),
        Triple("☀️", "Lunch", 0.35),
        Triple("🍎", "Snack", 0.10),
        Triple("🌙", "Dinner", 0.30)
    )
    val eatenKcal = slots.indices
        .filter { store.eaten.contains("$t:$it") }
        .sumOf { (plan.target * slots[it].third).roundToInt() }
    val target = plan.target.toFloat()

    Screen("Your diet", "Built from your weight, height, age and goal") {
        Panel {
            Muted("Daily target")
            Text("${plan.target} kcal", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
            Muted(
                "Your body burns about ${plan.tdee} kcal a day. " + when (p.goal) {
                    0 -> "We aim about 20% lower for gentle, steady fat loss."
                    2 -> "We aim about 12% higher to support muscle gain."
                    else -> "This target keeps your weight steady."
                }
            )
            MacroBar("Protein", plan.protein, plan.protein * 4f / target, Pink)
            MacroBar("Carbs", plan.carbs, plan.carbs * 4f / target, Sun)
            MacroBar("Fat", plan.fat, plan.fat * 9f / target, Teal)
            if (plan.note.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(plan.note, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
            }
        }

        Panel {
            Text("Eaten today", fontWeight = FontWeight.Bold)
            Muted("$eatenKcal of ${plan.target} kcal (tick meals below)")
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (eatenKcal / target).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = Teal,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        InlineAd()

        Panel {
            Text("Your body", fontWeight = FontWeight.Bold)
            Muted(
                "BMI ${String.format(java.util.Locale.US, "%.1f", plan.bmi)} (${plan.category}). " +
                    "A healthy weight for your height is about ${plan.minKg} to ${plan.maxKg} kg."
            )
            Muted("Aim for ${plan.glasses} glasses of water a day.", Modifier.padding(top = 4.dp))
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle("Today's meals")
        }
        PillRow {
            Pill("Non-veg", !p.veg) { store.saveProfile(p.copy(veg = false)) }
            Pill("Vegetarian", p.veg) { store.saveProfile(p.copy(veg = true)) }
        }
        slots.forEachIndexed { i, s ->
            val kcal = (plan.target * s.third).roundToInt()
            val key = "$t:$i"
            Panel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${s.first} ${s.second}", fontWeight = FontWeight.Bold)
                        Muted("About $kcal kcal · ${(plan.protein * s.third).roundToInt()} g protein")
                    }
                    Checkbox(checked = store.eaten.contains(key), onCheckedChange = { store.toggleEaten(key) })
                }
                Text(Data.meal(p.veg, i, day), fontSize = 16.sp, modifier = Modifier.padding(top = 6.dp))
                Muted("Swap idea: ${Data.meal(p.veg, i, day + 3)}", Modifier.padding(top = 2.dp))
            }
        }
        Muted(
            "General guidance only, not medical advice. If you have a health condition, are pregnant, " +
                "or are under 18, check with a doctor or dietitian first."
        )
    }
}

// ======================= Progress =======================

@Composable
fun ProgressScreen(store: Store) {
    var wText by remember { mutableStateOf("") }
    val ws = store.weights.toList()
    val line = Pink
    val dot = MaterialTheme.colorScheme.onSurface
    val best = store.bestStreak()
    val count = store.history.size
    val kc = store.totalKcal()
    val mins = store.totalMinutes()
    val now = LocalDate.now()

    Screen("Progress", "Small wins add up") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat("Workouts", "$count", "completed", Modifier.weight(1f))
            Stat("Time", "$mins", "minutes", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat("Burned", "$kc", "kcal", Modifier.weight(1f))
            Stat("Best streak", "$best", "days", Modifier.weight(1f))
        }

        Panel {
            Text("Last 7 days (minutes)", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().height(120.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                for (i in 6 downTo 0) {
                    val d = now.minusDays(i.toLong())
                    val m = store.minutesOn(d.toString())
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        Muted(if (m > 0) "$m" else "")
                        Box(
                            Modifier
                                .width(26.dp)
                                .height((minOf(m * 3, 80)).coerceAtLeast(4).dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(if (m > 0) Teal else MaterialTheme.colorScheme.surfaceVariant)
                        )
                        Muted(Data.dayNames[d.dayOfWeek.value - 1].take(1))
                    }
                }
            }
        }

        Panel {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Weight", fontWeight = FontWeight.Bold)
                if (ws.size > 1) {
                    val ch = ws.last().kg - ws.first().kg
                    Muted((if (ch > 0) "+" else "") + String.format(java.util.Locale.US, "%.1f", ch) + " kg since start")
                } else {
                    Muted(if (ws.isEmpty()) "" else "${kgText(ws.last().kg)} kg")
                }
            }
            if (ws.size > 1) {
                Canvas(Modifier.fillMaxWidth().height(140.dp).padding(vertical = 10.dp)) {
                    val lo = ws.minOf { it.kg } - 1.0
                    val hi = ws.maxOf { it.kg } + 1.0
                    val w = size.width
                    val h = size.height
                    val path = Path()
                    val pts = ws.mapIndexed { i, e ->
                        Offset(w * i / (ws.size - 1), h - ((e.kg - lo) / (hi - lo)).toFloat() * h)
                    }
                    pts.forEachIndexed { i, o -> if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y) }
                    drawPath(path, line, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    pts.forEach { drawCircle(dot, radius = 4.dp.toPx(), center = it) }
                }
            } else {
                Muted("Log your weight on a few different days to see your trend.", Modifier.padding(vertical = 8.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = wText,
                    onValueChange = { wText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(5) },
                    label = { Text("Today's weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val v = wText.replace(',', '.').toDoubleOrNull()
                        if (v != null && v >= 30.0 && v <= 250.0) {
                            store.logWeight(v)
                            wText = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Log")
                }
            }
        }

        InlineAd()

        val badges = listOf(
            Triple("🌱", "First workout", count >= 1),
            Triple("🔥", "3-day streak", best >= 3),
            Triple("⚡", "7-day streak", best >= 7),
            Triple("💪", "10 workouts", count >= 10),
            Triple("🏅", "500 kcal", kc >= 500),
            Triple("🚀", "2,000 kcal", kc >= 2000),
            Triple("⏱️", "5 hours", mins >= 300),
            Triple("👑", "30 workouts", count >= 30)
        )
        Panel {
            Text("Badges", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            badges.chunked(4).forEach { rowItems ->
                Row(Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                    rowItems.forEach { b ->
                        Column(
                            Modifier.weight(1f).alpha(if (b.third) 1f else 0.3f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(b.first, fontSize = 30.sp)
                            Text(b.second, fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        Panel {
            Text("Recent workouts", fontWeight = FontWeight.Bold)
            if (store.history.isEmpty()) {
                Muted("No workouts yet. Start one from the Workouts tab.", Modifier.padding(top = 6.dp))
            } else {
                store.history.takeLast(10).reversed().forEach { h ->
                    Row(
                        Modifier.fillMaxWidth().padding(top = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(h.name, fontWeight = FontWeight.SemiBold)
                            Muted(h.date)
                        }
                        Muted("${h.minutes} min · ${h.kcal} kcal")
                    }
                }
            }
        }
    }
}

// ======================= Settings =======================

@Composable
fun SettingsScreen(store: Store, askNotif: () -> Unit) {
    val p = store.profile ?: return
    var saved by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    val privacyActivity = LocalContext.current.findActivity()

    Screen("Me", "Your profile and settings") {
        SectionTitle("Profile")
        ProfileForm(p, "Save profile") {
            store.saveProfile(it)
            saved = true
        }
        if (saved) Muted("Saved ✓ Your plan has been updated.")

        SectionTitle("Reminders")
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Daily workout reminder", fontWeight = FontWeight.Bold)
                    Muted("A friendly nudge at your chosen time")
                }
                Switch(
                    checked = store.reminderOn,
                    onCheckedChange = {
                        if (it) askNotif()
                        store.setReminder(it, store.reminderHour, store.reminderMin)
                    }
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill("Hr −", false) {
                    store.setReminder(store.reminderOn, (store.reminderHour + 23) % 24, store.reminderMin)
                }
                Pill("Hr +", false) {
                    store.setReminder(store.reminderOn, (store.reminderHour + 1) % 24, store.reminderMin)
                }
                Text(
                    String.format(java.util.Locale.US, "%02d:%02d", store.reminderHour, store.reminderMin),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                Pill("Min −", false) {
                    store.setReminder(store.reminderOn, store.reminderHour, (store.reminderMin + 45) % 60)
                }
                Pill("Min +", false) {
                    store.setReminder(store.reminderOn, store.reminderHour, (store.reminderMin + 15) % 60)
                }
            }
        }

        SectionTitle("App")
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Workout sounds", fontWeight = FontWeight.Bold)
                    Muted("Beeps for countdowns and changes")
                }
                Switch(checked = store.sound, onCheckedChange = { store.updateSound(it) })
            }
            Spacer(Modifier.height(12.dp))
            Text("Theme", fontWeight = FontWeight.Bold)
            PillRow {
                Pill("System", store.theme == 0) { store.updateTheme(0) }
                Pill("Light", store.theme == 1) { store.updateTheme(1) }
                Pill("Dark", store.theme == 2) { store.updateTheme(2) }
            }
        }

        if (ConsentManager.privacyOptionsRequired) {
            SectionTitle("Privacy")
            Panel {
                Text("Ad privacy", fontWeight = FontWeight.Bold)
                Muted("Review or change your advertising consent choices.")
                Button(
                    onClick = {
                        privacyActivity?.let {
                            ConsentManager.showPrivacyOptions(it)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Privacy options")
                }
            }
        }

        Button(
            onClick = { confirmReset = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
        ) {
            Text("Reset all data")
        }
        Muted("FitNest is free and supported by ads. Thanks for keeping the app alive.")
        Muted("FitNest 1.0 · Stay consistent, not perfect.")
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Reset everything?") },
            text = { Text("This deletes your profile, workouts, weight log and settings from this phone.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    store.resetAll()
                }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } }
        )
    }
}
