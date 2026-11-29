package com.fitnest.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class Store(private val ctx: Context) {

    private val sp = ctx.getSharedPreferences("fitnest", Context.MODE_PRIVATE)

    var profile by mutableStateOf<Profile?>(null)
        private set
    var level by mutableIntStateOf(0)
        private set
    var sound by mutableStateOf(true)
        private set
    var theme by mutableIntStateOf(0)
        private set
    var reminderOn by mutableStateOf(false)
        private set
    var reminderHour by mutableIntStateOf(18)
        private set
    var reminderMin by mutableIntStateOf(0)
        private set
    var exercisesDone by mutableIntStateOf(0)
        private set

    val history = mutableStateListOf<Session>()
    val weights = mutableStateListOf<WeightEntry>()
    val water = mutableStateMapOf<String, Int>()
    val eaten = mutableStateListOf<String>()

    init {
        load()
    }

    // ---------- loading ----------

    private fun load() {
        try {
            sp.getString("profile", null)?.let { s ->
                val o = JSONObject(s)
                profile = Profile(
                    o.getString("name"), o.getInt("age"), o.getBoolean("male"),
                    o.getInt("h"), o.getDouble("w"), o.getInt("goal"),
                    o.getInt("act"), o.getBoolean("veg")
                )
            }
            level = sp.getInt("level", 0).coerceIn(0, Data.levels.size - 1)
            sound = sp.getBoolean("sound", true)
            theme = sp.getInt("theme", 0)
            reminderOn = sp.getBoolean("rem_on", false)
            reminderHour = sp.getInt("rem_h", 18)
            reminderMin = sp.getInt("rem_m", 0)
            exercisesDone = sp.getInt("ex_done", 0)

            sp.getString("hist", null)?.let { s ->
                val a = JSONArray(s)
                for (i in 0 until a.length()) {
                    val o = a.getJSONObject(i)
                    history.add(Session(o.getString("d"), o.getString("n"), o.getInt("m"), o.getInt("k")))
                }
            }
            sp.getString("weights", null)?.let { s ->
                val a = JSONArray(s)
                for (i in 0 until a.length()) {
                    val o = a.getJSONObject(i)
                    weights.add(WeightEntry(o.getString("d"), o.getDouble("w")))
                }
            }
            sp.getString("water", null)?.let { s ->
                val o = JSONObject(s)
                val keys = o.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    water[k] = o.getInt(k)
                }
            }
            sp.getString("eaten", null)?.let { s ->
                val a = JSONArray(s)
                for (i in 0 until a.length()) eaten.add(a.getString(i))
            }
        } catch (e: Exception) {
            // Corrupt data: keep whatever loaded and carry on.
        }
    }

    // ---------- profile ----------

    private fun persistProfile(p: Profile) {
        val o = JSONObject()
        o.put("name", p.name)
        o.put("age", p.age)
        o.put("male", p.male)
        o.put("h", p.heightCm)
        o.put("w", p.weightKg)
        o.put("goal", p.goal)
        o.put("act", p.activity)
        o.put("veg", p.veg)
        sp.edit().putString("profile", o.toString()).apply()
    }

    fun saveProfile(p: Profile) {
        val weightChanged = profile?.weightKg != p.weightKg
        profile = p
        persistProfile(p)
        if (weightChanged) pushWeight(p.weightKg)
    }

    // ---------- weight ----------

    private fun pushWeight(kg: Double) {
        val t = today()
        val last = weights.lastOrNull()
        if (last != null && last.date == t) {
            weights[weights.lastIndex] = WeightEntry(t, kg)
        } else {
            weights.add(WeightEntry(t, kg))
        }
        val a = JSONArray()
        for (e in weights) a.put(JSONObject().put("d", e.date).put("w", e.kg))
        sp.edit().putString("weights", a.toString()).apply()
    }

    fun logWeight(kg: Double) {
        pushWeight(kg)
        profile?.let {
            val p = it.copy(weightKg = kg)
            profile = p
            persistProfile(p)
        }
    }

    // ---------- workouts ----------

    fun addSession(s: Session) {
        history.add(s)
        val a = JSONArray()
        for (h in history) {
            a.put(JSONObject().put("d", h.date).put("n", h.name).put("m", h.minutes).put("k", h.kcal))
        }
        sp.edit().putString("hist", a.toString()).apply()
    }

    fun streak(): Int {
        val days = history.map { it.date }.toSet()
        var d = LocalDate.now()
        if (!days.contains(d.toString())) d = d.minusDays(1)
        var n = 0
        while (days.contains(d.toString())) {
            n++
            d = d.minusDays(1)
        }
        return n
    }

    fun bestStreak(): Int {
        val days = history.map { it.date }.toSet().map { LocalDate.parse(it) }.sorted()
        var best = 0
        var run = 0
        var prev: LocalDate? = null
        for (d in days) {
            run = if (prev != null && prev.plusDays(1) == d) run + 1 else 1
            if (run > best) best = run
            prev = d
        }
        return best
    }

    fun totalKcal(): Int = history.sumOf { it.kcal }

    fun totalMinutes(): Int = history.sumOf { it.minutes }

    fun minutesOn(date: String): Int = history.filter { it.date == date }.sumOf { it.minutes }

    // ---------- water and meals ----------

    fun setWater(date: String, glasses: Int) {
        water[date] = glasses
        val o = JSONObject()
        // keep the last 90 days only
        val cutoff = LocalDate.now().minusDays(90).toString()
        for ((k, v) in water) if (k >= cutoff) o.put(k, v)
        sp.edit().putString("water", o.toString()).apply()
    }

    fun toggleEaten(key: String) {
        if (eaten.contains(key)) eaten.remove(key) else eaten.add(key)
        val cutoff = LocalDate.now().minusDays(30).toString()
        eaten.removeAll { it.substringBefore(':') < cutoff }
        val a = JSONArray()
        for (k in eaten) a.put(k)
        sp.edit().putString("eaten", a.toString()).apply()
    }

    // ---------- settings ----------

    fun updateLevel(i: Int) {
        level = i
        sp.edit().putInt("level", i).apply()
    }

    fun updateSound(on: Boolean) {
        sound = on
        sp.edit().putBoolean("sound", on).apply()
    }

    fun updateTheme(t: Int) {
        theme = t
        sp.edit().putInt("theme", t).apply()
    }

    fun setReminder(on: Boolean, h: Int, m: Int) {
        reminderOn = on
        reminderHour = h
        reminderMin = m
        sp.edit().putBoolean("rem_on", on).putInt("rem_h", h).putInt("rem_m", m).apply()
        if (on) Reminder.schedule(ctx, h, m) else Reminder.cancel(ctx)
    }

    /** Counts one finished exercise. Returns true when it is time for a full-screen ad. */
    fun countExercise(): Boolean {
        exercisesDone += 1
        sp.edit().putInt("ex_done", exercisesDone).apply()
        return exercisesDone % AdManager.EXERCISES_PER_AD == 0
    }

    fun resetAll() {
        Reminder.cancel(ctx)
        sp.edit().clear().apply()
        history.clear()
        weights.clear()
        water.clear()
        eaten.clear()
        level = 0
        sound = true
        theme = 0
        reminderOn = false
        reminderHour = 18
        reminderMin = 0
        exercisesDone = 0
        profile = null
    }
}
