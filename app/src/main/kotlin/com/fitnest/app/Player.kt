package com.fitnest.app

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

enum class Phase { READY, WORK, REST }

@Composable
fun PlayerScreen(store: Store, routine: Routine, onFinish: (Session?) -> Unit) {
    val ctx = LocalContext.current
    val view = LocalView.current
    val level = Data.levels[store.level]
    val weight = store.profile?.weightKg ?: 70.0
    val ids = routine.ids

    var idx by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf(Phase.READY) }
    var left by remember { mutableIntStateOf(5) }
    var total by remember { mutableIntStateOf(5) }
    var paused by remember { mutableStateOf(false) }
    var workSecs by remember { mutableIntStateOf(0) }
    var elapsed by remember { mutableIntStateOf(0) }
    var kcal by remember { mutableDoubleStateOf(0.0) }
    var finished by remember { mutableStateOf(false) }
    var askQuit by remember { mutableStateOf(false) }

    val tone = remember {
        try {
            ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        } catch (e: Exception) {
            null
        }
    }

    DisposableEffect(Unit) {
        onDispose { tone?.release() }
    }
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    fun beep(long: Boolean) {
        if (!store.sound) return
        try {
            tone?.startTone(ToneGenerator.TONE_PROP_BEEP, if (long) 350 else 120)
        } catch (e: Exception) {
            // ignore audio problems
        }
    }

    fun buzz() {
        try {
            val v = ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            v?.vibrate(VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (e: Exception) {
            // ignore vibration problems
        }
    }

    fun finishNow(save: Boolean) {
        if (save && workSecs >= 20) {
            val mins = (elapsed / 60.0).roundToInt().coerceAtLeast(1)
            onFinish(Session(today(), routine.name, mins, kcal.roundToInt()))
        } else {
            onFinish(null)
        }
    }

    fun advance() {
        when (phase) {
            Phase.READY -> {
                phase = Phase.WORK
                left = level.work
                total = level.work
                beep(true)
                buzz()
            }
            Phase.WORK -> {
                if (idx >= ids.lastIndex) {
                    finished = true
                } else {
                    phase = Phase.REST
                    left = level.rest
                    total = level.rest
                    beep(true)
                    buzz()
                }
            }
            Phase.REST -> {
                idx += 1
                phase = Phase.WORK
                left = level.work
                total = level.work
                beep(true)
                buzz()
            }
        }
    }

    LaunchedEffect(Unit) {
        while (!finished) {
            delay(1000)
            if (finished) break
            if (paused) continue
            left -= 1
            if (phase != Phase.READY) elapsed += 1
            if (phase == Phase.WORK) {
                workSecs += 1
                kcal += (Data.byId[ids[idx]]?.met ?: 5.0) * weight / 3600.0
            }
            if (left in 1..3) beep(false)
            if (left <= 0) advance()
        }
        finishNow(true)
    }

    BackHandler {
        paused = true
        askQuit = true
    }

    val cur = Data.byId[ids[idx]]
    val nxt = if (idx < ids.lastIndex) Data.byId[ids[idx + 1]] else null
    val accent = if (phase == Phase.WORK) Pink else Teal
    val progress = (idx + (if (phase == Phase.REST) 1 else 0)).toFloat() / ids.size

    Surface(Modifier.fillMaxSize(), color = Ink, contentColor = Color.White) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("${routine.name} · ${idx + 1}/${ids.size}", color = Soft, fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = Pink,
                trackColor = Track
            )

            Spacer(Modifier.weight(1f))

            when (phase) {
                Phase.READY -> {
                    Text("Get ready", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Text("First up", color = Soft, modifier = Modifier.padding(top = 12.dp))
                    Text(cur?.emoji ?: "", fontSize = 72.sp)
                    Text(cur?.name ?: "", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Phase.WORK -> {
                    Text(cur?.emoji ?: "", fontSize = 80.sp)
                    Text(
                        cur?.name ?: "",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    cur?.steps?.forEach { s ->
                        Text(s, color = Soft, fontSize = 15.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
                Phase.REST -> {
                    Text("Rest 😮‍💨", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Up next", color = Soft, modifier = Modifier.padding(top = 12.dp))
                    Text(nxt?.emoji ?: "", fontSize = 72.sp)
                    Text(nxt?.name ?: "", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.weight(1f))

            Ring(
                frac = if (total > 0) left.toFloat() / total else 0f,
                color = accent,
                track = Track,
                diameter = 170.dp,
                stroke = 14.dp
            ) {
                Text(left.toString(), fontSize = 56.sp, fontWeight = FontWeight.ExtraBold, color = accent)
            }
            Text(
                "🔥 ${kcal.roundToInt()} kcal so far",
                color = Soft,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 12.dp)
            )

            Spacer(Modifier.weight(1f))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        if (idx > 0) {
                            idx -= 1
                            phase = Phase.WORK
                            left = level.work
                            total = level.work
                        }
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Track, contentColor = Color.White)
                ) { Text("⏮ Back") }
                Button(
                    onClick = { paused = !paused },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Track, contentColor = Color.White)
                ) { Text(if (paused) "▶ Resume" else "⏸ Pause") }
                Button(
                    onClick = { advance() },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) { Text("Skip ⏭") }
            }
            TextButton(onClick = {
                paused = true
                askQuit = true
            }) {
                Text("End workout", color = Soft)
            }
        }
    }

    if (askQuit) {
        val canSave = workSecs >= 20
        AlertDialog(
            onDismissRequest = {
                askQuit = false
                paused = false
            },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("End workout?") },
            text = {
                Text(
                    if (canSave) "Save the progress you've made so far, or keep going."
                    else "Not enough time logged to save yet."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    askQuit = false
                    finishNow(canSave)
                }) { Text(if (canSave) "Save & finish" else "End workout") }
            },
            dismissButton = {
                TextButton(onClick = {
                    askQuit = false
                    paused = false
                }) { Text("Keep going") }
            }
        )
    }
}
