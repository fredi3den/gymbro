package app.gymbro.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gymbro.AppData
import app.gymbro.Entry
import app.gymbro.GymViewModel
import app.gymbro.RestTimer
import app.gymbro.SESSIONS_TO_PROGRESS
import app.gymbro.Session
import app.gymbro.chain
import app.gymbro.exercise
import app.gymbro.formatValue
import app.gymbro.previousEntries
import app.gymbro.shifted
import app.gymbro.streakAtTop
import app.gymbro.targetText
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(
    data: AppData,
    session: Session,
    rest: RestTimer?,
    vm: GymViewModel,
    onMinimize: () -> Unit,
) {
    // Keep the screen on while training.
    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(250)
        }
    }

    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val current = session.entries.firstOrNull { it.id == selected }
        ?: session.entries.firstOrNull { it.sets.size < it.targetSets }
    var picking by remember { mutableStateOf(false) }
    var confirmFinish by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }
    var holdFor by remember { mutableStateOf<Entry?>(null) }
    var menuOpen by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(Cream)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMinimize) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                Column(Modifier.weight(1f)) {
                    Text(session.title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${formatClock(((now - session.startedAt) / 1000).toInt())} · ${session.entries.sumOf { it.sets.size }} sets",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, "More") }
                    DropdownMenu(menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Discard workout") }, onClick = { menuOpen = false; confirmDiscard = true })
                    }
                }
                Spacer(Modifier.width(4.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(14.dp)).background(Ink).clickable { confirmFinish = true }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Text("Finish", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
                Spacer(Modifier.width(8.dp))
            }

            AnimatedVisibility(rest != null, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                var shown by remember { mutableStateOf(rest) }
                if (rest != null) shown = rest
                shown?.let { RestBar(it, now, onAdd = { vm.addRest(15) }, onSkip = vm::stopRest) }
            }

            if (session.note.isNotBlank()) {
                Text(
                    session.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(session.entries, key = { it.id }) { entry ->
                    EntryCard(
                        data = data,
                        session = session,
                        entry = entry,
                        expanded = entry.id == current?.id,
                        onSelect = { selected = entry.id },
                        onLog = { vm.logSet(entry.id, it) },
                        onHold = { holdFor = entry },
                        onRemoveSet = { vm.removeSet(entry.id, it) },
                        onShift = { vm.shiftEntry(entry.id, it) },
                        onMove = { vm.moveEntry(entry.id, it) },
                        onRemove = { vm.removeEntry(entry.id) },
                        onExtraSet = { vm.setTargetSets(entry.id, entry.targetSets + 1) },
                        modifier = Modifier.animateItem(),
                    )
                }
                item {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                            .border(BorderStroke(2.dp, Line), RoundedCornerShape(20.dp))
                            .clickable { picking = true }.padding(18.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Add, null, tint = Flame)
                        Spacer(Modifier.width(8.dp))
                        Text("Add exercise", style = MaterialTheme.typography.titleSmall, color = Flame)
                    }
                }
            }
        }
    }

    if (picking) {
        ExercisePicker(data, onPick = { vm.addExercise(it); picking = false }, onDismiss = { picking = false })
    }
    holdFor?.let { e ->
        HoldTimer(
            name = e.name,
            target = e.hi,
            sound = data.sound,
            onDone = { secs -> vm.logSet(e.id, secs); holdFor = null },
            onCancel = { holdFor = null },
        )
    }
    if (confirmFinish) {
        val logged = session.entries.sumOf { it.sets.size }
        AlertDialog(
            onDismissRequest = { confirmFinish = false },
            title = { Text("Finish workout?") },
            text = {
                Text(
                    if (logged == 0) "You haven't logged any sets, so nothing will be saved."
                    else "$logged sets will be saved. Exercises without sets are left out.",
                )
            },
            confirmButton = { TextButton(onClick = { confirmFinish = false; vm.finishWorkout() }) { Text("Finish") } },
            dismissButton = { TextButton(onClick = { confirmFinish = false }) { Text("Keep going") } },
        )
    }
    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text("Discard workout?") },
            text = { Text("Everything you logged in this workout will be deleted.") },
            confirmButton = { TextButton(onClick = { confirmDiscard = false; vm.discardWorkout() }) { Text("Discard") } },
            dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Cancel") } },
        )
    }
}

fun formatClock(totalSecs: Int): String {
    val s = totalSecs.coerceAtLeast(0)
    return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60) else "%d:%02d".format(s / 60, s % 60)
}

