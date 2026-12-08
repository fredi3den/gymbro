package app.gymbro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.gymbro.AppData
import app.gymbro.Day
import app.gymbro.WARM_UP
import app.gymbro.entryFor
import app.gymbro.nextDay
import app.gymbro.program
import app.gymbro.skill
import app.gymbro.skillComplete
import app.gymbro.skillDone
import app.gymbro.skillStep
import app.gymbro.targetText
import app.gymbro.weeklyCounts
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MenuActions(
    val onExport: () -> Unit,
    val onImport: () -> Unit,
    val onPlacement: () -> Unit,
    val onToggleSound: () -> Unit,
)

@Composable
fun TodayScreen(
    data: AppData,
    listState: LazyListState,
    menu: MenuActions,
    onStartNext: () -> Unit,
    onContinue: () -> Unit,
    onFreestyle: () -> Unit,
    onTimer: () -> Unit,
    onQuick: (Day) -> Unit,
    onPractice: (String) -> Unit,
    onOpenSkill: (String) -> Unit,
    onPickProgram: () -> Unit,
    onPlacement: () -> Unit,
) {
    val today = LocalDate.now()
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.statusBarsPadding(),
    ) {
        item {
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                ScreenTitle("Gymbro", today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)), Modifier.weight(1f))
                OverflowMenu(data, menu)
            }
        }
        if (!data.placed) {
            item {
                SoftCard(onClick = onPlacement, color = SunnySoft) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconTile(Icons.Filled.Tune, Sunny)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Find your starting level", style = MaterialTheme.typography.titleMedium)
                            Text("A 2-minute test so workouts start at the right difficulty.", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                        }
                    }
                }
            }
        }
        item {
            val active = data.active
            if (active != null) {
                ActiveWorkoutCard(active.title, active.entries.sumOf { it.sets.size }, onContinue)
            } else {
                NextWorkoutCard(data, onStartNext, onPickProgram)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallActionCard("Freestyle", "Pick exercises as you go", Icons.Filled.Bolt, Teal, Modifier.weight(1f), onFreestyle)
                SmallActionCard("Interval timer", "Rope, Tabata, EMOM", Icons.Filled.Timer, Color(0xFFF472B6), Modifier.weight(1f), onTimer)
            }
        }
        item { WeekStrip(data, today) }
        item { SectionHeader("Focus skills") }
        if (data.focusSkills.isEmpty()) {
            item {
                Text(
                    "Pick up to two skills to focus on in the Skills tab (tap the star).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
        items(data.focusSkills, key = { "focus-$it" }) { id ->
            val s = skill(id) ?: return@items
            val done = data.skillDone(id)
            val complete = data.skillComplete(id)
            val node = s.nodes[data.skillStep(id)]
            SoftCard(onClick = { onOpenSkill(id) }) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(SkillIcon, tierColor(s.tier))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (complete) "Complete! 🏆" else "Step ${done + 1} of ${s.nodes.size}: ${node.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSoft,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (!complete) {
                            RoundIconButton(Icons.Filled.PlayArrow, "Practice", size = 44.dp, color = Lavender) { onPractice(id) }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    ProgressBar(done.toFloat() / s.nodes.size, tierColor(s.tier))
                }
            }
        }
        item { SectionHeader("Quick sessions") }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.bleed(20.dp), contentPadding = PaddingValues(horizontal = 20.dp)) {
                items(app.gymbro.QuickSessions, key = { it.name }) { day ->
                    SoftCard(onClick = { onQuick(day) }, modifier = Modifier.width(150.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Text(day.name, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(2.dp))
                            Text(day.note, style = MaterialTheme.typography.bodySmall, color = InkSoft, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverflowMenu(data: AppData, menu: MenuActions) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) { Icon(Icons.Filled.MoreVert, "Menu") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text("Redo level test") }, onClick = { open = false; menu.onPlacement() })
            DropdownMenuItem(text = { Text(if (data.sound) "Turn timer sounds off" else "Turn timer sounds on") }, onClick = { open = false; menu.onToggleSound() })
            DropdownMenuItem(text = { Text("Export backup") }, onClick = { open = false; menu.onExport() })
            DropdownMenuItem(text = { Text("Restore backup") }, onClick = { open = false; menu.onImport() })
        }
    }
}

@Composable
private fun ActiveWorkoutCard(title: String, sets: Int, onContinue: () -> Unit) {
    SoftCard(onClick = onContinue, color = Flame) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("WORKOUT IN PROGRESS", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text("$sets sets logged", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
            }
            RoundIconButton(Icons.Filled.PlayArrow, "Continue", color = Color.White, onClick = onContinue)
        }
    }
}

@Composable
private fun NextWorkoutCard(data: AppData, onStart: () -> Unit, onPickProgram: () -> Unit) {
    val p = program(data.programId)
    val day = data.nextDay()
    if (p == null || day == null) {
        SoftCard(onClick = onPickProgram) {
            Column(Modifier.padding(20.dp)) {
                Text("Pick a program", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Choose a plan for your goal in the Plan tab. Gymbro fills every workout with the right exercise for your level.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                )
                Spacer(Modifier.height(16.dp))
                FlameButton("Browse programs", onPickProgram, Modifier.fillMaxWidth())
            }
        }
        return
    }
    SoftCard {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InfoChip(p.name, goalColor(p.goal), icon = goalIcon(p.goal))
                Spacer(Modifier.width(8.dp))
                InfoChip("Day ${data.programDay.mod(p.days.size) + 1} of ${p.days.size}", InkSoft)
            }
            Spacer(Modifier.height(10.dp))
            Text(day.name, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(10.dp))
            day.slots.mapIndexedNotNull { i, slot -> data.entryFor(slot, "$i") }.forEach { e ->
                Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(if (e.skillId != null) Lavender else Flame))
                    Spacer(Modifier.width(10.dp))
                    Text(e.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(e.targetText(), style = MaterialTheme.typography.labelMedium, color = InkSoft)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(WARM_UP, style = MaterialTheme.typography.bodySmall, color = InkSoft)
            Spacer(Modifier.height(16.dp))
            FlameButton("Start workout", onStart, Modifier.fillMaxWidth(), icon = Icons.Filled.PlayArrow)
        }
    }
}

@Composable
private fun SmallActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    SoftCard(onClick = onClick, modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            IconTile(icon, color, size = 40.dp, iconSize = 22.dp)
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSoft, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun WeekStrip(data: AppData, today: LocalDate) {
    val thisWeek = data.weeklyCounts(today, weeks = 1).first().second
    val target = program(data.programId)?.perWeek
    SoftCard {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("This week", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                Text(
                    if (target != null) "$thisWeek of $target workouts" else "$thisWeek workouts",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (target != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(target) { i ->
                        Box(
                            Modifier.size(14.dp).clip(RoundedCornerShape(5.dp))
                                .background(if (i < thisWeek) Teal else Line),
                        )
                    }
                }
            }
        }
    }
}
