package app.gymbro.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.gymbro.AppData
import app.gymbro.Exercise
import app.gymbro.Exercises
import app.gymbro.Pattern
import app.gymbro.best
import app.gymbro.chainsOf
import app.gymbro.date
import app.gymbro.formatValue
import app.gymbro.levelOf
import app.gymbro.previousEntries
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun matches(e: Exercise, query: String, pattern: Pattern?): Boolean =
    (pattern == null || e.pattern == pattern) && (query.isBlank() || e.name.contains(query.trim(), ignoreCase = true))

private fun sorted(list: List<Exercise>) = list.sortedWith(compareBy({ it.pattern.ordinal }, { it.difficulty }, { it.name }))

/** True if this exercise is your current step on one of its chains. */
private fun AppData.isMyLevel(e: Exercise): Boolean = chainsOf(e.id).any { it.steps[levelOf(it.id)] == e.id }

@Composable
fun LibraryScreen(data: AppData, listState: LazyListState, onOpen: (Exercise) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var pattern by rememberSaveable { mutableStateOf<Pattern?>(null) }
    val shown = remember(query, pattern) { sorted(Exercises.filter { matches(it, query, pattern) }) }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.statusBarsPadding(),
    ) {
        item { ScreenTitle("Library", "${Exercises.size} exercises for your bar, rings, parallettes, mat, wall and rope", Modifier.padding(top = 16.dp)) }
        item { SearchField(query) { query = it } }
        item { PatternChips(pattern) { pattern = it } }
        var lastPattern: Pattern? = null
        shown.forEach { e ->
            if (e.pattern != lastPattern && pattern == null && query.isBlank()) {
                lastPattern = e.pattern
                item(key = "h-${e.pattern}") { SectionHeader(e.pattern.label) }
            }
            item(key = e.id) { ExerciseRow(e, myLevel = data.isMyLevel(e), onClick = { onOpen(e) }) }
        }
        if (shown.isEmpty()) {
            item { EmptyState(Icons.Filled.Search, Flame, "Nothing found", "Try another word or filter.") }
        }
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onChange,
        placeholder = { Text("Search exercises") },
        leadingIcon = { Icon(Icons.Filled.Search, null) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            unfocusedBorderColor = Line,
            focusedBorderColor = Flame,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun PatternChips(selected: Pattern?, onSelect: (Pattern?) -> Unit) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.bleed(20.dp),
        contentPadding = PaddingValues(horizontal = 20.dp),
    ) {
        item { PillChip("All", selected == null, { onSelect(null) }) }
        items(Pattern.entries) { p -> PillChip(p.label, selected == p, { onSelect(if (selected == p) null else p) }) }
    }
}

@Composable
fun ExerciseRow(e: Exercise, myLevel: Boolean, onClick: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    SoftCard(onClick = onClick, shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTile(patternIcon(e.pattern), patternColor(e.pattern), size = 38.dp, iconSize = 20.dp, corner = 12.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(e.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "Level ${e.difficulty} · " + (if (e.timed) "hold" else "reps") + (if (e.perSide) " per side" else "") +
                        (if (e.gear.isNotEmpty()) " · " + e.gear.joinToString { it.label } else ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (myLevel) InfoChip("You", Flame, icon = Icons.Filled.Flag)
            trailing?.invoke()
        }
    }
}

/** Details of one exercise: cues, where it sits on its progressions, your records. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExerciseSheet(
    data: AppData,
    e: Exercise,
    canAdd: Boolean,
    onAdd: () -> Unit,
    onSetLevel: (chainId: String, index: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, containerColor = Cream) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(patternIcon(e.pattern), patternColor(e.pattern))
                Spacer(Modifier.width(14.dp))
                Text(e.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoChip(e.pattern.label, patternColor(e.pattern))
                InfoChip("Level ${e.difficulty}/10", InkSoft)
                InfoChip((if (e.timed) "Hold (seconds)" else "Reps") + if (e.perSide) " per side" else "", Teal)
                e.gear.forEach { InfoChip(it.label, Sky) }
                if (e.gear.isEmpty()) InfoChip("No gear", Sky)
            }
            Spacer(Modifier.height(16.dp))
            SoftCard {
                Column(Modifier.padding(16.dp)) {
                    Text("How to", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(e.cues, style = MaterialTheme.typography.bodyMedium)
                }
            }

            chainsOf(e.id).forEach { c ->
                val pos = c.steps.indexOf(e.id)
                val mine = data.levelOf(c.id)
                Spacer(Modifier.height(12.dp))
                SoftCard {
                    Column(Modifier.padding(16.dp)) {
                        Text(c.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Step ${pos + 1} of ${c.steps.size} · you're on step ${mine + 1}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                        Spacer(Modifier.height(8.dp))
                        ProgressBar((pos + 1f) / c.steps.size, patternColor(c.pattern))
                        Spacer(Modifier.height(8.dp))
                        val easier = c.steps.getOrNull(pos - 1)?.let { app.gymbro.exercise(it) }
                        val harder = c.steps.getOrNull(pos + 1)?.let { app.gymbro.exercise(it) }
                        if (easier != null) Text("Easier: ${easier.name}", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                        if (harder != null) Text("Harder: ${harder.name}", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                        if (pos != mine) {
                            TextButton(onClick = { onSetLevel(c.id, pos) }) { Text("Make this my level", color = Flame) }
                        } else {
                            Text("✓ This is your current level", style = MaterialTheme.typography.labelLarge, color = Teal.darken(0.8f), modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }

            val best = data.best(e.id)
            val recent = data.previousEntries(e.id).take(5)
            Spacer(Modifier.height(12.dp))
            SoftCard {
                Column(Modifier.padding(16.dp)) {
                    Text("Your history", style = MaterialTheme.typography.titleSmall)
                    if (best == null) {
                        Text("Not done yet.", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                    } else {
                        Text("Best set: ${formatValue(best, e.timed)}", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        val fmt = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
                        recent.forEach { entry ->
                            val session = data.sessions.firstOrNull { s -> s.entries.any { it === entry } }
                            Text(
                                (session?.date()?.format(fmt) ?: "") + ":  " + entry.sets.joinToString(" · ") { formatValue(it.value, e.timed) },
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSoft,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            FlameButton(if (canAdd) "Add to workout" else "Start a workout with this", onAdd, Modifier.fillMaxWidth(), icon = Icons.Filled.Add)
        }
    }
}

/** Bottom sheet to add an exercise to the current workout. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisePicker(data: AppData, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var pattern by remember { mutableStateOf<Pattern?>(null) }
    val shown = remember(query, pattern) { sorted(Exercises.filter { matches(it, query, pattern) }) }
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, containerColor = Cream) {
        Column(Modifier.fillMaxHeight(0.92f).padding(horizontal = 20.dp)) {
            Text("Add exercise", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            SearchField(query) { query = it }
            Spacer(Modifier.height(10.dp))
            PatternChips(pattern) { pattern = it }
            Spacer(Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 40.dp)) {
                items(shown, key = { it.id }) { e -> ExerciseRow(e, data.isMyLevel(e), onClick = { onPick(e.id) }) }
            }
        }
    }
}
