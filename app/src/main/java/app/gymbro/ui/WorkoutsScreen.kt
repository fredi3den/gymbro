package app.gymbro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.gymbro.AppData
import app.gymbro.Chains
import app.gymbro.TemplateItem
import app.gymbro.WorkoutTemplate
import app.gymbro.chain
import app.gymbro.exercise
import app.gymbro.itemTimed
import app.gymbro.itemTitle
import app.gymbro.levelOf
import app.gymbro.nextTemplate
import app.gymbro.skill

/** "3 × 8–12 · rest 90 s" for a workout line, as it would be right now. */
fun AppData.itemTarget(item: TemplateItem): String {
    if (item.focus != null) {
        val s = focusSkills.getOrNull(item.focus)?.let { skill(it) } ?: return "pick a focus skill in Skills"
        return "goal of your current step · rest ${item.rest} s"
    }
    val timed = itemTimed(item)
    val (lo, hi) = if (timed) item.secLo to item.secHi else item.repLo to item.repHi
    val unit = if (timed) " s" else ""
    return "${item.sets} × ${if (lo == hi) "$lo" else "$lo–$hi"}$unit · rest ${item.rest} s"
}

private fun AppData.itemKind(item: TemplateItem): String = when {
    item.focus != null -> "Focus skill ${item.focus + 1}"
    item.chainId != null -> chain(item.chainId)?.let { "Follows your level · ${it.name} ${levelOf(it.id) + 1}/${it.steps.size}" } ?: ""
    else -> "Fixed exercise"
}

@Composable
fun WorkoutsScreen(
    data: AppData,
    listState: LazyListState,
    onNew: () -> Unit,
    onEdit: (WorkoutTemplate) -> Unit,
    onStart: (WorkoutTemplate) -> Unit,
    onMove: (WorkoutTemplate, Int) -> Unit,
    onMakeNext: (WorkoutTemplate) -> Unit,
    onDuplicate: (WorkoutTemplate) -> Unit,
    onDelete: (WorkoutTemplate) -> Unit,
    onLevel: (chainId: String, index: Int) -> Unit,
    onPlacement: () -> Unit,
) {
    val next = data.nextTemplate()
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.statusBarsPadding(),
    ) {
        item {
            Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                ScreenTitle("Workouts", "Your own workouts, done in order", Modifier.weight(1f))
                RoundIconButton(Icons.Filled.Add, "New workout", size = 48.dp, color = Flame, onClick = onNew)
            }
        }
        if (data.templates.isEmpty()) {
            item {
                EmptyState(
                    Icons.Filled.FitnessCenter, Flame, "Make your first workout",
                    "Add exercises that follow your level on a progression, fixed exercises, or your focus skills. " +
                        "Make one per training day: they rotate in the order you put them.",
                    action = { FlameButton("Create workout", onNew, icon = Icons.Filled.Add) },
                )
            }
        }
        itemsIndexed(data.templates, key = { _, t -> t.id }) { i, t ->
            TemplateCard(
                data = data,
                t = t,
                index = i,
                isNext = t.id == next?.id,
                onClick = { onEdit(t) },
                onStart = { onStart(t) },
                onMove = { onMove(t, it) },
                onMakeNext = { onMakeNext(t) },
                onDuplicate = { onDuplicate(t) },
                onDelete = { onDelete(t) },
                canUp = i > 0,
                canDown = i < data.templates.lastIndex,
            )
        }
        item { SectionHeader("Your levels", action = "Level test", onAction = onPlacement) }
        item {
            Text(
                "Lines that follow a progression use your step here. Gymbro suggests the next step when you hit the top of the rep range two workouts in a row.",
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
private fun TemplateCard(
    data: AppData,
    t: WorkoutTemplate,
    index: Int,
    isNext: Boolean,
    onClick: () -> Unit,
    onStart: () -> Unit,
    onMove: (Int) -> Unit,
    onMakeNext: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    canUp: Boolean,
    canDown: Boolean,
) {
    var menu by remember { mutableStateOf(false) }
    SoftCard(onClick = onClick, color = if (isNext) FlameSoft else Color.White) {
        Column(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 14.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(if (isNext) Flame else Ink),
                    contentAlignment = Alignment.Center,
                ) { Text("${index + 1}", style = MaterialTheme.typography.titleMedium, color = Color.White) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(t.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${t.items.size} exercises · ${t.items.sumOf { if (it.focus != null) 3 else it.sets }} sets" + if (isNext) " · up next" else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSoft,
                    )
                }
                RoundIconButton(Icons.Filled.PlayArrow, "Start ${t.name}", size = 44.dp, color = Flame, onClick = onStart)
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "Options") }
                    DropdownMenu(menu, onDismissRequest = { menu = false }) {
                        if (!isNext) DropdownMenuItem(text = { Text("Make up next") }, onClick = { menu = false; onMakeNext() })
                        if (canUp) DropdownMenuItem(text = { Text("Move up") }, onClick = { menu = false; onMove(-1) })
                        if (canDown) DropdownMenuItem(text = { Text("Move down") }, onClick = { menu = false; onMove(1) })
                        DropdownMenuItem(text = { Text("Duplicate") }, onClick = { menu = false; onDuplicate() })
                        DropdownMenuItem(text = { Text("Delete") }, onClick = { menu = false; onDelete() })
                    }
                }
            }
            if (t.items.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    t.items.joinToString("  ·  ") { data.itemTitle(it) },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 12.dp),
                )
            }
        }
    }
}

