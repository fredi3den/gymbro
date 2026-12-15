package app.gymbro.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.gymbro.AppData
import app.gymbro.Session
import app.gymbro.balance
import app.gymbro.date
import app.gymbro.durationMin
import app.gymbro.formatValue
import app.gymbro.personalBests
import app.gymbro.totalSets
import app.gymbro.weekStreak
import app.gymbro.weeklyCounts
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DateFmt = DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH)

@Composable
fun ProgressScreen(data: AppData, listState: LazyListState, onOpenSession: (Session) -> Unit) {
    val today = LocalDate.now()
    var allBests by rememberSaveable { mutableStateOf(false) }
    val bests = remember(data.sessions) { data.personalBests() }
    val history = remember(data.sessions) { data.sessions.sortedByDescending { it.startedAt } }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.statusBarsPadding(),
    ) {
        item { ScreenTitle("Progress", "Every rep counts", Modifier.padding(top = 16.dp)) }
        if (data.sessions.isEmpty()) {
            item {
                EmptyState(
                    Icons.Filled.FitnessCenter, Flame, "No workouts yet",
                    "Finish your first workout and your records, streaks and history show up here.",
                )
            }
            return@LazyColumn
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("Workouts", "${data.sessions.size}", Flame, Modifier.weight(1f))
                StatTile("Week streak", "${data.weekStreak(today)}", Teal, Modifier.weight(1f))
                StatTile("Skill steps", "${data.unlocks.size}", Lavender, Modifier.weight(1f))
            }
        }
        item { WeeklyChart(data.weeklyCounts(today)) }
        item { BalanceCard(data, today) }
        item { SectionHeader("Personal bests", action = if (bests.size > 8) (if (allBests) "Show less" else "Show all") else null, onAction = { allBests = !allBests }) }
        items(if (allBests) bests else bests.take(8), key = { "pb-${it.exercise.id}" }) { pb ->
            SoftCard(shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(Icons.Filled.EmojiEvents, Sunny, size = 36.dp, iconSize = 20.dp, corner = 12.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(pb.exercise.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(pb.date.format(DateFmt), style = MaterialTheme.typography.bodySmall, color = InkSoft)
                    }
                    Text(
                        formatValue(pb.value, pb.exercise.timed) + if (pb.exercise.timed) "" else " reps",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
        item { SectionHeader("History") }
        items(history, key = { it.id }) { s ->
            SoftCard(onClick = { onOpenSession(s) }, shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            s.date().format(DateFmt) + " · ${s.totalSets()} sets" + (if (s.durationMin() > 0) " · ${s.durationMin()} min" else ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, color: Color, modifier: Modifier) {
    SoftCard(modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = color.darken(0.85f))
            Text(label, style = MaterialTheme.typography.labelMedium, color = InkSoft)
        }
    }
}

@Composable
private fun WeeklyChart(weeks: List<Pair<LocalDate, Int>>) {
    val max = (weeks.maxOfOrNull { it.second } ?: 0).coerceAtLeast(3)
    SoftCard {
        Column(Modifier.padding(16.dp)) {
            Text("Workouts per week", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(12.dp))
            Canvas(Modifier.fillMaxWidth().height(110.dp)) {
                val gap = 10.dp.toPx()
                val w = (size.width - gap * (weeks.size - 1)) / weeks.size
                weeks.forEachIndexed { i, (_, count) ->
                    val x = i * (w + gap)
                    drawRoundRect(Line, Offset(x, 0f), Size(w, size.height), CornerRadius(8.dp.toPx()))
                    if (count > 0) {
                        val h = size.height * count / max
                        drawRoundRect(
                            if (i == weeks.lastIndex) Flame else Teal,
                            Offset(x, size.height - h),
                            Size(w, h),
                            CornerRadius(8.dp.toPx()),
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row {
                weeks.forEachIndexed { i, (start, count) ->
                    Text(
                        if (i == weeks.lastIndex) "now" else start.format(DateTimeFormatter.ofPattern("d/M")),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(data: AppData, today: LocalDate) {
    val b = data.balance(today)
    val total = b.pushSets + b.pullSets
    if (total == 0) return
    val ratio = if (b.pullSets == 0) Float.MAX_VALUE else b.pushSets.toFloat() / b.pullSets
    SoftCard {
        Column(Modifier.padding(16.dp)) {
            Text("Push / pull balance · last 4 weeks", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(10.dp))
            ProgressBar(b.pushSets.toFloat() / total, Flame, height = 12.dp, track = Teal)
            Spacer(Modifier.height(6.dp))
            Row {
                Text("Push ${b.pushSets} sets", style = MaterialTheme.typography.labelMedium, color = Flame.darken(0.8f), modifier = Modifier.weight(1f))
                Text("Pull ${b.pullSets} sets", style = MaterialTheme.typography.labelMedium, color = Teal.darken(0.7f))
            }
            if (ratio > 1.5f) {
                Spacer(Modifier.height(6.dp))
                Text("More push than pull. Add some rows or pull-ups to keep your shoulders happy.", style = MaterialTheme.typography.bodySmall, color = InkSoft)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionSheet(s: Session, onSaveAsWorkout: () -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, containerColor = Cream) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 20.dp),
        ) {
            Text(s.title, style = MaterialTheme.typography.headlineSmall)
            Text(
                s.date().format(DateFmt) + (if (s.durationMin() > 0) " · ${s.durationMin()} min" else "") + " · ${s.totalSets()} sets",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
            )
            Spacer(Modifier.height(14.dp))
            s.entries.forEach { e ->
                SoftCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(e.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            e.sets.joinToString("  ·  ") { formatValue(it.value, e.timed) } + if (e.perSide) " per side" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSoft,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onSaveAsWorkout) {
                androidx.compose.material3.Icon(Icons.Filled.FitnessCenter, null, tint = Flame)
                Spacer(Modifier.width(6.dp))
                Text("Save as one of my workouts", color = Flame)
            }
            TextButton(onClick = onDelete) {
                androidx.compose.material3.Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(6.dp))
                Text("Delete this workout", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