@Composable
private fun RestBar(rest: RestTimer, now: Long, onAdd: () -> Unit, onSkip: () -> Unit) {
    val left = ((rest.endsAt - now + 999) / 1000).toInt().coerceAtLeast(0)
    Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        SoftCard(color = Ink) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Timer, null, tint = Sunny)
                    Spacer(Modifier.width(10.dp))
                    Text("Rest", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(Modifier.width(10.dp))
                    Text(formatClock(left), style = MaterialTheme.typography.headlineSmall, color = Sunny, modifier = Modifier.weight(1f))
                    TextButton(onClick = onAdd) { Text("+15 s", color = Color.White) }
                    TextButton(onClick = onSkip) { Text("Skip", color = Color.White) }
                }
                Spacer(Modifier.height(6.dp))
                ProgressBar(1f - left.toFloat() / rest.total.coerceAtLeast(1), Sunny, height = 6.dp, track = Color.White.copy(alpha = 0.15f))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EntryCard(
    data: AppData,
    session: Session,
    entry: Entry,
    expanded: Boolean,
    onSelect: () -> Unit,
    onLog: (Int) -> Unit,
    onHold: () -> Unit,
    onRemoveSet: (Int) -> Unit,
    onShift: (Int) -> Unit,
    onMove: (Int) -> Unit,
    onRemove: () -> Unit,
    onExtraSet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ex = exercise(entry.exerciseId)
    val color = when {
        entry.skillId != null -> Lavender
        ex != null -> patternColor(ex.pattern)
        else -> Flame
    }
    val last = remember(entry.exerciseId, session.id, data.sessions.size) {
        data.previousEntries(entry.exerciseId, session.id).firstOrNull()
    }
    val nextIndex = entry.sets.size
    val suggested = last?.sets?.getOrNull(nextIndex)?.value ?: entry.sets.lastOrNull()?.value ?: if (entry.timed) entry.lo else entry.lo
    var value by remember(entry.id, entry.exerciseId) { mutableIntStateOf(suggested) }
    var menuOpen by remember { mutableStateOf(false) }
    var showCue by remember { mutableStateOf(false) }
    val done = entry.sets.size >= entry.targetSets

    SoftCard(onClick = if (expanded) null else onSelect, modifier = modifier) {
        Column(Modifier.padding(16.dp).animateContentSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    IconTile(if (entry.skillId != null) SkillIcon else patternIcon(ex?.pattern ?: app.gymbro.Pattern.PUSH), color, size = 40.dp, iconSize = 22.dp)
                    if (done) {
                        Box(
                            Modifier.align(Alignment.BottomEnd).size(18.dp).clip(CircleShape).background(Teal),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(12.dp)) }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).clickable { showCue = !showCue }) {
                    Text(entry.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(entry.targetText(), style = MaterialTheme.typography.labelMedium, color = InkSoft)
                        val stepLabel = entry.chainId?.let { cid ->
                            chain(cid)?.let { c -> "step ${c.steps.indexOf(entry.exerciseId) + 1}/${c.steps.size}" }
                        } ?: entry.skillNode?.let { "skill step ${it + 1}" }
                        if (stepLabel != null) {
                            Text("  ·  $stepLabel", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                        }
                    }
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, "Exercise options") }
                    DropdownMenu(menuOpen, onDismissRequest = { menuOpen = false }) {
                        if (entry.skillId == null && entry.shifted(-1) != null) {
                            DropdownMenuItem(text = { Text("Swap to easier") }, onClick = { menuOpen = false; onShift(-1) })
                        }
                        if (entry.skillId == null && entry.shifted(1) != null) {
                            DropdownMenuItem(text = { Text("Swap to harder") }, onClick = { menuOpen = false; onShift(1) })
                        }
                        DropdownMenuItem(text = { Text("Add a set") }, onClick = { menuOpen = false; onExtraSet() })
                        DropdownMenuItem(text = { Text("Move up") }, onClick = { menuOpen = false; onMove(-1) })
                        DropdownMenuItem(text = { Text("Move down") }, onClick = { menuOpen = false; onMove(1) })
                        DropdownMenuItem(text = { Text("Remove") }, onClick = { menuOpen = false; onRemove() })
                    }
                }
            }
            if (showCue && ex != null) {
                Spacer(Modifier.height(8.dp))
                Text(ex.cues, style = MaterialTheme.typography.bodySmall, color = InkSoft)
            }

            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val count = maxOf(entry.targetSets, entry.sets.size)
                for (i in 0 until count) {
                    val logged = entry.sets.getOrNull(i)
                    if (logged != null) {
                        SetChip(
                            text = formatValue(logged.value, entry.timed),
                            bg = if (logged.value >= entry.hi) Teal else if (logged.value >= entry.lo) TealSoft else FlameSoft,
                            fg = if (logged.value >= entry.hi) Color.White else Ink,
                            onClick = { onRemoveSet(i) },
                        )
                    } else {
                        val ghost = last?.sets?.getOrNull(i)?.value
                        SetChip(
                            text = ghost?.let { formatValue(it, entry.timed) } ?: "—",
                            bg = Color.White,
                            fg = InkSoft.copy(alpha = 0.7f),
                            border = true,
                            onClick = null,
                        )
                    }
                }
            }
            if (entry.sets.isNotEmpty() && expanded) {
                Text("Tap a logged set to remove it.", style = MaterialTheme.typography.labelSmall, color = InkSoft, modifier = Modifier.padding(top = 6.dp))
            }

            if (entry.chainId != null) {
                val streak = data.streakAtTop(entry, session.id)
                if (entry.hitTopNow() && streak in 1 until SESSIONS_TO_PROGRESS) {
                    Text(
                        "🔥 Top of the range! Do it next time too and you're ready for the next step.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Flame.darken(0.8f),
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            if (expanded) {
                Spacer(Modifier.height(14.dp))
                Stepper(
                    value = value,
                    onChange = { value = it },
                    step = if (entry.timed) 5 else 1,
                    label = (if (entry.timed) "seconds" else "reps") + if (entry.perSide) " per side" else "",
                    format = { if (entry.timed) formatValue(it, true) else it.toString() },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (entry.timed) {
                        FlameButton("Hold timer", onHold, Modifier.weight(1f), icon = Icons.Filled.Timer, color = Lavender)
                    }
                    FlameButton(
                        "Log set ${entry.sets.size + 1}",
                        { onLog(value) },
                        Modifier.weight(1f),
                        icon = Icons.Filled.Check,
                        color = if (done) Teal else Flame,
                    )
                }
            }
        }
    }
}

