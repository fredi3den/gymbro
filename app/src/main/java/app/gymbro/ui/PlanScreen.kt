package app.gymbro.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.gymbro.AppData
import app.gymbro.Chains
import app.gymbro.Day
import app.gymbro.Placement
import app.gymbro.Program
import app.gymbro.Programs
import app.gymbro.WARM_UP
import app.gymbro.entryFor
import app.gymbro.exercise
import app.gymbro.levelOf
import app.gymbro.program
import app.gymbro.targetText

@Composable
fun PlanScreen(
    data: AppData,
    listState: LazyListState,
    onOpenProgram: (Program) -> Unit,
    onLevel: (chainId: String, index: Int) -> Unit,
    onPlacement: () -> Unit,
) {
    val active = program(data.programId)
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.statusBarsPadding(),
    ) {
        item { ScreenTitle("Plan", "Programs for every goal, filled with exercises at your level", Modifier.padding(top = 16.dp)) }
        if (active != null) {
            item { SectionHeader("Your program") }
            item { ProgramCard(active, isActive = true, onClick = { onOpenProgram(active) }) }
        }
        item { SectionHeader("All programs") }
        items(Programs.filter { it.id != data.programId }, key = { it.id }) { p ->
            ProgramCard(p, isActive = false, onClick = { onOpenProgram(p) })
        }
        item { SectionHeader("Your levels", action = "Level test", onAction = onPlacement) }
        item {
            Text(
                "Programs use your current step on each progression. Gymbro suggests the next step when you hit the top of the rep range two workouts in a row.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        items(Chains, key = { "chain-${it.id}" }) { c ->
            val level = data.levelOf(c.id)
            val ex = exercise(c.steps[level])
            SoftCard {
                Row(Modifier.padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(patternIcon(c.pattern), patternColor(c.pattern), size = 36.dp, iconSize = 20.dp, corner = 12.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${c.name} · ${level + 1}/${c.steps.size}", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                        Text(ex?.name ?: "", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { onLevel(c.id, level - 1) }, enabled = level > 0) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Easier")
                    }
                    IconButton(onClick = { onLevel(c.id, level + 1) }, enabled = level < c.steps.lastIndex) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Harder")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgramCard(p: Program, isActive: Boolean, onClick: () -> Unit) {
    SoftCard(onClick = onClick, color = if (isActive) FlameSoft else androidx.compose.ui.graphics.Color.White) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTile(goalIcon(p.goal), goalColor(p.goal))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(p.name, style = MaterialTheme.typography.titleMedium)
                Text("${p.level} · ${p.perWeek}× a week · ${p.days.size} day${if (p.days.size > 1) "s" else ""}", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                Spacer(Modifier.height(4.dp))
                Text(p.summary, style = MaterialTheme.typography.bodySmall, color = InkSoft, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProgramSheet(
    data: AppData,
    p: Program,
    onSelect: () -> Unit,
    onStop: () -> Unit,
    onStartDay: (Day) -> Unit,
    onSetDay: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val isActive = data.programId == p.id
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, containerColor = Cream) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(goalIcon(p.goal), goalColor(p.goal))
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(p.name, style = MaterialTheme.typography.headlineSmall)
                    Text("${p.goal.label} · ${p.level} · ${p.perWeek}× a week", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(p.summary, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Text(WARM_UP, style = MaterialTheme.typography.bodySmall, color = InkSoft)
            Spacer(Modifier.height(16.dp))
            if (isActive) {
                FlameButton("Stop this program", onStop, Modifier.fillMaxWidth(), color = Ink)
            } else {
                FlameButton("Start this program", onSelect, Modifier.fillMaxWidth(), icon = Icons.Filled.Check)
            }
            p.days.forEachIndexed { i, day ->
                Spacer(Modifier.height(14.dp))
                SoftCard {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Day ${i + 1}", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                                Text(day.name, style = MaterialTheme.typography.titleMedium)
                            }
                            if (isActive && data.programDay.mod(p.days.size) == i) {
                                InfoChip("Next", Flame)
                            } else if (isActive) {
                                TextButton(onClick = { onSetDay(i) }) { Text("Make next", color = Flame) }
                            }
                        }
                        if (day.note.isNotBlank()) {
                            Text(day.note, style = MaterialTheme.typography.bodySmall, color = InkSoft, modifier = Modifier.padding(vertical = 4.dp))
                        }
                        Spacer(Modifier.height(6.dp))
                        day.slots.mapIndexedNotNull { j, slot -> data.entryFor(slot, "$j") }.forEach { e ->
                            Row(Modifier.padding(vertical = 3.dp)) {
                                Text(
                                    (if (e.skillId != null) "★ " else "") + e.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(e.targetText(), style = MaterialTheme.typography.labelMedium, color = InkSoft)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = { onStartDay(day) }) {
                            Icon(Icons.Filled.PlayArrow, null, tint = Flame, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Do this day now", color = Flame)
                        }
                    }
                }
            }
        }
    }
}

/** Quick max-reps test that sets starting levels on every chain. */
@Composable
fun PlacementDialog(onSave: (Placement) -> Unit, onSkip: () -> Unit, onDismiss: () -> Unit) {
    val fields = remember {
        listOf(
            "Max push-ups in a row" to mutableStateOf(""),
            "Max pull-ups (or chin-ups)" to mutableStateOf(""),
            "Max dips (rings or parallettes)" to mutableStateOf(""),
            "Hollow body hold (seconds)" to mutableStateOf(""),
            "Max bodyweight squats" to mutableStateOf(""),
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Find your level") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Do each one fresh with good form, or give your best guess. Enter 0 if you can't do one yet. You can fine-tune every level in the Plan tab later.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                fields.forEach { (label, state) ->
                    OutlinedTextField(
                        value = state.value,
                        onValueChange = { v -> state.value = v.filter { it.isDigit() }.take(3) },
                        label = { Text(label) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v = fields.map { it.second.value.toIntOrNull() ?: 0 }
                onSave(Placement(v[0], v[1], v[2], v[3], v[4]))
            }) { Text("Set my levels") }
        },
        dismissButton = { TextButton(onClick = onSkip) { Text("Skip") } },
    )
}
