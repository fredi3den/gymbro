package app.gymbro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gymbro.exercise
import kotlinx.coroutines.delay

private data class Preset(val name: String, val work: Int, val rest: Int, val rounds: Int, val exerciseId: String)

private val Presets = listOf(
    Preset("Rope 10", 40, 20, 10, "rope.basic"),
    Preset("Rope Tabata", 20, 10, 8, "rope.basic"),
    Preset("Boxer rounds", 180, 60, 5, "rope.boxer"),
    Preset("Double-under EMOM", 30, 30, 10, "rope.double-under"),
    Preset("Tabata", 20, 10, 8, "cardio.burpee"),
    Preset("EMOM 10", 45, 15, 10, "cardio.burpee"),
)

private val LogOptions = listOf("rope.basic", "rope.alt", "rope.boxer", "rope.high-knees", "rope.double-under", "cardio.burpee", "cardio.climber", "legs.jump-squat")

private enum class Phase { SETUP, PREP, WORK, REST, DONE }

/** Work/rest interval timer for jump rope, Tabata and EMOM. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimerScreen(sound: Boolean, onBack: () -> Unit, onLog: (exerciseId: String, rounds: Int, work: Int, startedAt: Long) -> Unit) {
    val context = LocalContext.current
    var work by rememberSaveable { mutableIntStateOf(40) }
    var rest by rememberSaveable { mutableIntStateOf(20) }
    var rounds by rememberSaveable { mutableIntStateOf(10) }
    var exId by rememberSaveable { mutableStateOf("rope.basic") }

    var phase by remember { mutableStateOf(Phase.SETUP) }
    var round by remember { mutableIntStateOf(1) }
    var remainingMs by remember { mutableLongStateOf(0L) }
    var paused by remember { mutableStateOf(false) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var completedRounds by remember { mutableIntStateOf(0) }
    var logged by remember { mutableStateOf(false) }

    val view = LocalView.current
    DisposableEffect(phase) {
        view.keepScreenOn = phase == Phase.PREP || phase == Phase.WORK || phase == Phase.REST
        onDispose { view.keepScreenOn = false }
    }

    fun start() {
        phase = Phase.PREP
        round = 1
        completedRounds = 0
        remainingMs = 5_000
        paused = false
        logged = false
        startedAt = System.currentTimeMillis()
    }

    LaunchedEffect(phase, paused) {
        if (paused || phase == Phase.SETUP || phase == Phase.DONE) return@LaunchedEffect
        var last = System.currentTimeMillis()
        var lastSecond = ((remainingMs + 999) / 1000).toInt()
        while (true) {
            delay(50)
            val now = System.currentTimeMillis()
            remainingMs -= now - last
            last = now
            val sec = ((remainingMs + 999) / 1000).toInt()
            if (sec != lastSecond) {
                lastSecond = sec
                if (sec in 1..3 && sound) Feedback.beep()
            }
            if (remainingMs <= 0) {
                when (phase) {
                    Phase.PREP -> { phase = Phase.WORK; remainingMs = work * 1000L }
                    Phase.WORK -> {
                        completedRounds = round
                        if (round >= rounds) {
                            phase = Phase.DONE
                            Feedback.done(context, sound)
                            return@LaunchedEffect
                        }
                        if (rest > 0) { phase = Phase.REST; remainingMs = rest * 1000L } else { round++; remainingMs = work * 1000L }
                    }
                    Phase.REST -> { round++; phase = Phase.WORK; remainingMs = work * 1000L }
                    else -> {}
                }
                if (sound) Feedback.beep(long = true)
                Feedback.vibrate(context, 200)
                // A phase change restarts this effect; with no rest, work rounds follow each other here.
                lastSecond = ((remainingMs + 999) / 1000).toInt()
            }
        }
    }

    androidx.activity.compose.BackHandler(onBack = onBack)
    val bg = when (phase) {
        Phase.WORK -> Flame
        Phase.REST -> Teal
        Phase.PREP -> Ink
        else -> Cream
    }
    Box(Modifier.fillMaxSize().background(bg)) {
        if (phase == Phase.SETUP) {
            Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp).navigationBarsPadding()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                    Text("Interval timer", style = MaterialTheme.typography.headlineSmall)
                }
                Spacer(Modifier.height(12.dp))
                SectionHeader("Presets")
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Presets.forEach { p ->
                        PillChip(
                            p.name,
                            selected = work == p.work && rest == p.rest && rounds == p.rounds && exId == p.exerciseId,
                            onClick = { work = p.work; rest = p.rest; rounds = p.rounds; exId = p.exerciseId },
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                SoftCard {
                    Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Stepper(work, { work = it.coerceAtLeast(5) }, step = 5, label = "work", format = { formatClock(it) })
                        Spacer(Modifier.height(12.dp))
                        Stepper(rest, { rest = it }, step = 5, label = "rest", format = { formatClock(it) })
                        Spacer(Modifier.height(12.dp))
                        Stepper(rounds, { rounds = it.coerceAtLeast(1) }, label = "rounds")
                    }
                }
                Spacer(Modifier.height(16.dp))
                SectionHeader("Log it as")
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LogOptions.forEach { id ->
                        PillChip(exercise(id)?.name?.removePrefix("Jump rope: ")?.replaceFirstChar { it.uppercase() } ?: id, exId == id, { exId = id })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Total ${formatClock(rounds * work + (rounds - 1) * rest)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                Spacer(Modifier.height(20.dp))
                FlameButton("Start", ::start, Modifier.fillMaxWidth(), icon = Icons.Filled.PlayArrow)
            }
        } else {
            Column(
                Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val fg = if (phase == Phase.DONE) Ink else Color.White
                Text(
                    when (phase) {
                        Phase.PREP -> "GET READY"
                        Phase.WORK -> "WORK"
                        Phase.REST -> "REST"
                        else -> "DONE! 🎉"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = fg,
                )
                if (phase != Phase.DONE) {
                    Text(
                        formatClock(((remainingMs + 999) / 1000).toInt()),
                        fontSize = 110.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = Nunito,
                        color = fg,
                    )
                    Text("Round $round of $rounds", style = MaterialTheme.typography.titleLarge, color = fg.copy(alpha = 0.85f))
                    Spacer(Modifier.height(32.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        RoundIconButton(if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause, if (paused) "Resume" else "Pause", size = 72.dp) {
                            paused = !paused
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    TextButton(onClick = { phase = Phase.DONE }) { Text("Stop", color = fg, style = MaterialTheme.typography.titleMedium) }
                } else {
                    Spacer(Modifier.height(8.dp))
                    Text("$completedRounds rounds × ${formatClock(work)}", style = MaterialTheme.typography.titleMedium, color = InkSoft)
                    Spacer(Modifier.height(28.dp))
                    if (completedRounds > 0 && !logged) {
                        FlameButton("Save as workout", {
                            onLog(exId, completedRounds, work, startedAt)
                            logged = true
                        }, Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                    } else if (logged) {
                        Text("Saved ✓", style = MaterialTheme.typography.titleMedium, color = Teal.darken(0.8f))
                        Spacer(Modifier.height(10.dp))
                    }
                    FlameButton("Again", ::start, Modifier.fillMaxWidth(), color = Ink)
                    TextButton(onClick = { phase = Phase.SETUP }) { Text("Change settings", color = Ink) }
                    TextButton(onClick = onBack) { Text("Close", color = Ink) }
                }
            }
        }
    }
}