private fun Entry.hitTopNow(): Boolean = hi > 0 && sets.count { it.value >= hi } >= targetSets

@Composable
private fun SetChip(text: String, bg: Color, fg: Color, border: Boolean = false, onClick: (() -> Unit)?) {
    Box(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .then(if (border) Modifier.border(BorderStroke(1.5.dp, Line), RoundedCornerShape(12.dp)) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

/** Full-screen hold timer: 3-2-1, then counts up until you tap stop. */
@Composable
fun HoldTimer(name: String, target: Int, sound: Boolean, onDone: (Int) -> Unit, onCancel: () -> Unit) {
    val context = LocalContext.current
    var startAt by remember { mutableLongStateOf(System.currentTimeMillis() + 3000) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var lastBeep by remember { mutableIntStateOf(4) }
    var targetHit by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            val countdown = ((startAt - now + 999) / 1000).toInt()
            if (countdown in 1..3 && countdown < lastBeep) {
                lastBeep = countdown
                if (sound) Feedback.beep()
            }
            if (countdown <= 0 && lastBeep > 0) {
                lastBeep = 0
                if (sound) Feedback.beep(long = true)
            }
            val held = ((now - startAt) / 1000).toInt()
            if (!targetHit && target > 0 && held >= target) {
                targetHit = true
                Feedback.done(context, sound)
            }
            delay(50)
        }
    }
    val countdown = ((startAt - now + 999) / 1000).toInt()
    val held = ((now - startAt) / 1000).toInt().coerceAtLeast(0)
    androidx.activity.compose.BackHandler(onBack = onCancel)
    Box(
        Modifier.fillMaxSize().background(if (countdown > 0) Ink else if (targetHit) Teal else Lavender)
            .clickable { if (countdown <= 0) onDone(held) },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text(name, style = MaterialTheme.typography.titleLarge, color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Text(
                if (countdown > 0) "$countdown" else formatValue(held, true),
                fontSize = 120.sp,
                fontWeight = FontWeight.Black,
                fontFamily = Nunito,
                color = Color.White,
            )
            Text(
                if (countdown > 0) "Get into position" else if (target > 0) "Target ${formatValue(target, true)} · tap anywhere to stop" else "Tap anywhere to stop",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
        }
        TextButton(
            onClick = onCancel,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 24.dp),
        ) { Text("Cancel", color = Color.White, style = MaterialTheme.typography.titleMedium) }
    }
}