/** Full-screen editor for one of your workouts. Changes are kept only when you tap Save. */
@Composable
fun WorkoutEditorScreen(
    data: AppData,
    initial: WorkoutTemplate,
    newItemId: () -> String,
    onSave: (WorkoutTemplate) -> Unit,
    onDelete: (() -> Unit)?,
    onClose: () -> Unit,
) {
    var draft by remember(initial.id) { mutableStateOf(initial) }
    var adding by remember { mutableStateOf(false) }
    var pickingExercise by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var confirmLeave by remember { mutableStateOf(false) }
    val changed = draft != initial
    fun leave() = if (changed) confirmLeave = true else onClose()
    fun add(item: TemplateItem) {
        draft = draft.copy(items = draft.items + item)
        editingId = item.id
    }
    fun move(id: String, delta: Int) {
        val i = draft.items.indexOfFirst { it.id == id }
        val j = i + delta
        if (i >= 0 && j in draft.items.indices) draft = draft.copy(items = draft.items.toMutableList().also { it.add(j, it.removeAt(i)) })
    }

    androidx.activity.compose.BackHandler { leave() }
    Box(Modifier.fillMaxSize().background(Cream)) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.statusBarsPadding(),
        ) {
            item {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = ::leave) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                    Text(
                        if (initial.id.isBlank()) "New workout" else "Edit workout",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier.clip(RoundedCornerShape(14.dp)).background(if (draft.name.isNotBlank()) Flame else Line)
                            .clickable(enabled = draft.name.isNotBlank()) { onSave(draft.copy(name = draft.name.trim(), note = draft.note.trim())) }
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                    ) { Text("Save", style = MaterialTheme.typography.labelLarge, color = Color.White) }
                    Spacer(Modifier.width(4.dp))
                }
            }
            item {
                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { draft = draft.copy(name = it.take(40)) },
                    label = { Text("Name, e.g. Push A") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                OutlinedTextField(
                    value = draft.note,
                    onValueChange = { draft = draft.copy(note = it.take(300)) },
                    label = { Text("Note (optional), e.g. superset rows + dips") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (draft.items.isNotEmpty()) item { SectionHeader("Exercises") }
            itemsIndexed(draft.items, key = { _, it -> it.id }) { i, item ->
                SoftCard(onClick = { editingId = item.id }, shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        val color = when {
                            item.focus != null -> Lavender
                            item.chainId != null -> chain(item.chainId)?.let { patternColor(it.pattern) } ?: Flame
                            else -> item.exerciseId?.let { exercise(it) }?.let { patternColor(it.pattern) } ?: Flame
                        }
                        Box(Modifier.width(4.dp).height(44.dp).clip(CircleShape).background(color))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(data.itemTitle(item), style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(data.itemKind(item), style = MaterialTheme.typography.labelSmall, color = InkSoft, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(data.itemTarget(item), style = MaterialTheme.typography.labelMedium, color = Ink)
                        }
                        Column {
                            IconButton(onClick = { move(item.id, -1) }, enabled = i > 0, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Filled.KeyboardArrowUp, "Move up")
                            }
                            IconButton(onClick = { move(item.id, 1) }, enabled = i < draft.items.lastIndex, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Filled.KeyboardArrowDown, "Move down")
                            }
                        }
                        IconButton(onClick = { draft = draft.copy(items = draft.items.filterNot { it.id == item.id }) }) {
                            Icon(Icons.Filled.Close, "Remove", tint = InkSoft)
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(4.dp))
                FlameButton("Add exercise", { adding = true }, Modifier.fillMaxWidth(), icon = Icons.Filled.Add, color = Ink)
            }
            if (onDelete != null) {
                item {
                    TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                        Text("Delete this workout", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (adding) {
        AddItemSheet(
            data = data,
            onChain = { adding = false; add(TemplateItem(newItemId(), chainId = it)) },
            onExercise = { adding = false; pickingExercise = true },
            onFocus = { adding = false; add(TemplateItem(newItemId(), focus = it, rest = 120)) },
            onDismiss = { adding = false },
        )
    }
    if (pickingExercise) {
        ExercisePicker(
            data,
            onPick = { id ->
                pickingExercise = false
                val timed = exercise(id)?.timed == true
                add(TemplateItem(newItemId(), exerciseId = id, rest = if (timed) 60 else 90))
            },
            onDismiss = { pickingExercise = false },
        )
    }
    editingId?.let { id -> draft.items.firstOrNull { it.id == id } }?.let { item ->
        ItemDialog(
            data = data,
            item = item,
            onDone = { edited -> draft = draft.copy(items = draft.items.map { if (it.id == edited.id) edited else it }); editingId = null },
            onDismiss = { editingId = null },
        )
    }
    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text("Discard changes?") },
            text = { Text("Your changes to this workout haven't been saved.") },
            confirmButton = { TextButton(onClick = { confirmLeave = false; onClose() }) { Text("Discard") } },
            dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text("Keep editing") } },
        )
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    unfocusedBorderColor = Line,
    focusedBorderColor = Flame,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddItemSheet(
    data: AppData,
    onChain: (String) -> Unit,
    onExercise: () -> Unit,
    onFocus: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var showChains by remember { mutableStateOf(false) }
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, containerColor = Cream) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(if (showChains) 0.92f else 0.6f).padding(horizontal = 20.dp).navigationBarsPadding()) {
            if (!showChains) {
                Text("Add to workout", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                OptionCard(
                    "Follow a progression",
                    "Uses your current step, e.g. push-ups now, archer push-ups later. Best for most exercises.",
                    Icons.Filled.TrendingUp, Flame,
                ) { showChains = true }
                Spacer(Modifier.height(10.dp))
                OptionCard("Pick an exercise", "Always the same exercise, from the library.", Icons.Filled.FitnessCenter, Teal, onExercise)
                Spacer(Modifier.height(10.dp))
                listOf(0, 1).forEach { i ->
                    val name = data.focusSkills.getOrNull(i)?.let { skill(it)?.name }
                    OptionCard(
                        "Focus skill ${i + 1}" + (name?.let { ": $it" } ?: ""),
                        "Practise the current step of this focus skill. Change focus skills any time with the ★ in Skills.",
                        SkillIcon, Lavender,
                    ) { onFocus(i) }
                    Spacer(Modifier.height(10.dp))
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showChains = false }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                    Text("Pick a progression", style = MaterialTheme.typography.titleLarge)
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 40.dp)) {
                    items(Chains, key = { it.id }) { c ->
                        val ex = exercise(c.steps[data.levelOf(c.id)])
                        SoftCard(onClick = { onChain(c.id) }, shape = RoundedCornerShape(18.dp)) {
                            Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                IconTile(patternIcon(c.pattern), patternColor(c.pattern), size = 38.dp, iconSize = 20.dp, corner = 12.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(c.name, style = MaterialTheme.typography.titleSmall)
                                    Text("You're on: ${ex?.name}", style = MaterialTheme.typography.bodySmall, color = InkSoft, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionCard(title: String, text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    SoftCard(onClick = onClick, shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTile(icon, color, size = 40.dp, iconSize = 22.dp, corner = 12.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(text, style = MaterialTheme.typography.bodySmall, color = InkSoft)
            }
        }
    }
}

/** Sets, target range and rest for one line. */
@Composable
private fun ItemDialog(data: AppData, item: TemplateItem, onDone: (TemplateItem) -> Unit, onDismiss: () -> Unit) {
    var it by remember(item.id) { mutableStateOf(item) }
    val timed = data.itemTimed(item)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(data.itemTitle(item), maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column {
                if (item.focus != null) {
                    Text(
                        "Sets and goal come from the skill step you're on, so they grow with you.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                    Spacer(Modifier.height(8.dp))
                } else {
                    SmallStepper("Sets", it.sets, { v -> it = it.copy(sets = v.coerceIn(1, 20)) })
                    if (timed) {
                        SmallStepper("Min seconds", it.secLo, { v -> it = it.copy(secLo = v.coerceIn(5, 600), secHi = maxOf(it.secHi, v)) }, step = 5)
                        SmallStepper("Max seconds", it.secHi, { v -> it = it.copy(secHi = v.coerceIn(maxOf(5, it.secLo), 600)) }, step = 5)
                    } else {
                        SmallStepper("Min reps", it.repLo, { v -> it = it.copy(repLo = v.coerceIn(1, 200), repHi = maxOf(it.repHi, v)) })
                        SmallStepper("Max reps", it.repHi, { v -> it = it.copy(repHi = v.coerceIn(maxOf(1, it.repLo), 200)) })
                    }
                    if (item.chainId != null) {
                        Text(
                            "When every set reaches the max two workouts in a row, Gymbro offers the next step.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                            modifier = Modifier.padding(vertical = 6.dp),
                        )
                    }
                }
                SmallStepper("Rest (seconds)", it.rest, { v -> it = it.copy(rest = v.coerceIn(0, 600)) }, step = 15)
            }
        },
        confirmButton = { TextButton(onClick = { onDone(it) }) { Text("Done") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun SmallStepper(label: String, value: Int, onChange: (Int) -> Unit, step: Int = 1) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        RoundIconButton(Icons.Filled.KeyboardArrowDown, "Less", size = 36.dp, color = Line) { onChange(value - step) }
        Text("$value", style = MaterialTheme.typography.titleMedium, modifier = Modifier.width(52.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        RoundIconButton(Icons.Filled.KeyboardArrowUp, "More", size = 36.dp, color = Line) { onChange(value + step) }
    }
}
